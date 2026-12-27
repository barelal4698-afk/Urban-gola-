package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StoreSettingsEntity
import com.example.data.UrbanGolaRepository
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.util.Formatters

@Composable
fun DeliveryMapVisualizer(
    distanceKm: Double,
    settings: StoreSettingsEntity,
    modifier: Modifier = Modifier,
) {
    val fee = UrbanGolaRepository.calculateDeliveryFee(
        distanceKm = distanceKm,
        freeRadiusKm = settings.freeRadiusKm,
        perKmCharge = settings.perKmCharge,
    )
    val isFree = fee == 0

    Surface(
        modifier = modifier.fillMaxWidth(),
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
                Column {
                    Text(
                        text = "Gola Bazar Distance Map",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "From ${settings.shopLocationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isFree) EmeraldSoft else CrimsonSoft,
                ) {
                    Text(
                        text = if (isFree) "FREE (${Formatters.km(distanceKm)})" else "${Formatters.rupee(fee)} (${Formatters.km(distanceKm)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isFree) EmeraldSuccess else CrimsonPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
            ) {
                val center = Offset(size.width * 0.24f, size.height * 0.54f)
                val maxRadius = (size.width * 0.68f).coerceAtLeast(100f)

                // Soft grid lines
                val gridColor = Color(0xFFEDE2E1)
                var x = 0f
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += 42f
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += 42f
                }

                // 2 KM Free zone circle
                val freeRadiusPx = (size.height * 0.34f).coerceAtLeast(38f)
                drawCircle(
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    radius = freeRadiusPx,
                    center = center,
                )
                drawCircle(
                    color = EmeraldSuccess.copy(alpha = 0.55f),
                    radius = freeRadiusPx,
                    center = center,
                    style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                )

                // Distance marker normalized up to 12 km
                val ratio = (distanceKm / 12.0).coerceIn(0.08, 1.0).toFloat()
                val dest = Offset(
                    x = (center.x + ratio * (size.width - center.x - 28f)).coerceAtMost(size.width - 20f),
                    y = (center.y - (ratio * 16f)).coerceIn(22f, size.height - 22f),
                )

                // Route line
                drawLine(
                    color = if (isFree) EmeraldSuccess else CrimsonPrimary,
                    start = center,
                    end = dest,
                    strokeWidth = 5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                )

                // Shop marker
                drawCircle(color = CrimsonPrimary, radius = 14f, center = center)
                drawCircle(color = Color.White, radius = 6f, center = center)

                // Customer marker
                drawCircle(color = if (isFree) EmeraldSuccess else GoldAccent, radius = 13f, center = dest)
                drawCircle(color = Color.White, radius = 5.5f, center = dest)

                // Outer ring hint for paid zone
                drawCircle(
                    color = CrimsonPrimary.copy(alpha = 0.14f),
                    radius = maxRadius * 0.55f,
                    center = center,
                    style = Stroke(width = 1.5f),
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "● Shop: Gola Bazar",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonPrimary,
                )
                Text(
                    text = "◌ Free Zone ≤ ${settings.freeRadiusKm.toInt()} km",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSuccess,
                )
                Text(
                    text = "+${Formatters.rupee(settings.perKmCharge)}/km",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun DeliveryRateTable(
    settings: StoreSettingsEntity,
    modifier: Modifier = Modifier,
) {
    val samples = listOf(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 10.0)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Delivery Fee Schedule",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Up to ${settings.freeRadiusKm.toInt()} km FREE • Rounded up to next km above ${settings.freeRadiusKm.toInt()} km",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Distance", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text("Delivery Fee", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            samples.forEachIndexed { idx, km ->
                val fee = UrbanGolaRepository.calculateDeliveryFee(km, settings.freeRadiusKm, settings.perKmCharge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${km.toInt()} KM",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (fee == 0) "₹0 (FREE)" else Formatters.rupee(fee),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (fee == 0) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                    )
                }
                if (idx < samples.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                }
            }
        }
    }
}
