package com.example.pw16.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.pw16.model.GeoEnergyObject
import com.example.pw16.model.UserGpsPosition
import kotlin.math.roundToInt

/**
 * Координатна мапа об'єктів підстанції з відображенням GPS-позиції користувача,
 * спливаючим вікном InfoWindow та фокусуванням на вибраному маркері.
 */
@Composable
fun GpsSubstationMap(
    objects: List<GeoEnergyObject>,
    userLocation: UserGpsPosition?,
    selectedId: Int?,
    showInfoWindow: Boolean,
    onMarkerClick: (GeoEnergyObject) -> Unit
) {
    val minLat = 50.4450
    val maxLat = 50.4565
    val minLon = 30.5140
    val maxLon = 30.5330

    fun toNormX(lon: Double): Float = ((lon - minLon) / (maxLon - minLon)).toFloat().coerceIn(0.06f, 0.94f)
    fun toNormY(lat: Double): Float = (1.0 - (lat - minLat) / (maxLat - minLat)).toFloat().coerceIn(0.08f, 0.92f)

    val selectedObj = objects.find { it.id == selectedId }
    val camShiftX by animateFloatAsState(
        targetValue = if (selectedObj != null) (0.5f - toNormX(selectedObj.longitude)) * 55f else 0f,
        label = "gpsCamX"
    )
    val camShiftY by animateFloatAsState(
        targetValue = if (selectedObj != null) (0.5f - toNormY(selectedObj.latitude)) * 38f else 0f,
        label = "gpsCamY"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(225.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEAF4EC))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
    ) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 44.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(Color(0xFFD2E5D6), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(Color(0xFFD2E5D6), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
        }

        // Поточна геолокація користувача
        userLocation?.let { pos ->
            val ux = (toNormX(pos.longitude) * w + camShiftX).coerceIn(22f, w - 22f)
            val uy = (toNormY(pos.latitude) * h + camShiftY).coerceIn(22f, h - 22f)
            Box(
                modifier = Modifier
                    .offset { IntOffset((ux - 11).roundToInt(), (uy - 11).roundToInt()) }
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E88E5))
                    .border(3.dp, Color.White, CircleShape)
            )
        }

        // Маркери енергетичних об'єктів
        objects.forEach { obj ->
            val isSelected = obj.id == selectedId
            val mx = (toNormX(obj.longitude) * w + camShiftX).coerceIn(28f, w - 28f)
            val my = (toNormY(obj.latitude) * h + camShiftY).coerceIn(28f, h - 28f)

            Box(
                modifier = Modifier
                    .offset { IntOffset((mx - 16).roundToInt(), (my - 16).roundToInt()) }
                    .size(if (isSelected) 34.dp else 26.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFFD84315) else Color(0xFF2E7D32))
                    .border(2.dp, Color.White, CircleShape)
                    .clickable { onMarkerClick(obj) },
                contentAlignment = Alignment.Center
            ) {
                Text("${obj.id}", color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }

        // Спливаюче вікно InfoWindow для вибраного маркера
        if (showInfoWindow && selectedObj != null) {
            Card(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(selectedObj.name, style = MaterialTheme.typography.titleSmall)
                    Text("${selectedObj.type.label} • ${selectedObj.powerMw} МВт", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(selectedObj.shortDesc, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}