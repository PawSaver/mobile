package com.pawsaver.app.feature.main.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
actual fun LocationMapPicker(
    modifier: Modifier,
    onLocationSelected: (latitude: Double, longitude: Double) -> Unit
) {
    val defaultLocation = LatLng(37.7749, -122.4194) // Default to San Francisco
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 15f)
    }
    var centerPosition by remember { mutableStateOf(defaultLocation) }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        onMapLoaded = {
            centerPosition = cameraPositionState.position.target
        },
    ) {
        // Marker stays in the center of the map
        Marker(
            state = MarkerState(position = cameraPositionState.position.target),
            title = "Selected Location"
        )
    }

    LaunchedEffect(cameraPositionState.position.target) {
        centerPosition = cameraPositionState.position.target
        onLocationSelected(
            centerPosition.latitude,
            centerPosition.longitude
        )
    }

}