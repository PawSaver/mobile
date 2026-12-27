package com.pawsaver.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pawsaver.app.data.model.GpsPosition

@Composable
expect fun LocationVisualizer(modifier: Modifier = Modifier, gps: GpsPosition, title: String)

@Composable
expect fun LocationMapPicker(
    modifier: Modifier = Modifier,
    onLocationSelected: (latitude: Double, longitude: Double) -> Unit
)
