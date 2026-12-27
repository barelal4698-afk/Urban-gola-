package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BannerEntity
import com.example.data.CartItemEntity
import com.example.data.CategoryEntity
import com.example.data.CustomerEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.ProductEntity
import com.example.data.SessionPreferences
import com.example.data.SessionState
import com.example.data.StoreSettingsEntity
import com.example.data.UrbanGolaDatabase
import com.example.data.UrbanGolaRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminOtpState(
    val pendingMobile: String = "",
    val generatedCode: String = "",
    val error: String? = null,
)

data class UrbanGolaUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val customers: List<CustomerEntity> = emptyList(),
    val cartItems: List<CartItemEntity> = emptyList(),
    val allOrders: List<OrderEntity> = emptyList(),
    val banners: List<BannerEntity> = emptyList(),
    val settings: StoreSettingsEntity = StoreSettingsEntity(),
    val session: SessionState = SessionState(),
    val activeCustomer: CustomerEntity? = null,
    val isReady: Boolean = false,
) {
    val cartCount: Int get() = cartItems.sumOf { it.quantity }
    val cartSubtotal: Int get() = cartItems.sumOf { it.unitPrice * it.quantity }
    val cartMrpTotal: Int get() = cartItems.sumOf { it.originalPrice * it.quantity }
    val cartDiscountTotal: Int get() = (cartMrpTotal - cartSubtotal).coerceAtLeast(0)
    val isAdminLoggedIn: Boolean get() = !session.adminMobile.isNullOrBlank()
    val visibleOrders: List<OrderEntity>
        get() = if (activeCustomer != null) {
            allOrders.filter { it.customerMobile == activeCustomer.mobile }
        } else {
            allOrders
        }
}

class UrbanGolaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = UrbanGolaDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    val repository = UrbanGolaRepository(db.dao(), prefs)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _adminOtp = MutableStateFlow(AdminOtpState())
    val adminOtp: StateFlow<AdminOtpState> = _adminOtp.asStateFlow()

    private val _selectedProductDetail = MutableStateFlow<ProductEntity?>(null)
    val selectedProductDetail: StateFlow<ProductEntity?> = _selectedProductDetail.asStateFlow()

    private val _isReady = MutableStateFlow(false)

    val uiState: StateFlow<UrbanGolaUiState> = combine(
        combine(repository.categories, repository.products, repository.customers) { cats, prods, custs ->
            Triple(cats, prods, custs)
        },
        combine(repository.cartItems, repository.allOrders, repository.banners) { cart, orders, banners ->
            Triple(cart, orders, banners)
        },
        combine(repository.settings, repository.session, _isReady) { settings, session, ready ->
            Triple(settings ?: StoreSettingsEntity(), session, ready)
        },
    ) { (cats, prods, custs), (cart, orders, banners), (settings, session, ready) ->
        val activeCustomer = session.customerMobile?.let { mobile ->
            custs.firstOrNull { it.mobile == mobile }
        }
        UrbanGolaUiState(
            categories = cats,
            products = prods,
            customers = custs,
            cartItems = cart,
            allOrders = orders,
            banners = banners,
            settings = settings,
            session = session,
            activeCustomer = activeCustomer,
            isReady = ready,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UrbanGolaUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun emitMessage(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    fun openProductDetail(product: ProductEntity?) {
        _selectedProductDetail.value = product
    }

    // Cart
    fun addToCart(product: ProductEntity, qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product, qty)
                .onSuccess { emitMessage("${product.name} added to cart") }
                .onFailure { emitMessage(it.message ?: "Unable to add item") }
        }
    }

    fun updateCartQuantity(productId: Int, qty: Int) {
        viewModelScope.launch {
            repository.setCartQuantity(productId, qty)
        }
    }

    fun removeCartItem(productId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            emitMessage("Removed from cart")
        }
    }

    // Checkout
    fun placeOrder(
        customerName: String,
        customerMobile: String,
        deliveryAddress: String,
        landmark: String,
        instructions: String,
        latitude: Double?,
        longitude: Double?,
        distanceKm: Double,
        items: List<CartItemEntity>,
        paymentMethod: PaymentMethod,
        clearCartAfter: Boolean,
        onSuccess: (OrderEntity) -> Unit,
    ) {
        viewModelScope.launch {
            repository.placeOrder(
                customerName = customerName,
                customerMobile = customerMobile,
                deliveryAddress = deliveryAddress,
                landmark = landmark,
                instructions = instructions,
                latitude = latitude,
                longitude = longitude,
                distanceKm = distanceKm,
                items = items,
                paymentMethod = paymentMethod,
                settings = uiState.value.settings,
                clearCartAfter = clearCartAfter,
            ).onSuccess { order ->
                emitMessage("Order ${order.orderId} placed!")
                onSuccess(order)
            }.onFailure { err ->
                emitMessage(err.message ?: "Order failed")
            }
        }
    }

    // Customer Accounts
    fun registerCustomer(
        name: String,
        mobile: String,
        pin: String,
        address: String,
        landmark: String,
        onResult: (Boolean, String?) -> Unit,
    ) {
        viewModelScope.launch {
            repository.registerCustomer(name, mobile, pin, address, landmark)
                .onSuccess {
                    emitMessage("Welcome, ${it.name}!")
                    onResult(true, null)
                }
                .onFailure { onResult(false, it.message) }
        }
    }

    fun loginCustomer(
        mobile: String,
        pin: String,
        onResult: (Boolean, String?) -> Unit,
    ) {
        viewModelScope.launch {
            repository.loginCustomer(mobile, pin)
                .onSuccess {
                    emitMessage("Welcome back, ${it.name}!")
                    onResult(true, null)
                }
                .onFailure { onResult(false, it.message) }
        }
    }

    fun updateCustomerProfile(
        name: String,
        address: String,
        landmark: String,
        onDone: () -> Unit = {},
    ) {
        val mobile = uiState.value.activeCustomer?.mobile ?: return
        viewModelScope.launch {
            repository.updateCustomerProfile(mobile, name, address, landmark)
                .onSuccess {
                    emitMessage("Profile saved")
                    onDone()
                }
                .onFailure { emitMessage(it.message ?: "Failed to update profile") }
        }
    }

    fun logoutCustomer() {
        viewModelScope.launch {
            repository.logoutCustomer()
            emitMessage("Logged out")
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    // Admin Authorized OTP Flow
    fun requestAdminOtp(mobileInput: String) {
        val clean = UrbanGolaRepository.normalizeMobile(mobileInput)
        val settings = uiState.value.settings
        if (!repository.isAuthorizedAdminMobile(clean, settings)) {
            _adminOtp.value = AdminOtpState(
                error = "Access denied. Only authorized Urban Gola owner numbers can sign in.",
            )
            return
        }
        val code = UrbanGolaRepository.generateOtp()
        _adminOtp.value = AdminOtpState(
            pendingMobile = clean,
            generatedCode = code,
            error = null,
        )
    }

    fun verifyAdminOtp(enteredOtp: String, onVerified: () -> Unit) {
        val state = _adminOtp.value
        if (state.pendingMobile.isBlank() || state.generatedCode.isBlank()) {
            _adminOtp.value = state.copy(error = "Please request an OTP first.")
            return
        }
        if (enteredOtp.trim() != state.generatedCode) {
            _adminOtp.value = state.copy(error = "Invalid verification code. Please check and retry.")
            return
        }
        viewModelScope.launch {
            repository.setAdminSession(state.pendingMobile)
            _adminOtp.value = AdminOtpState()
            emitMessage("Admin access granted")
            onVerified()
        }
    }

    fun resetAdminOtp() {
        _adminOtp.value = AdminOtpState()
    }

    fun logoutAdmin(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.setAdminSession(null)
            _adminOtp.value = AdminOtpState()
            emitMessage("Admin logged out")
            onDone()
        }
    }

    // Admin CRUD
    fun saveProduct(product: ProductEntity, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProduct(product)
                .onSuccess {
                    emitMessage(if (product.id == 0) "Product added" else "Product updated")
                    onDone(true)
                }
                .onFailure {
                    emitMessage(it.message ?: "Failed to save product")
                    onDone(false)
                }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            emitMessage("Deleted ${product.name}")
        }
    }

    fun saveCategory(category: CategoryEntity, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCategory(category)
                .onSuccess {
                    emitMessage(if (category.id == 0) "Category created" else "Category updated")
                    onDone(true)
                }
                .onFailure {
                    emitMessage(it.message ?: "Failed to save category")
                    onDone(false)
                }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            emitMessage("Removed category ${category.name}")
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
            emitMessage("Order $orderId → ${status.label}")
        }
    }

    fun updateOrderPaymentStatus(orderId: String, paymentStatus: String) {
        viewModelScope.launch {
            repository.updateOrderPaymentStatus(orderId, paymentStatus)
            emitMessage("Payment marked: $paymentStatus")
        }
    }

    fun saveBanner(banner: BannerEntity) {
        viewModelScope.launch {
            repository.saveBanner(banner)
            emitMessage("Banner updated")
        }
    }

    fun deleteBanner(banner: BannerEntity) {
        viewModelScope.launch {
            repository.deleteBanner(banner)
            emitMessage("Banner deleted")
        }
    }

    fun saveStoreSettings(settings: StoreSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            emitMessage("Delivery settings saved")
        }
    }
}
