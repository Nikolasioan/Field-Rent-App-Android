package com.sportspot.app.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class LatLng(val latitude: Double, val longitude: Double)

/** The outcome of asking for the device's location, so screens can say exactly what to fix. */
sealed interface LocationResult {
    data class Found(val position: LatLng) : LocationResult
    data object PermissionDenied : LocationResult
    data object LocationOff : LocationResult
    data object Unavailable : LocationResult
}

/** Approximate location for "near me" search. Only used after the user grants permission, never stored. */
@Singleton
class LocationProvider @Inject constructor(@ApplicationContext private val context: Context) {

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    fun isLocationOn(): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return LocationManagerCompat.isLocationEnabled(manager)
    }

    suspend fun current(): LatLng? = (locate() as? LocationResult.Found)?.position

    /**
     * A fresh fix when one arrives in time, otherwise a recent last-known one (indoors a new fix can
     * take long, and a few minutes old position is still right for a radius of kilometres).
     */
    @SuppressLint("MissingPermission")
    suspend fun locate(): LocationResult {
        if (!hasPermission()) return LocationResult.PermissionDenied
        if (!isLocationOn()) return LocationResult.LocationOff
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cancellation = CancellationTokenSource()
        val fresh = withTimeoutOrNull(FIX_TIMEOUT_MS) {
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token).await()
        }
        cancellation.cancel()
        val location = fresh ?: client.lastLocation.await()?.takeIf { it.ageMillis() <= MAX_LAST_KNOWN_AGE_MS }
        return location?.let { LocationResult.Found(LatLng(it.latitude, it.longitude)) } ?: LocationResult.Unavailable
    }

    private fun Location.ageMillis(): Long = (SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos) / 1_000_000

    private suspend fun Task<Location?>.await(): Location? = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { if (cont.isActive) cont.resume(it) }
        addOnFailureListener { if (cont.isActive) cont.resume(null) }
        addOnCanceledListener { if (cont.isActive) cont.resume(null) }
    }

    private companion object {
        const val FIX_TIMEOUT_MS = 10_000L
        const val MAX_LAST_KNOWN_AGE_MS = 10 * 60_000L
    }
}
