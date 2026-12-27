package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class OrderStatus(val label: String, val stepIndex: Int) {
    PLACED("Order Placed", 0),
    ACCEPTED("Order Accepted", 1),
    PREPARING("Preparing Order", 2),
    OUT_FOR_DELIVERY("Out for Delivery", 3),
    DELIVERED("Delivered", 4),
    CANCELLED("Cancelled", -1);

    companion object {
        fun fromStored(value: String): OrderStatus =
            entries.firstOrNull { it.name == value } ?: PLACED
    }
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    COD("Cash on Delivery", "Pay when your order arrives at your doorstep"),
    UPI("UPI", "Pay via GPay, PhonePe, Paytm or any UPI app"),
    WALLET("Wallet", "Fast payment via Urban Gola / mobile wallet");

    companion object {
        fun fromStored(value: String): PaymentMethod =
            entries.firstOrNull { it.name == value } ?: COD
    }
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val subtitle: String,
    val imageRef: String,
    val iconName: String,
    val sortOrder: Int = 0,
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val categoryName: String,
    val description: String,
    val originalPrice: Int,
    val discountPrice: Int,
    val stock: Int,
    val imageRef: String,
    val isFeatured: Boolean = false,
    val isBestSeller: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val discountPercent: Int
        get() = if (originalPrice > 0 && discountPrice < originalPrice) {
            (((originalPrice - discountPrice) * 100f) / originalPrice).toInt()
        } else {
            0
        }

    val effectivePrice: Int
        get() = if (discountPrice in 1..originalPrice) discountPrice else originalPrice
}

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val mobile: String,
    val name: String,
    val pinHash: String,
    val savedAddress: String = "",
    val landmark: String = "",
    val lastLat: Double? = null,
    val lastLng: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val productName: String,
    val categoryName: String,
    val originalPrice: Int,
    val unitPrice: Int,
    val imageRef: String,
    val quantity: Int,
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val customerMobile: String,
    val customerName: String,
    val deliveryAddress: String,
    val landmark: String,
    val deliveryInstructions: String,
    val latitude: Double?,
    val longitude: Double?,
    val distanceKm: Double,
    val itemsJson: String,
    val subtotal: Int,
    val discountTotal: Int,
    val deliveryFee: Int,
    val grandTotal: Int,
    val paymentMethod: String,
    val paymentStatus: String,
    val status: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class OrderLineItem(
    val productId: Int,
    val name: String,
    val quantity: Int,
    val unitPrice: Int,
    val originalPrice: Int,
    val imageRef: String,
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tag: String,
    val title: String,
    val subtitle: String,
    val imageRef: String,
    val isActive: Boolean = true,
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val storeName: String = "URBAN GOLA",
    val tagline: String = "Your Local Shopping & Delivery Store",
    val shopLocationLabel: String = "Gola Bazar, India",
    val shopLat: Double = 26.3519,
    val shopLng: Double = 83.3469,
    val freeRadiusKm: Double = 2.0,
    val perKmCharge: Int = 7,
    val upiId: String = "urbangola@upi",
    val ownerOneName: String = "Ayush",
    val ownerOneMobile: String = "9695176228",
    val ownerTwoName: String = "Anuj",
    val ownerTwoMobile: String = "9118270901",
)
