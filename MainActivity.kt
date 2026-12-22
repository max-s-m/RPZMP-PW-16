package com.example.pw16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.pw16.ui.GpsLevel1
import com.example.pw16.ui.GpsLevel2
import com.example.pw16.ui.GpsLevel3
import com.example.pw16.ui.LevelSelector

private val GeoGreenPalette = lightColorScheme(
    primary = Color(0xFF2E7D32),
    secondary = Color(0xFF1565C0),
    primaryContainer = Color(0xFFC8E6C9)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = GeoGreenPalette) {
                var selectedLevel by remember { mutableStateOf(ComplexityLevel.BASIC) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column {
                        LevelSelector(selected = selectedLevel, onSelect = { selectedLevel = it })
                        when (selectedLevel) {
                            ComplexityLevel.BASIC -> GpsLevel1()
                            ComplexityLevel.MEDIUM -> GpsLevel2()
                            ComplexityLevel.ADVANCED -> GpsLevel3()
                        }
                    }
                }
            }
        }
    }
}