package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.math.ceil
import kotlin.math.max

class UrbanGolaRepository(
    private val dao: UrbanGolaDao,
    private val sessionPrefs: SessionPreferences,
) {
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val customers: Flow<List<CustomerEntity>> = dao.observeCustomers()
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val allOrders: Flow<List<OrderEntity>> = dao.observeAllOrders()
    val banners: Flow<List<BannerEntity>> = dao.observeBanners()
    val settings: Flow<StoreSettingsEntity?> = dao.observeSettings()
    val session: Flow<SessionState> = sessionPrefs.sessionFlow

    fun observeCustomerOrders(mobile: String): Flow<List<OrderEntity>> =
        dao.observeCustomerOrders(mobile)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getSettings() == null) {
            dao.upsertSettings(StoreSettingsEntity())
        }
        if (dao.countCategories() == 0) {
            dao.insertCategories(SeedCatalogData.categories)
        }
        if (dao.countProducts() == 0) {
            dao.insertProducts(SeedCatalogData.products)
        }
        if (dao.countBanners() == 0) {
            dao.insertBanners(SeedCatalogData.banners)
        }
    }

    // Customer Auth & Profile
    suspend fun registerCustomer(
        name: String,
        mobile: String,
        pin: String,
        address: String,
        landmark: String,
    ): Result<CustomerEntity> = withContext(Dispatchers.IO) {
        val cleanMobile = normalizeMobile(mobile)
        if (cleanMobile.length != 10) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number."))
        }
        if (name.trim().length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Enter your full name."))
        }
        if (pin.length < 4) {
            return@withContext Result.failure(IllegalArgumentException("Create a PIN of at least 4 digits."))
        }
        val existing = dao.getCustomerByMobile(cleanMobile)
        if (existing != null) {
            return@withContext Result.failure(IllegalArgumentException("Account already exists for $cleanMobile. Please login."))
        }
        val customer = CustomerEntity(
            mobile = cleanMobile,
            name = name.trim(),
            pinHash = hashPin(pin),
            savedAddress = address.trim(),
            landmark = landmark.trim(),
        )
        dao.upsertCustomer(customer)
        sessionPrefs.setCustomerMobile(cleanMobile)
        Result.success(customer)
    }

    suspend fun loginCustomer(mobile: String, pin: String): Result<CustomerEntity> =
        withContext(Dispatchers.IO) {
            val cleanMobile = normalizeMobile(mobile)
            val customer = dao.getCustomerByMobile(cleanMobile)
                ?: return@withContext Result.failure(IllegalArgumentException("No account found for $cleanMobile. Please register first."))
            if (customer.pinHash != hashPin(pin)) {
                return@withContext Result.failure(IllegalArgumentException("Incorrect PIN. Please try again."))
            }
            sessionPrefs.setCustomerMobile(cleanMobile)
            Result.success(customer)
        }

    suspend fun updateCustomerProfile(
        mobile: String,
        name: String,
        address: String,
        landmark: String,
        lat: Double? = null,
        lng: Double? = null,
    ): Result<CustomerEntity> = withContext(Dispatchers.IO) {
        val cleanMobile = normalizeMobile(mobile)
        val existing = dao.getCustomerByMobile(cleanMobile)
            ?: return@withContext Result.failure(IllegalArgumentException("Customer record not found."))
        val updated = existing.copy(
            name = name.trim().ifEmpty { existing.name },
            savedAddress = address.trim(),
            landmark = landmark.trim(),
            lastLat = lat ?: existing.lastLat,
            lastLng = lng ?: existing.lastLng,
        )
        dao.upsertCustomer(updated)
        Result.success(updated)
    }

    suspend fun logoutCustomer() {
        sessionPrefs.setCustomerMobile(null)
    }

    // Admin Session (restricted to authorized owner numbers)
    fun isAuthorizedAdminMobile(mobile: String, settings: StoreSettingsEntity): Boolean {
        val clean = normalizeMobile(mobile)
        val authOne = normalizeMobile(settings.ownerOneMobile)
        val authTwo = normalizeMobile(settings.ownerTwoMobile)
        return clean.isNotEmpty() && (clean == authOne || clean == authTwo)
    }

    suspend fun setAdminSession(mobile: String?) {
        sessionPrefs.setAdminMobile(mobile?.let(::normalizeMobile))
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        sessionPrefs.setDarkTheme(enabled)
    }

    // Cart Operations
    suspend fun addToCart(product: ProductEntity, delta: Int = 1): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (product.stock <= 0) {
                return@withContext Result.failure(IllegalStateException("${product.name} is currently out of stock."))
            }
            val current = dao.getCartItem(product.id)
            val newQty = ((current?.quantity ?: 0) + delta).coerceAtMost(product.stock)
            if (newQty <= 0) {
                dao.removeCartItem(product.id)
            } else {
                dao.upsertCartItem(
                    CartItemEntity(
                        productId = product.id,
                        productName = product.name,
                        categoryName = product.categoryName,
                        originalPrice = product.originalPrice,
                        unitPrice = product.effectivePrice,
                        imageRef = product.imageRef,
                        quantity = newQty,
                    ),
                )
            }
            Result.success(Unit)
        }

    suspend fun setCartQuantity(productId: Int, quantity: Int) = withContext(Dispatchers.IO) {
        if (quantity <= 0) {
            dao.removeCartItem(productId)
            return@withContext
        }
        val product = dao.getProductById(productId)
        val current = dao.getCartItem(productId) ?: return@withContext
        val maxStock = product?.stock ?: quantity
        if (maxStock <= 0) {
            dao.removeCartItem(productId)
        } else {
            dao.upsertCartItem(current.copy(quantity = quantity.coerceAtMost(maxStock)))
        }
    }

    suspend fun removeFromCart(productId: Int) = dao.removeCartItem(productId)

    suspend fun clearCart() = dao.clearCart()

    // Order Placement
    suspend fun placeOrder(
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
        settings: StoreSettingsEntity,
        clearCartAfter: Boolean,
    ): Result<OrderEntity> = withContext(Dispatchers.IO) {
        val cleanMobile = normalizeMobile(customerMobile)
        if (customerName.trim().length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Please enter your full name."))
        }
        if (cleanMobile.length != 10) {
            return@withContext Result.failure(IllegalArgumentException("Please enter a valid 10-digit mobile number."))
        }
        if (deliveryAddress.trim().length < 6) {
            return@withContext Result.failure(IllegalArgumentException("Please enter your complete delivery address."))
        }
        if (items.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Your cart is empty."))
        }

        val mrpTotal = items.sumOf { it.originalPrice * it.quantity }
        val subtotal = items.sumOf { it.unitPrice * it.quantity }
        val discountTotal = max(0, mrpTotal - subtotal)
        val deliveryFee = calculateDeliveryFee(distanceKm, settings.freeRadiusKm, settings.perKmCharge)
        val grandTotal = subtotal + deliveryFee
        val orderId = generateOrderId()

        val lineItems = items.map {
            OrderLineItem(
                productId = it.productId,
                name = it.productName,
                quantity = it.quantity,
                unitPrice = it.unitPrice,
                originalPrice = it.originalPrice,
                imageRef = it.imageRef,
            )
        }

        val order = OrderEntity(
            orderId = orderId,
            customerMobile = cleanMobile,
            customerName = customerName.trim(),
            deliveryAddress = deliveryAddress.trim(),
            landmark = landmark.trim(),
            deliveryInstructions = instructions.trim(),
            latitude = latitude,
            longitude = longitude,
            distanceKm = distanceKm,
            itemsJson = encodeOrderItems(lineItems),
            subtotal = subtotal,
            discountTotal = discountTotal,
            deliveryFee = deliveryFee,
            grandTotal = grandTotal,
            paymentMethod = paymentMethod.name,
            paymentStatus = when (paymentMethod) {
                PaymentMethod.COD -> "Pay on Delivery"
                PaymentMethod.UPI -> "Awaiting UPI Confirmation"
                PaymentMethod.WALLET -> "Wallet Initiated"
            },
            status = OrderStatus.PLACED.name,
        )

        dao.insertOrder(order)
        items.forEach { dao.decrementStock(it.productId, it.quantity) }

        // Save customer address if registered
        val existingCustomer = dao.getCustomerByMobile(cleanMobile)
        if (existingCustomer != null) {
            dao.upsertCustomer(
                existingCustomer.copy(
                    name = customerName.trim(),
                    savedAddress = deliveryAddress.trim(),
                    landmark = landmark.trim(),
                    lastLat = latitude ?: existingCustomer.lastLat,
                    lastLng = longitude ?: existingCustomer.lastLng,
                ),
            )
        } else {
            // Create a lightweight guest-linked record so admin can track customer stats
            dao.upsertCustomer(
                CustomerEntity(
                    mobile = cleanMobile,
                    name = customerName.trim(),
                    pinHash = hashPin("0000"),
                    savedAddress = deliveryAddress.trim(),
                    landmark = landmark.trim(),
                    lastLat = latitude,
                    lastLng = longitude,
                ),
            )
        }

        if (clearCartAfter) {
            dao.clearCart()
        }
        Result.success(order)
    }

    // Admin Order Controls
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        dao.updateOrderStatus(orderId, status.name)
    }

    suspend fun updateOrderPaymentStatus(orderId: String, status: String) {
        dao.updateOrderPaymentStatus(orderId, status)
    }

    // Admin Product & Category CRUD
    suspend fun saveProduct(product: ProductEntity): Result<Unit> = withContext(Dispatchers.IO) {
        if (product.name.trim().isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Product name is required."))
        }
        if (product.originalPrice <= 0) {
            return@withContext Result.failure(IllegalArgumentException("Price must be greater than ₹0."))
        }
        val cleanDiscount = product.discountPrice.coerceIn(0, product.originalPrice)
        val clean = product.copy(
            name = product.name.trim(),
            description = product.description.trim(),
            discountPrice = if (cleanDiscount == 0) product.originalPrice else cleanDiscount,
            stock = product.stock.coerceAtLeast(0),
        )
        if (clean.id == 0) dao.insertProduct(clean) else dao.updateProduct(clean)
        Result.success(Unit)
    }

    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)

    suspend fun saveCategory(category: CategoryEntity): Result<Unit> = withContext(Dispatchers.IO) {
        if (category.name.trim().isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Category name is required."))
        }
        if (category.id == 0) {
            dao.insertCategory(category.copy(name = category.name.trim(), subtitle = category.subtitle.trim()))
        } else {
            dao.updateCategory(category.copy(name = category.name.trim(), subtitle = category.subtitle.trim()))
        }
        Result.success(Unit)
    }

    suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)

    suspend fun saveBanner(banner: BannerEntity) {
        if (banner.id == 0) dao.insertBanner(banner) else dao.updateBanner(banner)
    }

    suspend fun deleteBanner(banner: BannerEntity) = dao.deleteBanner(banner)

    suspend fun saveSettings(settings: StoreSettingsEntity) = dao.upsertSettings(settings)

    companion object {
        private val random = SecureRandom()

        fun normalizeMobile(input: String): String =
            input.filter { it.isDigit() }.takeLast(10)

        /**
         * Delivery Fee Rule:
         * - Up to freeRadiusKm (default 2 KM): FREE (₹0)
         * - Above freeRadiusKm: Round additional distance UP to next whole KM * perKmCharge (default ₹7/KM)
         * Examples (2 KM free, ₹7/KM): 1 KM -> ₹0, 2 KM -> ₹0, 3 KM -> ₹7, 4 KM -> ₹14, 5 KM -> ₹21, 6 KM -> ₹28, 10 KM -> ₹56
         */
        fun calculateDeliveryFee(distanceKm: Double, freeRadiusKm: Double = 2.0, perKmCharge: Int = 7): Int {
            val safeDistance = max(0.0, distanceKm)
            if (safeDistance <= freeRadiusKm + 1e-6) return 0
            val extraKm = ceil(safeDistance - freeRadiusKm).toInt()
            return extraKm * perKmCharge
        }

        fun generateOrderId(): String {
            val digits = (100000 + random.nextInt(900000)).toString()
            return "UG-$digits"
        }

        fun generateOtp(): String =
            (100000 + random.nextInt(900000)).toString()

        fun hashPin(pin: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest("ug_salt_$pin".toByteArray())
            return digest.joinToString("") { "%02x".format(it) }
        }

        fun encodeOrderItems(items: List<OrderLineItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject().apply {
                        put("productId", item.productId)
                        put("name", item.name)
                        put("quantity", item.quantity)
                        put("unitPrice", item.unitPrice)
                        put("originalPrice", item.originalPrice)
                        put("imageRef", item.imageRef)
                    },
                )
            }
            return array.toString()
        }

        fun decodeOrderItems(json: String): List<OrderLineItem> {
            return runCatching {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        add(
                            OrderLineItem(
                                productId = obj.optInt("productId", 0),
                                name = obj.optString("name", "Product"),
                                quantity = obj.optInt("quantity", 1),
                                unitPrice = obj.optInt("unitPrice", 0),
                                originalPrice = obj.optInt("originalPrice", 0),
                                imageRef = obj.optString("imageRef", "img_hero_banner"),
                            ),
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
