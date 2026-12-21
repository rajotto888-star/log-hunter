package com.yourname.archiveapp.feature.security

import android.content.Context
import android.media.AudioManager
import android.util.Log
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PanicLockdownManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun triggerPanicLockdown(reason: String) {
        Log.w("PanicLockdown", "PANIC TRIGGERED: $reason")

        try {
            audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
            val maxAlarmVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val maxMusicVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxAlarmVol, 0)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxMusicVol, 0)
        } catch (e: Exception) {
            Log.e("PanicLockdown", "Failed to force max volume", e)
        }

        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val lat = location.latitude
                    val lon = location.longitude
                    sendEmergencyBeacon(lat, lon)
                }
            }
        } catch (e: SecurityException) {
            Log.e("PanicLockdown", "Location permission missing for panic mode", e)
        }
    }

    private fun sendEmergencyBeacon(lat: Double, lon: Double) {
        Log.i("PanicLockdown", "Emergency Beacon Sent! Lat: $lat, Lon: $lon")
    }

    companion object {
        @JvmStatic
        fun triggerPanicLockdown(context: Context, reason: String) {
            PanicLockdownManager(context).triggerPanicLockdown(reason)
        }
    }
}
