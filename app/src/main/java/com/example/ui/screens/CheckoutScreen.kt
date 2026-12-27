package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CartItemEntity
import com.example.data.OrderEntity
import com.example.data.PaymentMethod
import com.example.data.UrbanGolaRepository
import com.example.ui.components.DeliveryMapVisualizer
import com.example.ui.components.DeliveryRateTable
import com.example.ui.components.SimpleBackHeader
import com.example.ui.state.UrbanGolaUiState
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.util.Formatters
import com.example.util.LocationAndIntentHelper
import com.example.util.ProductImage
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun CheckoutScreen(
    state: UrbanGolaUiState,
    buyNowProductId: Int?,
    onBack: () -> Unit,
    onPlaceOrder: (
        name: String,
        mobile: String,
        address: String,
        landmark: String,
        instructions: String,
        lat: Double?,
        lng: Double?,
        distanceKm: Double,
        items: List<CartItemEntity>,
        paymentMethod: PaymentMethod,
        clearCartAfter: Boolean,
        onSuccess: (OrderEntity) -> Unit,
    ) -> Unit,
    onOrderPlaced: (OrderEntity) -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = state.settings

    val checkoutItems = remember(buyNowProductId, state.products, state.cartItems) {
        if (buyNowProductId != null) {
            val product = state.products.firstOrNull { it.id == buyNowProductId }
            if (product != null) {
                listOf(
                    CartItemEntity(
                        productId = product.id,
                        productName = product.name,
                        categoryName = product.categoryName,
                        originalPrice = product.originalPrice,
                        unitPrice = product.effectivePrice,
                        imageRef = product.imageRef,
                        quantity = 1,
                    ),
                )
            } else emptyList()
        } else {
            state.cartItems
        }
    }

    var customerName by remember(state.activeCustomer) {
        mutableStateOf(state.activeCustomer?.name ?: "")
    }
    var customerMobile by remember(state.activeCustomer) {
        mutableStateOf(state.activeCustomer?.mobile ?: "")
    }
    var address by remember(state.activeCustomer) {
        mutableStateOf(state.activeCustomer?.savedAddress ?: "")
    }
    var landmark by remember(state.activeCustomer) {
        mutableStateOf(state.activeCustomer?.landmark ?: "")
    }
    var instructions by remember { mutableStateOf("") }
    var distanceKm by remember { mutableDoubleStateOf(1.5) }
    var currentLat by remember { mutableStateOf<Double?>(state.activeCustomer?.lastLat) }
    var currentLng by remember { mutableStateOf<Double?>(state.activeCustomer?.lastLng) }
    var isLocating by remember { mutableStateOf(false) }
    var locationLabel by remember { mutableStateOf("Adjust distance manually or tap Use My Current Location") }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.COD) }

    val mrpTotal = checkoutItems.sumOf { it.originalPrice * it.quantity }
    val subtotal = checkoutItems.sumOf { it.unitPrice * it.quantity }
    val discount = max(0, mrpTotal - subtotal)
    val deliveryFee = UrbanGolaRepository.calculateDeliveryFee(distanceKm, settings.freeRadiusKm, settings.perKmCharge)
    val grandTotal = subtotal + deliveryFee

    fun fetchLocationAndCalculate() {
        isLocating = true
        scope.launch {
            val point = LocationAndIntentHelper.fetchCurrentLocation(context)
            isLocating = false
            if (point != null) {
                currentLat = point.latitude
                currentLng = point.longitude
                val computed = LocationAndIntentHelper.haversineKm(
                    settings.shopLat,
                    settings.shopLng,
                    point.latitude,
                    point.longitude,
                ).coerceIn(0.2, 25.0)
                distanceKm = (computed * 10.0).roundToInt() / 10.0
                locationLabel = "GPS pinned: %.4f, %.4f".format(point.latitude, point.longitude)
                onMessage("Location detected: ${Formatters.km(distanceKm)} from Gola Bazar")
            } else {
                locationLabel = "GPS unavailable — adjust your distance from Gola Bazar below"
                onMessage("Could not read GPS signal. Set distance manually below.")
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLocationAndCalculate()
        } else {
            locationLabel = "Location permission denied — manual distance mode active"
            onMessage("Location permission denied. Enter address & distance manually.")
        }
    }

    fun requestCurrentLocation() {
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCoarse || hasFine) {
            fetchLocationAndCalculate()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                ),
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SimpleBackHeader(
            title = "Checkout",
            subtitle = "Confirm delivery & payment details",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Customer Info
            item {
                CheckoutSectionCard(title = "1. Customer Details") {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_name_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customerMobile,
                        onValueChange = { customerMobile = it.filter(Char::isDigit).take(10) },
                        label = { Text("Mobile Number (10 digits) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_mobile_input"),
                    )
                }
            }

            // Delivery Address & Location
            item {
                CheckoutSectionCard(title = "2. Delivery Address & Distance") {
                    OutlinedButton(
                        onClick = { requestCurrentLocation() },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("use_current_location_button"),
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Detecting GPS location…")
                        } else {
                            Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use My Current Location")
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (currentLat != null) Icons.Outlined.CheckCircle else Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = if (currentLat != null) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = locationLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (currentLat != null) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Complete Delivery Address *") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_address_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it },
                        label = { Text("Landmark (near temple, school, chowk…)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Delivery Instructions (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Distance from Gola Bazar Shop: ${Formatters.km(distanceKm)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Slider(
                        value = distanceKm.toFloat(),
                        onValueChange = { distanceKm = (it * 2.0).roundToInt() / 2.0 },
                        valueRange = 0.5f..12f,
                        steps = 22,
                        colors = SliderDefaults.colors(
                            thumbColor = CrimsonPrimary,
                            activeTrackColor = CrimsonPrimary,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(1.0, 2.0, 3.0, 5.0, 10.0).forEach { kmPreset ->
                            FilterChip(
                                selected = distanceKm == kmPreset,
                                onClick = { distanceKm = kmPreset },
                                label = { Text("${kmPreset.toInt()} km") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonSoft,
                                    selectedLabelColor = CrimsonPrimary,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    DeliveryMapVisualizer(
                        distanceKm = distanceKm,
                        settings = settings,
                    )
                    Spacer(Modifier.height(10.dp))
                    DeliveryRateTable(settings = settings)
                }
            }

            // Payment Method
            item {
                CheckoutSectionCard(title = "3. Payment Method") {
                    PaymentMethod.entries.forEach { method ->
                        val selected = selectedPayment == method
                        val icon = when (method) {
                            PaymentMethod.COD -> Icons.Outlined.Payments
                            PaymentMethod.UPI -> Icons.Outlined.QrCode2
                            PaymentMethod.WALLET -> Icons.Outlined.AccountBalanceWallet
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("payment_${method.name.lowercase()}")
                                .clickable { selectedPayment = method },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) CrimsonSoft else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) CrimsonPrimary else MaterialTheme.colorScheme.outline,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { selectedPayment = method },
                                    colors = RadioButtonDefaults.colors(selectedColor = CrimsonPrimary),
                                )
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) CrimsonPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(method.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        method.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    if (selectedPayment == PaymentMethod.UPI) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = EmeraldSoft,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "After placing your order, tap Pay via UPI to launch your UPI app (${settings.upiId}). Live gateway verification requires merchant credentials.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSuccess,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }

            // Full Order Summary
            item {
                CheckoutSectionCard(title = "4. Order Summary") {
                    checkoutItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProductImage(
                                imageRef = item.imageRef,
                                contentDescription = item.productName,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productName,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Qty ${item.quantity} × ${Formatters.rupee(item.unitPrice)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = Formatters.rupee(item.unitPrice * item.quantity),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(8.dp))
                    SummaryRow("Subtotal", Formatters.rupee(subtotal))
                    if (discount > 0) {
                        SummaryRow("Discount Saved", "-${Formatters.rupee(discount)}", highlightColor = EmeraldSuccess)
                    }
                    SummaryRow(
                        label = "Delivery Fee (${Formatters.km(distanceKm)})",
                        value = if (deliveryFee == 0) "FREE (₹0)" else Formatters.rupee(deliveryFee),
                        highlightColor = if (deliveryFee == 0) EmeraldSuccess else CrimsonPrimary,
                    )
                    SummaryRow("Payment Method", selectedPayment.label)
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(8.dp))
                    SummaryRow(
                        label = "Grand Total",
                        value = Formatters.rupee(grandTotal),
                        bold = true,
                        highlightColor = CrimsonPrimary,
                    )
                }
            }
        }

        // Bottom Place Order Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column {
                    Text(
                        text = "Grand Total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = Formatters.rupee(grandTotal),
                        style = MaterialTheme.typography.headlineSmall,
                        color = CrimsonPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Button(
                    onClick = {
                        onPlaceOrder(
                            customerName,
                            customerMobile,
                            address,
                            landmark,
                            instructions,
                            currentLat,
                            currentLng,
                            distanceKm,
                            checkoutItems,
                            selectedPayment,
                            buyNowProductId == null,
                            onOrderPlaced,
                        )
                    },
                    enabled = checkoutItems.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("place_order_button"),
                ) {
                    Text("Place Order", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CheckoutSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
