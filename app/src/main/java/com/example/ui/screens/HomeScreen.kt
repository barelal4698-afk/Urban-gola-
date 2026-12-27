package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BannerEntity
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.UrbanGolaWordmark
import com.example.ui.components.categoryIcon
import com.example.ui.state.UrbanGolaUiState
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.util.Formatters
import com.example.util.LocationAndIntentHelper
import com.example.util.ProductImage
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    state: UrbanGolaUiState,
    onCategoryClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
    onAccountClick: () -> Unit,
    onAdminClick: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onBuyNow: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activeBanners = state.banners.filter { it.isActive }.ifEmpty {
        listOf(
            BannerEntity(
                tag = "URBAN GOLA",
                title = "Your Local Shopping & Delivery Store",
                subtitle = "Shop Easy • Order Fast • Home Delivery",
                imageRef = "img_hero_banner",
            ),
        )
    }
    val featured = state.products.filter { it.isFeatured }.ifEmpty { state.products.take(6) }
    val bestSellers = state.products.filter { it.isBestSeller }.ifEmpty { state.products.take(6) }
    val specialOffers = state.products.sortedByDescending { it.discountPercent }.take(6)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Luxury Sticky-Feel Top Header
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        UrbanGolaWordmark(modifier = Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onAdminClick,
                                modifier = Modifier.testTag("home_admin_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AdminPanelSettings,
                                    contentDescription = "Admin Portal",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(
                                onClick = onCartClick,
                                modifier = Modifier.testTag("home_cart_button"),
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (state.cartCount > 0) {
                                            Badge(containerColor = CrimsonPrimary) {
                                                Text(
                                                    text = state.cartCount.toString(),
                                                    color = Color.White,
                                                )
                                            }
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ShoppingCart,
                                        contentDescription = "Shopping Cart",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Interactive Search Bar Trigger
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("home_search_bar")
                            .clickable(onClick = onSearchClick),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Search stationery, clothes, earbuds, snacks…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Tagline strip
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(CrimsonDeep, CrimsonPrimary)),
                    )
                    .padding(horizontal = 16.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "Shop Easy • Order Fast • Home Delivery in ${state.settings.shopLocationLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Hero Promotional Banner Carousel
        item {
            Spacer(Modifier.height(14.dp))
            HeroBannerCarousel(
                banners = activeBanners,
                onShopNow = { onCategoryClick("All") },
            )
        }

        // Free Delivery within 2 KM Highlight Banner
        item {
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = EmeraldSoft,
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = EmeraldSuccess,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.LocalShipping,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FREE Delivery within ${state.settings.freeRadiusKm.toInt()} KM",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Just ${Formatters.rupee(state.settings.perKmCharge)}/km beyond ${state.settings.freeRadiusKm.toInt()} km from Gola Bazar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Shop by Category (6 sections)
        item {
            Spacer(Modifier.height(22.dp))
            SectionHeader(
                title = "Shop by Category",
                subtitle = "Six curated sections for everyday Gola Bazar shopping",
                actionLabel = "View All",
                onAction = { onCategoryClick("All") },
            )
            Spacer(Modifier.height(12.dp))
            CategoryGridSection(
                categories = state.categories,
                productCounts = state.products.groupingBy { it.categoryName }.eachCount(),
                onCategoryClick = onCategoryClick,
            )
        }

        // Featured Products Horizontal Showcase
        item {
            Spacer(Modifier.height(24.dp))
            SectionHeader(
                title = "Featured Picks",
                subtitle = "Handpicked luxury finds at local prices",
                actionLabel = "Explore",
                onAction = { onCategoryClick("All") },
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(featured, key = { "feat_${it.id}" }) { product ->
                    ProductCard(
                        product = product,
                        onCardClick = { onProductClick(product) },
                        onAddToCart = { onAddToCart(product) },
                        onBuyNow = { onBuyNow(product) },
                        modifier = Modifier.width(210.dp),
                    )
                }
            }
        }

        // Special Offers Banner Row
        item {
            Spacer(Modifier.height(24.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                color = CrimsonSoft,
                border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.25f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SPECIAL OFFERS",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonPrimary,
                                letterSpacing = 1.sp,
                            )
                            Text(
                                text = "Top Discounts Today",
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = CrimsonDeep,
                            )
                        }
                        Surface(
                            color = CrimsonPrimary,
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text(
                                text = "UP TO ${specialOffers.maxOfOrNull { it.discountPercent } ?: 35}% OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(specialOffers, key = { "offer_${it.id}" }) { product ->
                            SpecialOfferMiniCard(
                                product = product,
                                onClick = { onProductClick(product) },
                            )
                        }
                    }
                }
            }
        }

        // Best-Selling Products Grid (2 per row)
        item {
            Spacer(Modifier.height(24.dp))
            SectionHeader(
                title = "Best Sellers",
                subtitle = "Most ordered across Gola Bazar",
                actionLabel = "See All",
                onAction = { onCategoryClick("All") },
            )
            Spacer(Modifier.height(10.dp))
        }

        val chunkedBest = bestSellers.chunked(2)
        items(chunkedBest.size) { rowIndex ->
            val pair = chunkedBest[rowIndex]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { product ->
                    ProductCard(
                        product = product,
                        onCardClick = { onProductClick(product) },
                        onAddToCart = { onAddToCart(product) },
                        onBuyNow = { onBuyNow(product) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Contact Owners & Shop Location Footer Card
        item {
            Spacer(Modifier.height(22.dp))
            StoreContactFooter(
                storeName = state.settings.storeName,
                locationLabel = state.settings.shopLocationLabel,
                ownerOneName = state.settings.ownerOneName,
                ownerOneMobile = state.settings.ownerOneMobile,
                ownerTwoName = state.settings.ownerTwoName,
                ownerTwoMobile = state.settings.ownerTwoMobile,
                onCallOwner = { mobile -> LocationAndIntentHelper.dialPhone(context, mobile) },
                onOpenMap = {
                    LocationAndIntentHelper.openMap(
                        context,
                        state.settings.shopLat,
                        state.settings.shopLng,
                        "URBAN GOLA - ${state.settings.shopLocationLabel}",
                    )
                },
                onAccountClick = onAccountClick,
            )
        }
    }
}

@Composable
private fun HeroBannerCarousel(
    banners: List<BannerEntity>,
    onShopNow: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(4_500L)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val banner = banners[page]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clickable(onClick = onShopNow),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProductImage(
                        imageRef = banner.imageRef,
                        contentDescription = banner.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE87A0E10),
                                        Color(0xB89E1414),
                                        Color(0x35000000),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.76f)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = GoldAccent,
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text(
                                text = banner.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1F1607),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = banner.title,
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            lineHeight = 25.sp,
                            color = Color.White,
                            maxLines = 2,
                        )
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "Shop Now →",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrimsonPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
        if (banners.size > 1) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(banners.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) CrimsonPrimary else MaterialTheme.colorScheme.outline),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGridSection(
    categories: List<CategoryEntity>,
    productCounts: Map<String, Int>,
    onCategoryClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        categories.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { cat ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("category_tile_${cat.name.lowercase().replace(" ", "_")}")
                            .clickable { onCategoryClick(cat.name) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 1.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            ) {
                                ProductImage(
                                    imageRef = cat.imageRef,
                                    contentDescription = cat.name,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(CrimsonDeep.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(cat.iconName),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${productCounts[cat.name] ?: 0} items",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SpecialOfferMiniCard(
    product: ProductEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(142.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
            ) {
                ProductImage(
                    imageRef = product.imageRef,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    color = CrimsonPrimary,
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    modifier = Modifier.align(Alignment.TopStart),
                ) {
                    Text(
                        text = "${product.discountPercent}% OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = Formatters.rupee(product.effectivePrice),
                    style = MaterialTheme.typography.titleSmall,
                    color = CrimsonPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun StoreContactFooter(
    storeName: String,
    locationLabel: String,
    ownerOneName: String,
    ownerOneMobile: String,
    ownerTwoName: String,
    ownerTwoMobile: String,
    onCallOwner: (String) -> Unit,
    onOpenMap: () -> Unit,
    onAccountClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = CrimsonDeep,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            UrbanGolaWordmark(onLight = false)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "$storeName – Your Local Shopping & Delivery Store",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Shop Location: $locationLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onCallOwner(ownerOneMobile) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Call,
                        contentDescription = null,
                        tint = CrimsonDeep,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = ownerOneName,
                        color = CrimsonDeep,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Button(
                    onClick = { onCallOwner(ownerTwoMobile) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Call,
                        contentDescription = null,
                        tint = CrimsonDeep,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = ownerTwoName,
                        color = CrimsonDeep,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenMap,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Open Map", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onAccountClick,
                    border = BorderStroke(1.dp, GoldAccent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text("My Account", color = GoldAccent, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
