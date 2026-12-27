package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoPoint(val latitude: Double, val longitude: Double)

object Formatters {
    private val inrFormat: NumberFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    private val dateTimeFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale("en", "IN"))

    fun rupee(amount: Int): String = "₹${inrFormat.format(amount)}"

    fun km(distance: Double): String = String.format(Locale.US, "%.1f km", distance)

    fun dateTime(millis: Long): String = dateTimeFormat.format(Date(millis))
}

object LocationAndIntentHelper {
    private const val EARTH_RADIUS_KM = 6371.0

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): GeoPoint? =
        suspendCancellableCoroutine { cont ->
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }

            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        cont.resume(GeoPoint(loc.latitude, loc.longitude))
                    } else {
                        client.lastLocation
                            .addOnSuccessListener { last ->
                                cont.resume(last?.let { GeoPoint(it.latitude, it.longitude) })
                            }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    cont.resume(null)
                }
        }

    fun dialPhone(context: Context, mobile: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$mobile")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun openMap(context: Context, lat: Double, lng: Double, label: String): Boolean = runCatching {
        val encoded = Uri.encode(label)
        val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encoded)")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun launchUpiPayment(
        context: Context,
        upiId: String,
        payeeName: String,
        orderId: String,
        amountRupees: Int,
    ): Boolean = runCatching {
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", payeeName)
            .appendQueryParameter("tr", orderId)
            .appendQueryParameter("tn", "Urban Gola Order $orderId")
            .appendQueryParameter("am", "$amountRupees.00")
            .appendQueryParameter("cu", "INR")
            .build()
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Pay with UPI"))
        true
    }.getOrDefault(false)
}
