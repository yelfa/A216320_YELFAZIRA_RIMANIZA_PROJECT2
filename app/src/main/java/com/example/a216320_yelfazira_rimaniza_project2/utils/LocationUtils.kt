package com.example.a216320_yelfazira_rimaniza_project2.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.a216320_yelfazira_rimaniza_project2.data.LocationPoint
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

@Suppress("MissingPermission", "DEPRECATION")
fun requestCurrentLocation(context: Context, onResult: (LocationPoint?) -> Unit) {
    if (!hasLocationPermission(context)) { onResult(null); return }
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val candidates = if (fineGranted) listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER) else listOf(LocationManager.NETWORK_PROVIDER)
    val providers = candidates.filter { provider -> runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false) }
    val lastKnown = providers.mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
        .maxByOrNull { it.time }?.takeIf { System.currentTimeMillis() - it.time < 2 * 60 * 60 * 1000L }

    fun deliver(location: Location) {
        Thread {
            val label = reverseGeocode(context, location.latitude, location.longitude)
                ?: "%.5f, %.5f".format(Locale.US, location.latitude, location.longitude)
            Handler(Looper.getMainLooper()).post {
                onResult(LocationPoint(location.latitude, location.longitude, label))
            }
        }.start()
    }
    if (lastKnown != null) { deliver(lastKnown); return }
    val provider = providers.firstOrNull()
    if (provider == null) { onResult(null); return }
    val finished = AtomicBoolean(false)
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (finished.compareAndSet(false, true)) {
                runCatching { manager.removeUpdates(this) }
                deliver(location)
            }
        }
        override fun onProviderEnabled(provider: String) = Unit
        override fun onProviderDisabled(provider: String) = Unit
        @Deprecated("Deprecated in Android")
        override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
    }
    runCatching {
        manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        Handler(Looper.getMainLooper()).postDelayed({
            if (finished.compareAndSet(false, true)) {
                runCatching { manager.removeUpdates(listener) }
                onResult(null)
            }
        }, 15_000L)
    }.onFailure { onResult(null) }
}

@Suppress("DEPRECATION")
fun reverseGeocodePoint(context: Context, latitude: Double, longitude: Double): LocationPoint {
    val label = if (Geocoder.isPresent()) runCatching {
        val address = Geocoder(context, Locale.getDefault()).getFromLocation(latitude, longitude, 1)?.firstOrNull()
        address?.featureName?.takeIf { it.isNotBlank() }
            ?: address?.subLocality?.takeIf { it.isNotBlank() }
            ?: address?.locality?.takeIf { it.isNotBlank() }
            ?: address?.getAddressLine(0)?.takeIf { it.isNotBlank() }
    }.getOrNull() else null
    val finalLabel = label ?: "Pickup point (%.5f, %.5f)".format(Locale.US, latitude, longitude)
    return LocationPoint(latitude, longitude, finalLabel)
}

@Suppress("DEPRECATION")
private fun reverseGeocode(context: Context, latitude: Double, longitude: Double): String? {
    if (!Geocoder.isPresent()) return null
    return runCatching {
        val address = Geocoder(context, Locale.getDefault()).getFromLocation(latitude, longitude, 1)?.firstOrNull()
        address?.featureName ?: address?.subLocality ?: address?.locality ?: address?.getAddressLine(0)
    }.getOrNull()
}
