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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.UrbanGolaRepository
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.SimpleBackHeader
import com.example.ui.state.UrbanGolaUiState
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.util.Formatters
import com.example.util.LocationAndIntentHelper
import com.example.util.ProductImage

@Composable
fun OrdersHistoryScreen(
    state: UrbanGolaUiState,
    onBack: () -> Unit,
    onShopNow: () -> Unit,
    onOrderClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val orders = state.visibleOrders

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SimpleBackHeader(
            title = "My Orders",
            subtitle = if (state.activeCustomer != null) {
                "Showing orders for ${state.activeCustomer.name}"
            } else {
                "Recent orders on this device"
            },
            onBack = onBack,
        )

        if (orders.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.ReceiptLong,
                title = "No orders placed yet",
                subtitle = "Once you place an order at Urban Gola, track every delivery stage live here.",
                actionLabel = "Browse Store",
                onAction = onShopNow,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(orders, key = { it.orderId }) { order ->
                    val status = OrderStatus.fromStored(order.status)
                    val items = UrbanGolaRepository.decodeOrderItems(order.itemsJson)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOrderClick(order.orderId) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = order.orderId,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                OrderStatusChip(status = status)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${items.sumOf { it.quantity }} item(s) • ${Formatters.dateTime(order.createdAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = order.deliveryAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = PaymentMethod.fromStored(order.paymentMethod).label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${Formatters.rupee(order.grandTotal)} • Track →",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderSuccessScreen(
    order: OrderEntity?,
    upiId: String,
    onTrackOrder: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            modifier = Modifier.size(84.dp),
            shape = CircleShape,
            color = EmeraldSoft,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Order Confirmed",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Order Placed!",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        if (order != null) {
            Text(
                text = "Order ID: ${order.orderId}",
                style = MaterialTheme.typography.titleLarge,
                color = CrimsonPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Total ${Formatters.rupee(order.grandTotal)} (${if (order.deliveryFee == 0) "Free Delivery" else "incl. ${Formatters.rupee(order.deliveryFee)} delivery"})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            if (PaymentMethod.fromStored(order.paymentMethod) == PaymentMethod.UPI) {
                Button(
                    onClick = {
                        LocationAndIntentHelper.launchUpiPayment(
                            context = context,
                            upiId = upiId,
                            payeeName = "Urban Gola",
                            orderId = order.orderId,
                            amountRupees = order.grandTotal,
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Icon(Icons.Outlined.QrCode2, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pay ${Formatters.rupee(order.grandTotal)} via UPI")
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Button(
            onClick = onTrackOrder,
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Icon(Icons.Outlined.LocalShipping, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Track Order Live")
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onContinueShopping,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text("Continue Shopping")
        }
    }
}

@Composable
fun OrderTrackingScreen(
    order: OrderEntity?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SimpleBackHeader(
            title = order?.orderId ?: "Order Tracking",
            subtitle = if (order != null) "Placed ${Formatters.dateTime(order.createdAt)}" else "",
            onBack = onBack,
        )

        if (order == null) {
            EmptyStateView(
                icon = Icons.Outlined.ReceiptLong,
                title = "Order not found",
                subtitle = "This order record could not be loaded.",
                modifier = Modifier.weight(1f),
            )
            return@Column
        }

        val currentStatus = OrderStatus.fromStored(order.status)
        val lineItems = UrbanGolaRepository.decodeOrderItems(order.itemsJson)
        val journeySteps = listOf(
            OrderStatus.PLACED,
            OrderStatus.ACCEPTED,
            OrderStatus.PREPARING,
            OrderStatus.OUT_FOR_DELIVERY,
            OrderStatus.DELIVERED,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Live Status", style = MaterialTheme.typography.titleMedium)
                            OrderStatusChip(status = currentStatus)
                        }
                        Spacer(Modifier.height(14.dp))

                        if (currentStatus == OrderStatus.CANCELLED) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Cancel,
                                    contentDescription = null,
                                    tint = CrimsonPrimary,
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "This order was cancelled. Contact Urban Gola owners if you have any questions.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrimsonPrimary,
                                )
                            }
                        } else {
                            journeySteps.forEachIndexed { idx, step ->
                                val reached = currentStatus.stepIndex >= step.stepIndex
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(
                                                    if (reached) EmeraldSuccess else MaterialTheme.colorScheme.outline,
                                                    CircleShape,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                            )
                                        }
                                        if (idx < journeySteps.lastIndex) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(28.dp)
                                                    .background(
                                                        if (currentStatus.stepIndex > step.stepIndex) EmeraldSuccess
                                                        else MaterialTheme.colorScheme.outline,
                                                    ),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.padding(top = 2.dp)) {
                                        Text(
                                            text = step.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (currentStatus == step) FontWeight.Bold else FontWeight.Medium,
                                        )
                                        Text(
                                            text = if (currentStatus == step) "Current stage" else if (reached) "Completed" else "Pending",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (reached) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Delivery Details", style = MaterialTheme.typography.titleMedium)
                        Text("${order.customerName} • ${order.customerMobile}", style = MaterialTheme.typography.bodyMedium)
                        Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall)
                        if (order.landmark.isNotBlank()) {
                            Text("Landmark: ${order.landmark}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (order.deliveryInstructions.isNotBlank()) {
                            Text("Note: ${order.deliveryInstructions}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "Distance: ${Formatters.km(order.distanceKm)} • Payment: ${PaymentMethod.fromStored(order.paymentMethod).label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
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
                        Text("Items & Bill Summary", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        lineItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ProductImage(
                                    imageRef = item.imageRef,
                                    contentDescription = item.name,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text("Qty ${item.quantity} × ${Formatters.rupee(item.unitPrice)}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(Formatters.rupee(item.unitPrice * item.quantity), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Spacer(Modifier.height(8.dp))
                        SummaryRow("Subtotal", Formatters.rupee(order.subtotal))
                        if (order.discountTotal > 0) {
                            SummaryRow("Discount", "-${Formatters.rupee(order.discountTotal)}", highlightColor = EmeraldSuccess)
                        }
                        SummaryRow(
                            "Delivery Fee",
                            if (order.deliveryFee == 0) "FREE (₹0)" else Formatters.rupee(order.deliveryFee),
                            highlightColor = if (order.deliveryFee == 0) EmeraldSuccess else CrimsonPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        SummaryRow("Grand Total", Formatters.rupee(order.grandTotal), bold = true, highlightColor = CrimsonPrimary)
                    }
                }
            }
        }
    }
}
