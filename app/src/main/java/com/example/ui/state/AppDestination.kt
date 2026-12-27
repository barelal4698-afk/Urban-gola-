package com.example.ui.state

sealed class AppDestination {
    data object Home : AppDestination()
    data class Category(val categoryName: String) : AppDestination()
    data class Search(val initialQuery: String = "") : AppDestination()
    data object Cart : AppDestination()
    data class Checkout(val buyNowProductId: Int? = null) : AppDestination()
    data class OrderSuccess(val orderId: String) : AppDestination()
    data object Orders : AppDestination()
    data class OrderTracking(val orderId: String) : AppDestination()
    data object Account : AppDestination()
    data object AdminLogin : AppDestination()
    data object AdminDashboard : AppDestination()
}
