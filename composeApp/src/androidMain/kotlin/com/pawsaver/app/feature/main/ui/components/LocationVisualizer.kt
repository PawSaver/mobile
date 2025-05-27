package com.pawsaver.app.feature.main.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventType
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.pawsaver.app.core.data.GpsPosition
import androidx.core.net.toUri

@Composable
actual fun LocationVisualizer(
    modifier: Modifier,
    gps: GpsPosition,
    title: String
) {
    val context = LocalContext.current
    val currentLocation = LatLng(gps.latitude, gps.longitude)
    val cameraPositionState = rememberCameraPositionState {
        position =
            CameraPosition.fromLatLngZoom(currentLocation, 16f) // Zoom level 15 (~1,000m span)
    }

    GoogleMap(
        modifier = modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.type == PointerEventType.Press) {
                        // Open Google Maps on click
                        val mapsUri =
                            "geo:${gps.latitude},${gps.longitude}?q=${gps.latitude},${gps.longitude}(${
                                Uri.encode(
                                    title
                                )
                            })&z=16".toUri()
                        val intent = Intent(Intent.ACTION_VIEW, mapsUri)
                        context.startActivity(intent)
                    }
                }
            }
        },
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isMyLocationEnabled = false),
        uiSettings = MapUiSettings(
            zoomGesturesEnabled = false,
            scrollGesturesEnabled = false,
            zoomControlsEnabled = false,
            compassEnabled = false,
            mapToolbarEnabled = false,
            myLocationButtonEnabled = false
        )
    ) {
        Marker(
            state = remember { MarkerState(position = currentLocation) },
            title = title
        )
    }
}