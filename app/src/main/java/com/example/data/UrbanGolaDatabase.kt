package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        CustomerEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        BannerEntity::class,
        StoreSettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class UrbanGolaDatabase : RoomDatabase() {
    abstract fun dao(): UrbanGolaDao

    companion object {
        @Volatile
        private var INSTANCE: UrbanGolaDatabase? = null

        fun getInstance(context: Context): UrbanGolaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UrbanGolaDatabase::class.java,
                    "urban_gola_db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

object SeedCatalogData {
    val categories = listOf(
        CategoryEntity(
            name = "Stationery",
            subtitle = "Notebooks, pens & office essentials",
            imageRef = "img_cat_tech_stationery",
            iconName = "edit",
            sortOrder = 1,
        ),
        CategoryEntity(
            name = "Clothes",
            subtitle = "Ethnic kurtas, shirts & daily wear",
            imageRef = "img_cat_fashion_jewellery",
            iconName = "checkroom",
            sortOrder = 2,
        ),
        CategoryEntity(
            name = "Mobile Accessories",
            subtitle = "Earbuds, chargers, cables & cases",
            imageRef = "img_cat_tech_stationery",
            iconName = "smartphone",
            sortOrder = 3,
        ),
        CategoryEntity(
            name = "Jewellery",
            subtitle = "Jhumkas, bangles & festive sets",
            imageRef = "img_cat_fashion_jewellery",
            iconName = "diamond",
            sortOrder = 4,
        ),
        CategoryEntity(
            name = "Snacks",
            subtitle = "Namkeen, cashews & tea-time bites",
            imageRef = "img_cat_food_snacks",
            iconName = "cookie",
            sortOrder = 5,
        ),
        CategoryEntity(
            name = "Fast Food",
            subtitle = "Hot burgers, samosas & fresh combos",
            imageRef = "img_cat_food_snacks",
            iconName = "fastfood",
            sortOrder = 6,
        ),
    )

    val banners = listOf(
        BannerEntity(
            tag = "WELCOME TO GOLA BAZAR",
            title = "Luxury Essentials, Delivered Home",
            subtitle = "Shop Easy • Order Fast • Home Delivery across Gola Bazar",
            imageRef = "img_hero_banner",
            isActive = true,
        ),
        BannerEntity(
            tag = "FREE DELIVERY • UP TO 2 KM",
            title = "₹0 Delivery Near Shop",
            subtitle = "Flat ₹7 per additional km beyond 2 km — transparent pricing",
            imageRef = "img_cat_food_snacks",
            isActive = true,
        ),
        BannerEntity(
            tag = "FESTIVE EDIT",
            title = "Up to 35% Off Fashion & Jewellery",
            subtitle = "Handpicked kurtas, gold-plated sets & everyday boutique styles",
            imageRef = "img_cat_fashion_jewellery",
            isActive = true,
        ),
    )

    val products = listOf(
        // Stationery
        ProductEntity(
            name = "Crimson Hardcover Journal",
            categoryName = "Stationery",
            description = "Premium A5 matte crimson linen notebook with 200 ruled cream pages and ribbon bookmark.",
            originalPrice = 349,
            discountPrice = 249,
            stock = 42,
            imageRef = "img_cat_tech_stationery",
            isFeatured = true,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Brushed Steel Fountain Pen",
            categoryName = "Stationery",
            description = "Smooth medium-nib metallic fountain pen with refillable ink cartridge and gift sleeve.",
            originalPrice = 499,
            discountPrice = 369,
            stock = 28,
            imageRef = "img_cat_tech_stationery",
            isFeatured = false,
            isBestSeller = false,
        ),
        ProductEntity(
            name = "Executive Study Combo Pack",
            categoryName = "Stationery",
            description = "Set of 3 spiral registers, 5 gel pens, highlighter trio, and sticky notes for students.",
            originalPrice = 399,
            discountPrice = 299,
            stock = 35,
            imageRef = "img_cat_tech_stationery",
            isFeatured = false,
            isBestSeller = true,
        ),
        // Clothes
        ProductEntity(
            name = "Festive Embroidered Cotton Kurta",
            categoryName = "Clothes",
            description = "Breathable pure cotton kurta featuring fine thread embroidery and classic mandarin collar.",
            originalPrice = 1499,
            discountPrice = 999,
            stock = 18,
            imageRef = "img_cat_fashion_jewellery",
            isFeatured = true,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Royal Silk Touch Dupatta",
            categoryName = "Clothes",
            description = "Soft festive drape finished with subtle golden zari border for celebrations and daily elegance.",
            originalPrice = 799,
            discountPrice = 549,
            stock = 24,
            imageRef = "img_cat_fashion_jewellery",
            isFeatured = false,
            isBestSeller = false,
        ),
        ProductEntity(
            name = "Signature Maroon Satin Shirt",
            categoryName = "Clothes",
            description = "Tailored slim-fit shirt in deep crimson satin blend, comfortable for evenings and events.",
            originalPrice = 1299,
            discountPrice = 899,
            stock = 14,
            imageRef = "img_hero_banner",
            isFeatured = true,
            isBestSeller = false,
        ),
        // Mobile Accessories
        ProductEntity(
            name = "Matte Black Wireless Earbuds",
            categoryName = "Mobile Accessories",
            description = "Rich bass Bluetooth 5.3 TWS earbuds with compact charging case and 28-hour playback.",
            originalPrice = 1999,
            discountPrice = 1299,
            stock = 22,
            imageRef = "img_cat_tech_stationery",
            isFeatured = true,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Braided 65W Fast Charge Cable",
            categoryName = "Mobile Accessories",
            description = "Tangle-free crimson nylon braided USB-C cable engineered for durability and rapid charging.",
            originalPrice = 449,
            discountPrice = 279,
            stock = 60,
            imageRef = "img_cat_tech_stationery",
            isFeatured = false,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Aurora Magnetic Wireless Pad",
            categoryName = "Mobile Accessories",
            description = "Sleek ultra-thin wireless charging pad compatible with Qi-enabled smartphones and earbuds.",
            originalPrice = 1499,
            discountPrice = 999,
            stock = 16,
            imageRef = "img_hero_banner",
            isFeatured = false,
            isBestSeller = false,
        ),
        // Jewellery
        ProductEntity(
            name = "Kundan Pearl Necklace & Jhumka",
            categoryName = "Jewellery",
            description = "Gold-plated bridal-inspired necklace paired with intricately sculpted drop jhumka earrings.",
            originalPrice = 1299,
            discountPrice = 799,
            stock = 19,
            imageRef = "img_cat_fashion_jewellery",
            isFeatured = true,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Twisted Gold Cuff Bracelet",
            categoryName = "Jewellery",
            description = "Minimalist anti-tarnish gold-toned cuff bangle accented with a sparkling solitaire stone.",
            originalPrice = 699,
            discountPrice = 449,
            stock = 30,
            imageRef = "img_hero_banner",
            isFeatured = false,
            isBestSeller = false,
        ),
        ProductEntity(
            name = "Classic Hoop Earring Duo",
            categoryName = "Jewellery",
            description = "Lightweight everyday polished gold hoops designed for comfortable all-day wear.",
            originalPrice = 399,
            discountPrice = 249,
            stock = 40,
            imageRef = "img_hero_banner",
            isFeatured = false,
            isBestSeller = true,
        ),
        // Snacks
        ProductEntity(
            name = "Peri-Peri Roasted Cashews 250g",
            categoryName = "Snacks",
            description = "Crunchy whole W320 cashews slow-roasted and lightly tossed in tangy aromatic masala.",
            originalPrice = 399,
            discountPrice = 299,
            stock = 50,
            imageRef = "img_cat_food_snacks",
            isFeatured = true,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Royal Dry Fruit Mix 400g",
            categoryName = "Snacks",
            description = "Handpicked almonds, figs, cashews, and dark chocolate bites packed for fresh snacking.",
            originalPrice = 549,
            discountPrice = 429,
            stock = 32,
            imageRef = "img_hero_banner",
            isFeatured = false,
            isBestSeller = false,
        ),
        ProductEntity(
            name = "Crispy Evening Namkeen Jar",
            categoryName = "Snacks",
            description = "Traditional spiced mixture with roasted peanuts and crunchy sev — sealed for crispness.",
            originalPrice = 180,
            discountPrice = 135,
            stock = 65,
            imageRef = "img_cat_food_snacks",
            isFeatured = false,
            isBestSeller = true,
        ),
        // Fast Food
        ProductEntity(
            name = "Urban Signature Cheese Burger",
            categoryName = "Fast Food",
            description = "Toasted brioche bun loaded with crispy herb patty, cheddar melt, fresh veggies & mint mayo.",
            originalPrice = 179,
            discountPrice = 129,
            stock = 40,
            imageRef = "img_cat_food_snacks",
            isFeatured = true,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Hot Punjabi Samosa Box (4 Pcs)",
            categoryName = "Fast Food",
            description = "Flaky golden samosas stuffed with spiced potato & green peas, served with tangy dip.",
            originalPrice = 120,
            discountPrice = 89,
            stock = 55,
            imageRef = "img_cat_food_snacks",
            isFeatured = false,
            isBestSeller = true,
        ),
        ProductEntity(
            name = "Gola Bazar Combo Platter",
            categoryName = "Fast Food",
            description = "Chef's fresh combo: 1 Signature Burger, 2 Mini Samosas, spiced cashews & creamy herb dip.",
            originalPrice = 299,
            discountPrice = 219,
            stock = 25,
            imageRef = "img_cat_food_snacks",
            isFeatured = true,
            isBestSeller = false,
        ),
    )
}
