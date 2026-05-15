package com.senac.restapi.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

sealed class LocationState {
    object Idle : LocationState()
    object Loading : LocationState()
    object PermissionRequired : LocationState()
    data class Success(val city: String) : LocationState()
    data class Error(val message: String) : LocationState()
}

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _locationState = MutableStateFlow<LocationState>(LocationState.Idle)
    val locationState: StateFlow<LocationState> = _locationState

    fun requestUserCity() {
        if (!hasLocationPermission()) {
            _locationState.value = LocationState.PermissionRequired
            return
        }

        _locationState.value = LocationState.Loading

        try {
            val lastLocation = getBestLastKnownLocation()
            if (lastLocation != null) {
                resolveCity(lastLocation)
                return
            }

            requestSingleLocationUpdate()
        } catch (exception: SecurityException) {
            _locationState.value = LocationState.PermissionRequired
        } catch (exception: Exception) {
            _locationState.value = LocationState.Error("Não foi possível obter a localização")
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun getBestLastKnownLocation(): Location? {
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        return providers
            .filter { locationManager.isProviderEnabled(it) }
            .mapNotNull { provider -> locationManager.getLastKnownLocation(provider) }
            .maxByOrNull { it.time }
    }

    private fun requestSingleLocationUpdate() {
        val provider = when {
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> null
        }

        if (provider == null) {
            _locationState.value = LocationState.Error("Ative a localização do aparelho")
            return
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                locationManager.removeUpdates(this)
                resolveCity(location)
            }

            override fun onProviderDisabled(provider: String) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
        }

        locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
    }

    private fun resolveCity(location: Location) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val addresses = Geocoder(appContext, Locale.getDefault())
                    .getFromLocation(location.latitude, location.longitude, 1)
                val city = addresses
                    ?.firstOrNull()
                    ?.let { address -> address.locality ?: address.subAdminArea ?: address.adminArea }

                _locationState.value = if (city.isNullOrBlank()) {
                    LocationState.Error("Cidade não encontrada para a localização atual")
                } else {
                    LocationState.Success(city)
                }
            } catch (exception: IOException) {
                _locationState.value = LocationState.Error("Erro ao converter localização em cidade")
            }
        }
    }
}
