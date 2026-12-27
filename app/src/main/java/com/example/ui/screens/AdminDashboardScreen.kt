package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BannerEntity
import com.example.data.CategoryEntity
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.ProductEntity
import com.example.data.StoreSettingsEntity
import com.example.ui.components.DeliveryRateTable
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.SimpleBackHeader
import com.example.ui.state.UrbanGolaUiState
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.util.Formatters
import com.example.util.LocationAndIntentHelper
import com.example.util.ProductImage

@Composable
fun AdminDashboardScreen(
    state: UrbanGolaUiState,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onSaveProduct: (ProductEntity, (Boolean) -> Unit) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onSaveCategory: (CategoryEntity, (Boolean) -> Unit) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onUpdatePaymentStatus: (String, String) -> Unit,
    onSaveBanner: (BannerEntity) -> Unit,
    onDeleteBanner: (BannerEntity) -> Unit,
    onSaveSettings: (StoreSettingsEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Products", "Categories", "Orders", "Settings")

    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showBannerDialog by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<BannerEntity?>(null) }

    val totalOrders = state.allOrders.size
    val pendingOrders = state.allOrders.count {
        val s = OrderStatus.fromStored(it.status)
        s == OrderStatus.PLACED || s == OrderStatus.ACCEPTED || s == OrderStatus.PREPARING || s == OrderStatus.OUT_FOR_DELIVERY
    }
    val deliveredOrders = state.allOrders.count { OrderStatus.fromStored(it.status) == OrderStatus.DELIVERED }
    val cancelledOrders = state.allOrders.count { OrderStatus.fromStored(it.status) == OrderStatus.CANCELLED }
    val totalRevenue = state.allOrders
        .filter { OrderStatus.fromStored(it.status) != OrderStatus.CANCELLED }
        .sumOf { it.grandTotal }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            when (activeTab) {
                1 -> FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductDialog = true
                    },
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_product_fab"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add product")
                }
                2 -> FloatingActionButton(
                    onClick = {
                        editingCategory = null
                        showCategoryDialog = true
                    },
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add category")
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            SimpleBackHeader(
                title = "Admin Dashboard",
                subtitle = "Signed in: +91 ${state.session.adminMobile.orEmpty()}",
                onBack = onBack,
                trailing = {
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("admin_logout_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = "Admin Logout",
                            tint = CrimsonPrimary,
                        )
                    }
                },
            )

            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = CrimsonPrimary,
                edgePadding = 12.dp,
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        text = { Text(title, fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Medium) },
                        modifier = Modifier.testTag("admin_tab_${title.lowercase()}"),
                    )
                }
            }

            when (activeTab) {
                0 -> AdminOverviewTab(
                    totalProducts = state.products.size,
                    totalCustomers = state.customers.size,
                    totalOrders = totalOrders,
                    pendingOrders = pendingOrders,
                    deliveredOrders = deliveredOrders,
                    cancelledOrders = cancelledOrders,
                    totalRevenue = totalRevenue,
                    state = state,
                )
                1 -> AdminProductsTab(
                    state = state,
                    onEdit = {
                        editingProduct = it
                        showProductDialog = true
                    },
                    onDelete = onDeleteProduct,
                )
                2 -> AdminCategoriesTab(
                    state = state,
                    onEdit = {
                        editingCategory = it
                        showCategoryDialog = true
                    },
                    onDelete = onDeleteCategory,
                )
                3 -> AdminOrdersTab(
                    state = state,
                    onUpdateStatus = onUpdateOrderStatus,
                    onUpdatePaymentStatus = onUpdatePaymentStatus,
                    onOpenMap = { lat, lng, label ->
                        LocationAndIntentHelper.openMap(context, lat, lng, label)
                    },
                )
                4 -> AdminSettingsTab(
                    state = state,
                    onSaveSettings = onSaveSettings,
                    onAddBanner = {
                        editingBanner = null
                        showBannerDialog = true
                    },
                    onEditBanner = {
                        editingBanner = it
                        showBannerDialog = true
                    },
                    onDeleteBanner = onDeleteBanner,
                    onLogout = onLogout,
                )
            }
        }
    }

    if (showProductDialog) {
        ProductEditorDialog(
            initial = editingProduct,
            categories = state.categories,
            onDismiss = { showProductDialog = false },
            onSave = { prod ->
                onSaveProduct(prod) { ok -> if (ok) showProductDialog = false }
            },
        )
    }
    if (showCategoryDialog) {
        CategoryEditorDialog(
            initial = editingCategory,
            onDismiss = { showCategoryDialog = false },
            onSave = { cat ->
                onSaveCategory(cat) { ok -> if (ok) showCategoryDialog = false }
            },
        )
    }
    if (showBannerDialog) {
        BannerEditorDialog(
            initial = editingBanner,
            onDismiss = { showBannerDialog = false },
            onSave = { banner ->
                onSaveBanner(banner)
                showBannerDialog = false
            },
        )
    }
}

@Composable
private fun AdminOverviewTab(
    totalProducts: Int,
    totalCustomers: Int,
    totalOrders: Int,
    pendingOrders: Int,
    deliveredOrders: Int,
    cancelledOrders: Int,
    totalRevenue: Int,
    state: UrbanGolaUiState,
) {
    val paymentRevenue = remember(state.allOrders) {
        PaymentMethod.entries.associateWith { method ->
            state.allOrders
                .filter { it.paymentMethod == method.name && OrderStatus.fromStored(it.status) != OrderStatus.CANCELLED }
                .sumOf { it.grandTotal }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CrimsonDeep,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("TOTAL REVENUE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Formatters.rupee(totalRevenue),
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Excluding cancelled orders • ${state.settings.shopLocationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldAccent,
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Products", totalProducts.toString(), CrimsonPrimary, CrimsonSoft, Modifier.weight(1f))
                MetricTile("Customers", totalCustomers.toString(), EmeraldSuccess, EmeraldSoft, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Total Orders", totalOrders.toString(), CrimsonDeep, CrimsonSoft, Modifier.weight(1f))
                MetricTile("Pending", pendingOrders.toString(), AmberWarn, AmberSoft, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Delivered", deliveredOrders.toString(), EmeraldSuccess, EmeraldSoft, Modifier.weight(1f))
                MetricTile("Cancelled", cancelledOrders.toString(), CrimsonPrimary, Color(0xFFF3EAEA), Modifier.weight(1f))
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Payment Method Breakdown", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    val maxVal = (paymentRevenue.values.maxOrNull() ?: 1).coerceAtLeast(1)
                    val barColors = listOf(CrimsonPrimary, EmeraldSuccess, GoldAccent)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                    ) {
                        val entries = PaymentMethod.entries
                        val slot = size.width / entries.size
                        entries.forEachIndexed { idx, method ->
                            val value = paymentRevenue[method] ?: 0
                            val h = (value.toFloat() / maxVal.toFloat()) * (size.height - 16f)
                            val barWidth = slot * 0.45f
                            val left = idx * slot + (slot - barWidth) / 2f
                            drawRoundRect(
                                color = Color(0xFFF0E6E5),
                                topLeft = Offset(left, 8f),
                                size = Size(barWidth, size.height - 16f),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                            drawRoundRect(
                                color = barColors[idx],
                                topLeft = Offset(left, size.height - 8f - h.coerceAtLeast(6f)),
                                size = Size(barWidth, h.coerceAtLeast(6f)),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        PaymentMethod.entries.forEach { method ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(method.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Text(Formatters.rupee(paymentRevenue[method] ?: 0), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = accent)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminProductsTab(
    state: UrbanGolaUiState,
    onEdit: (ProductEntity) -> Unit,
    onDelete: (ProductEntity) -> Unit,
) {
    var filterCat by remember { mutableStateOf("All") }
    val cats = listOf("All") + state.categories.map { it.name }
    val list = if (filterCat == "All") state.products else state.products.filter { it.categoryName == filterCat }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(cats) { cat ->
                FilterChip(
                    selected = filterCat == cat,
                    onClick = { filterCat = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(list, key = { it.id }) { prod ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProductImage(
                            imageRef = prod.imageRef,
                            contentDescription = prod.name,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(prod.categoryName, style = MaterialTheme.typography.labelSmall, color = CrimsonPrimary)
                            Text(
                                "${Formatters.rupee(prod.effectivePrice)} (MRP ${Formatters.rupee(prod.originalPrice)}) • Stock: ${prod.stock}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        IconButton(onClick = { onEdit(prod) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit product")
                        }
                        IconButton(onClick = { onDelete(prod) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete product", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    state: UrbanGolaUiState,
    onEdit: (CategoryEntity) -> Unit,
    onDelete: (CategoryEntity) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(state.categories, key = { it.id }) { cat ->
            val count = state.products.count { it.categoryName == cat.name }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProductImage(
                        imageRef = cat.imageRef,
                        contentDescription = cat.name,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.titleMedium)
                        Text("$count products • ${cat.subtitle}", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { onEdit(cat) }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit category")
                    }
                    IconButton(onClick = { onDelete(cat) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete category", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun AdminOrdersTab(
    state: UrbanGolaUiState,
    onUpdateStatus: (String, OrderStatus) -> Unit,
    onUpdatePaymentStatus: (String, String) -> Unit,
    onOpenMap: (Double, Double, String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.allOrders.isEmpty()) {
            item {
                Text(
                    text = "No customer orders yet. Orders placed in checkout appear immediately here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        items(state.allOrders, key = { it.orderId }) { order ->
            val current = OrderStatus.fromStored(order.status)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(order.orderId, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                        OrderStatusChip(status = current)
                    }
                    Text("${order.customerName} • +91 ${order.customerMobile}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall)
                    if (order.landmark.isNotBlank()) {
                        Text("Landmark: ${order.landmark}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "Total: ${Formatters.rupee(order.grandTotal)} (Del: ${Formatters.rupee(order.deliveryFee)}, ${Formatters.km(order.distanceKm)}) • ${PaymentMethod.fromStored(order.paymentMethod).label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text("Payment Status: ${order.paymentStatus}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (order.latitude != null && order.longitude != null) {
                        OutlinedButton(
                            onClick = { onOpenMap(order.latitude, order.longitude, "Delivery - ${order.customerName}") },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("View Live Customer Pin")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Text("Update Status", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(OrderStatus.entries) { status ->
                            FilterChip(
                                selected = current == status,
                                onClick = { onUpdateStatus(order.orderId, status) },
                                label = { Text(status.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (status == OrderStatus.CANCELLED) Color(0xFF8C1D18) else CrimsonPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                    if (order.paymentStatus != "Paid") {
                        OutlinedButton(
                            onClick = { onUpdatePaymentStatus(order.orderId, "Paid") },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Mark Payment as Paid")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    state: UrbanGolaUiState,
    onSaveSettings: (StoreSettingsEntity) -> Unit,
    onAddBanner: () -> Unit,
    onEditBanner: (BannerEntity) -> Unit,
    onDeleteBanner: (BannerEntity) -> Unit,
    onLogout: () -> Unit,
) {
    var freeRadius by remember(state.settings) { mutableStateOf(state.settings.freeRadiusKm.toString()) }
    var perKmRate by remember(state.settings) { mutableStateOf(state.settings.perKmCharge.toString()) }
    var upiId by remember(state.settings) { mutableStateOf(state.settings.upiId) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Delivery Charge Settings", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = freeRadius,
                        onValueChange = { freeRadius = it },
                        label = { Text("Free Delivery Radius (KM)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = perKmRate,
                        onValueChange = { perKmRate = it.filter(Char::isDigit) },
                        label = { Text("Charge per Extra KM (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("Store UPI ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onSaveSettings(
                                state.settings.copy(
                                    freeRadiusKm = freeRadius.toDoubleOrNull() ?: 2.0,
                                    perKmCharge = perKmRate.toIntOrNull() ?: 7,
                                    upiId = upiId.trim().ifEmpty { "urbangola@upi" },
                                ),
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Save Delivery Rules", color = Color.White)
                    }
                }
            }
        }

        item {
            DeliveryRateTable(settings = state.settings)
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Homepage Banners", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = onAddBanner, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                    state.banners.forEach { banner ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ProductImage(
                                    imageRef = banner.imageRef,
                                    contentDescription = banner.title,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(banner.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(banner.tag, style = MaterialTheme.typography.labelSmall, color = CrimsonPrimary)
                                }
                                IconButton(onClick = { onEditBanner(banner) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit banner")
                                }
                                IconButton(onClick = { onDeleteBanner(banner) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete banner", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text("Admin Logout", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
