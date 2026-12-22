package com.example.pw16.model

enum class StationObjectType(val label: String) {
    SUBSTATION_CORE("Головний блок"),
    TRANSFORMER("Трансформатор"),
    LINE_10KV("Лінія 10 кВ"),
    BACKUP_DIESEL("Резерв ДГУ")
}

enum class OperationalState(val label: String) {
    ACTIVE("Активний"),
    HIGH_LOAD("Навантажений"),
    STANDBY("Резерв")
}

data class GeoEnergyObject(
    val id: Int,
    val name: String,
    val type: StationObjectType,
    val shortDesc: String,
    val powerMw: Double,
    val state: OperationalState,
    val latitude: Double,
    val longitude: Double
)

data class UserGpsPosition(
    val latitude: Double,
    val longitude: Double,
    val sourceLabel: String
)