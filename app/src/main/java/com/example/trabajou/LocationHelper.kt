package com.example.trabajou

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.content.ContextCompat
import android.widget.Toast

class LocationHelper(private val context: Context) {

    fun getCurrentLocation(): String {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            return "Permiso de ubicación no concedido"
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)

        return if (location != null) {
            "Lat: ${location.latitude}, Lng: ${location.longitude}"
        } else {
            "Ubicación no disponible"
        }
    }
}