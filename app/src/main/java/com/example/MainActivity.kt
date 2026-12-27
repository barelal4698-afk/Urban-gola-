package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoryAndSearchScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderSuccessScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersHistoryScreen
import com.example.ui.screens.ProductDetailSheet
import com.example.ui.state.AppDestination
import com.example.ui.state.UrbanGolaViewModel
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.UrbanGolaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: UrbanGolaViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            UrbanGolaTheme(darkTheme = state.session.darkTheme) {
                UrbanGolaAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val destination: AppDestination,
    val badgeCount: Int = 0,
    val tag: String,
)

@Composable
private fun UrbanGolaAppRoot(viewModel: UrbanGolaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val adminOtp by viewModel.adminOtp.collectAsStateWithLifecycle()
    val selectedProduct by viewModel.selectedProductDetail.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val backstack = remember { mutableStateListOf<AppDestination>(AppDestination.Home) }
    val current = backstack.lastOrNull() ?: AppDestination.Home

    fun navigate(dest: AppDestination) {
        if (backstack.lastOrNull() != dest) {
            backstack.add(dest)
        }
    }

    fun navigateTab(dest: AppDestination) {
        backstack.clear()
        backstack.add(AppDestination.Home)
        if (dest != AppDestination.Home) backstack.add(dest)
    }

    fun popBack() {
        if (backstack.size > 1) {
            backstack.removeAt(backstack.lastIndex)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Intercept system back button for secondary destinations
    BackHandler(enabled = backstack.size > 1) {
        popBack()
    }

    val showBottomOrRailNav = current is AppDestination.Home ||
        current is AppDestination.Category ||
        current is AppDestination.Cart ||
        current is AppDestination.Orders ||
        current is AppDestination.Account

    val tabs = listOf(
        NavTab("Home", Icons.Filled.Home, Icons.Outlined.Home, AppDestination.Home, tag = "nav_home"),
        NavTab("Shop", Icons.Filled.GridView, Icons.Outlined.GridView, AppDestination.Category("All"), tag = "nav_shop"),
        NavTab("Cart", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, AppDestination.Cart, badgeCount = state.cartCount, tag = "nav_cart"),
        NavTab("Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, AppDestination.Orders, tag = "nav_orders"),
        NavTab("Account", Icons.Filled.Person, Icons.Outlined.Person, AppDestination.Account, tag = "nav_account"),
    )

    fun isTabSelected(tab: NavTab): Boolean = when (tab.destination) {
        is AppDestination.Home -> current is AppDestination.Home
        is AppDestination.Category -> current is AppDestination.Category
        is AppDestination.Cart -> current is AppDestination.Cart
        is AppDestination.Orders -> current is AppDestination.Orders || current is AppDestination.OrderTracking
        is AppDestination.Account -> current is AppDestination.Account
        else -> false
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && showBottomOrRailNav

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomOrRailNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 4.dp,
                    ) {
                        tabs.forEach { tab ->
                            val selected = isTabSelected(tab)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.destination) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab.badgeCount > 0) {
                                                Badge(containerColor = CrimsonPrimary) {
                                                    Text(tab.badgeCount.toString(), color = Color.White)
                                                }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonPrimary,
                                    selectedTextColor = CrimsonPrimary,
                                    indicatorColor = CrimsonSoft,
                                ),
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        tabs.forEach { tab ->
                            val selected = isTabSelected(tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.destination) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab.badgeCount > 0) {
                                                Badge(containerColor = CrimsonPrimary) {
                                                    Text(tab.badgeCount.toString(), color = Color.White)
                                                }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = current, label = "screen_transition") { dest ->
                        when (dest) {
                            is AppDestination.Home -> HomeScreen(
                                state = state,
                                onCategoryClick = { cat -> navigate(AppDestination.Category(cat)) },
                                onSearchClick = { navigate(AppDestination.Search()) },
                                onCartClick = { navigate(AppDestination.Cart) },
                                onAccountClick = { navigate(AppDestination.Account) },
                                onAdminClick = {
                                    navigate(
                                        if (state.isAdminLoggedIn) AppDestination.AdminDashboard
                                        else AppDestination.AdminLogin,
                                    )
                                },
                                onProductClick = { viewModel.openProductDetail(it) },
                                onAddToCart = { viewModel.addToCart(it) },
                                onBuyNow = { navigate(AppDestination.Checkout(buyNowProductId = it.id)) },
                            )

                            is AppDestination.Category -> CategoryAndSearchScreen(
                                state = state,
                                initialCategory = dest.categoryName,
                                initialQuery = "",
                                showSearchFocus = false,
                                onBack = ::popBack,
                                onCartClick = { navigate(AppDestination.Cart) },
                                onProductClick = { viewModel.openProductDetail(it) },
                                onAddToCart = { viewModel.addToCart(it) },
                                onBuyNow = { navigate(AppDestination.Checkout(buyNowProductId = it.id)) },
                            )

                            is AppDestination.Search -> CategoryAndSearchScreen(
                                state = state,
                                initialCategory = "All",
                                initialQuery = dest.initialQuery,
                                showSearchFocus = true,
                                onBack = ::popBack,
                                onCartClick = { navigate(AppDestination.Cart) },
                                onProductClick = { viewModel.openProductDetail(it) },
                                onAddToCart = { viewModel.addToCart(it) },
                                onBuyNow = { navigate(AppDestination.Checkout(buyNowProductId = it.id)) },
                            )

                            is AppDestination.Cart -> CartScreen(
                                state = state,
                                onBack = ::popBack,
                                onShopNow = { navigateTab(AppDestination.Category("All")) },
                                onUpdateQty = viewModel::updateCartQuantity,
                                onRemove = viewModel::removeCartItem,
                                onProceedCheckout = { navigate(AppDestination.Checkout()) },
                            )

                            is AppDestination.Checkout -> CheckoutScreen(
                                state = state,
                                buyNowProductId = dest.buyNowProductId,
                                onBack = ::popBack,
                                onPlaceOrder = { name, mobile, addr, lm, inst, lat, lng, km, items, pm, clear, cb ->
                                    viewModel.placeOrder(
                                        name, mobile, addr, lm, inst, lat, lng, km, items, pm, clear, cb,
                                    )
                                },
                                onOrderPlaced = { order ->
                                    backstack.removeAt(backstack.lastIndex)
                                    navigate(AppDestination.OrderSuccess(order.orderId))
                                },
                                onMessage = viewModel::emitMessage,
                            )

                            is AppDestination.OrderSuccess -> OrderSuccessScreen(
                                order = state.allOrders.firstOrNull { it.orderId == dest.orderId },
                                upiId = state.settings.upiId,
                                onTrackOrder = {
                                    backstack.removeAt(backstack.lastIndex)
                                    navigate(AppDestination.OrderTracking(dest.orderId))
                                },
                                onContinueShopping = { navigateTab(AppDestination.Home) },
                            )

                            is AppDestination.Orders -> OrdersHistoryScreen(
                                state = state,
                                onBack = ::popBack,
                                onShopNow = { navigateTab(AppDestination.Category("All")) },
                                onOrderClick = { id -> navigate(AppDestination.OrderTracking(id)) },
                            )

                            is AppDestination.OrderTracking -> OrderTrackingScreen(
                                order = state.allOrders.firstOrNull { it.orderId == dest.orderId },
                                onBack = ::popBack,
                            )

                            is AppDestination.Account -> AccountScreen(
                                state = state,
                                onBack = ::popBack,
                                onRegister = viewModel::registerCustomer,
                                onLogin = viewModel::loginCustomer,
                                onSaveProfile = viewModel::updateCustomerProfile,
                                onLogout = viewModel::logoutCustomer,
                                onOrdersClick = { navigate(AppDestination.Orders) },
                                onAdminPortalClick = {
                                    navigate(
                                        if (state.isAdminLoggedIn) AppDestination.AdminDashboard
                                        else AppDestination.AdminLogin,
                                    )
                                },
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                            )

                            is AppDestination.AdminLogin -> AdminLoginScreen(
                                otpState = adminOtp,
                                onRequestOtp = viewModel::requestAdminOtp,
                                onVerifyOtp = viewModel::verifyAdminOtp,
                                onResetOtp = viewModel::resetAdminOtp,
                                onVerified = {
                                    backstack.removeAt(backstack.lastIndex)
                                    navigate(AppDestination.AdminDashboard)
                                },
                                onBack = ::popBack,
                            )

                            is AppDestination.AdminDashboard -> {
                                if (!state.isAdminLoggedIn) {
                                    AdminLoginScreen(
                                        otpState = adminOtp,
                                        onRequestOtp = viewModel::requestAdminOtp,
                                        onVerifyOtp = viewModel::verifyAdminOtp,
                                        onResetOtp = viewModel::resetAdminOtp,
                                        onVerified = { },
                                        onBack = ::popBack,
                                    )
                                } else {
                                    AdminDashboardScreen(
                                        state = state,
                                        onBack = ::popBack,
                                        onLogout = { viewModel.logoutAdmin { navigateTab(AppDestination.Home) } },
                                        onSaveProduct = viewModel::saveProduct,
                                        onDeleteProduct = viewModel::deleteProduct,
                                        onSaveCategory = viewModel::saveCategory,
                                        onDeleteCategory = viewModel::deleteCategory,
                                        onUpdateOrderStatus = viewModel::updateOrderStatus,
                                        onUpdatePaymentStatus = viewModel::updateOrderPaymentStatus,
                                        onSaveBanner = viewModel::saveBanner,
                                        onDeleteBanner = viewModel::deleteBanner,
                                        onSaveSettings = viewModel::saveStoreSettings,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedProduct?.let { prod ->
        ProductDetailSheet(
            product = prod,
            settings = state.settings,
            onDismiss = { viewModel.openProductDetail(null) },
            onAddToCart = viewModel::addToCart,
            onBuyNow = { navigate(AppDestination.Checkout(buyNowProductId = it.id)) },
        )
    }
}
