package com.example.pw16.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw16.model.GeoEnergyObject
import com.example.pw16.model.OperationalState
import com.example.pw16.model.StationObjectType
import com.example.pw16.model.UserGpsPosition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class GpsMapViewModel(application: Application) : AndroidViewModel(application) {

    private val locationManager =
        application.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val allObjects = listOf(
        GeoEnergyObject(1, "Підстанція АУ-17 (Центр)", StationObjectType.SUBSTATION_CORE, "Головний щит автоматизованого управління 110/10 кВ.", 64.0, OperationalState.ACTIVE, 50.4505, 30.5234),
        GeoEnergyObject(2, "Трансформатор Т1", StationObjectType.TRANSFORMER, "Автотрансформатор 40 МВА з телеметрією масла.", 36.4, OperationalState.HIGH_LOAD, 50.4535, 30.5175),
        GeoEnergyObject(3, "Фідер Північ 10 кВ", StationObjectType.LINE_10KV, "Кабельна лінія з автоматичним перемиканням секцій.", 14.8, OperationalState.ACTIVE, 50.4548, 30.5302),
        GeoEnergyObject(4, "Резервна ДГУ-17", StationObjectType.BACKUP_DIESEL, "Дизель-генераторна установка аварійного живлення.", 5.5, OperationalState.STANDBY, 50.4468, 30.5270),
        GeoEnergyObject(5, "Фідер Захід 10 кВ", StationObjectType.LINE_10KV, "Живлення очисних споруд та проммайданчика.", 22.1, OperationalState.HIGH_LOAD, 50.4475, 30.5162)
    )

    private val _hasPermission = MutableStateFlow(checkPermission())
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _userLocation = MutableStateFlow<UserGpsPosition?>(null)
    val userLocation: StateFlow<UserGpsPosition?> = _userLocation.asStateFlow()

    private val _gpsStatusMessage = MutableStateFlow("Очікування перевірки дозволу GPS")
    val gpsStatusMessage: StateFlow<String> = _gpsStatusMessage.asStateFlow()

    private val _selectedObjectId = MutableStateFlow<Int?>(null)
    val selectedObjectId: StateFlow<Int?> = _selectedObjectId.asStateFlow()

    private val _typeFilter = MutableStateFlow<StationObjectType?>(null)
    val typeFilter: StateFlow<StationObjectType?> = _typeFilter.asStateFlow()

    private val _stateFilter = MutableStateFlow<OperationalState?>(null)
    val stateFilter: StateFlow<OperationalState?> = _stateFilter.asStateFlow()

    private val _sortByPowerDesc = MutableStateFlow(true)
    val sortByPowerDesc: StateFlow<Boolean> = _sortByPowerDesc.asStateFlow()

    val filteredObjects: StateFlow<List<GeoEnergyObject>> =
        combine(_typeFilter, _stateFilter, _sortByPowerDesc) { type, state, desc ->
            val filtered = allObjects.filter { obj ->
                (type == null || obj.type == type) && (state == null || obj.state == state)
            }
            if (desc) filtered.sortedByDescending { it.powerMw } else filtered.sortedBy { it.powerMw }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allObjects)

    private val gpsListener = LocationListener { location ->
        _userLocation.value = UserGpsPosition(
            latitude = location.latitude,
            longitude = location.longitude,
            sourceLabel = "GPS (оновлення)"
        )
        _gpsStatusMessage.value = "GPS оновлено: ${String.format("%.4f", location.latitude)}, ${String.format("%.4f", location.longitude)}"
    }

    fun checkPermission(): Boolean {
        val ctx = getApplication<Application>()
        val fine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun onPermissionResult(granted: Boolean) {
        _hasPermission.value = granted
        if (granted) {
            fetchCurrentGpsLocation()
        } else {
            _gpsStatusMessage.value = "Дозвіл на геолокацію відхилено. Надайте доступ або увімкніть імітацію GPS."
        }
    }

    /**
     * Отримання поточної геолокації через LocationManager з обробкою відсутності дозволу
     * та fallback, якщо на емуляторі ще не передано GPS-точку.
     */
    @SuppressLint("MissingPermission")
    fun fetchCurrentGpsLocation() {
        val granted = checkPermission()
        _hasPermission.value = granted
        if (!granted) {
            _gpsStatusMessage.value = "Відсутній дозвіл ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION"
            return
        }

        try {
            val lastGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            if (lastGps != null) {
                _userLocation.value = UserGpsPosition(
                    latitude = lastGps.latitude,
                    longitude = lastGps.longitude,
                    sourceLabel = "LocationManager"
                )
                _gpsStatusMessage.value = "Позиція отримана: ${String.format("%.4f", lastGps.latitude)}, ${String.format("%.4f", lastGps.longitude)}"
            } else {
                // Якщо емулятор ще не має збереженої точки GPS, підписуємося на оновлення
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 5f, gpsListener)
                }
                _gpsStatusMessage.value = "Сигнал GPS відсутній на емуляторі (надішліть координати або використайте тест-позицію)"
            }
        } catch (e: SecurityException) {
            _gpsStatusMessage.value = "Помилка доступу до GPS: ${e.message}"
        }
    }

    fun setSimulatedPositionNearSubstation() {
        _userLocation.value = UserGpsPosition(
            latitude = 50.4512,
            longitude = 30.5210,
            sourceLabel = "Тестова позиція біля ПС-17"
        )
        _gpsStatusMessage.value = "Активна тестова GPS-точка біля підстанції (50.4512, 30.5210)"
    }

    fun selectObject(id: Int?) { _selectedObjectId.value = id }
    fun setTypeFilter(type: StationObjectType?) { _typeFilter.value = type }
    fun setStateFilter(state: OperationalState?) { _stateFilter.value = state }
    fun toggleSortOrder() { _sortByPowerDesc.value = !_sortByPowerDesc.value }

    fun distanceKmTo(obj: GeoEnergyObject, user: UserGpsPosition?): String {
        if (user == null) return "—"
        val results = FloatArray(1)
        Location.distanceBetween(user.latitude, user.longitude, obj.latitude, obj.longitude, results)
        return String.format("%.2f км", results[0] / 1000f)
    }

    override fun onCleared() {
        super.onCleared()
        locationManager.removeUpdates(gpsListener)
    }
}