package com.pawsaver.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.core.net.toUri
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.pawsaver.app.data.model.GpsPosition
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_open_in_maps
import com.pawsaver.app.ui.theme.AppIconSize
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

private const val DEFAULT_ZOOM = 15f
private const val PREVIEW_ZOOM = 16f
private const val DEFAULT_LAT = 40.181112
private const val DEFAULT_LON = 44.513611
private const val BADGE_ALPHA = 0.92f
private const val COORD_SCALE = 10_000.0

@Composable
actual fun LocationVisualizer(modifier: Modifier, gps: GpsPosition, title: String) {
    val context = LocalContext.current
    val currentLocation = LatLng(gps.latitude, gps.longitude)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLocation, PREVIEW_ZOOM)
    }
    var isMapLoaded by remember(gps) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button) { openLocationInMaps(context, gps, title) }
    ) {
        GoogleMap(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(gps, title) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Press) {
                                openLocationInMaps(context, gps, title)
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
            ),
            onMapLoaded = { isMapLoaded = true }
        ) {
            Marker(
                state = remember(currentLocation) { MarkerState(position = currentLocation) },
                title = title
            )
        }
        if (!isMapLoaded) {
            MapFallbackOverlay(gps = gps, title = title)
        }
        AppStatusBadge(
            label = stringResource(Res.string.core_open_in_maps),
            icon = Icons.Rounded.NearMe,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = BADGE_ALPHA),
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(AppSpacing.sm)
        )
    }
}

@Composable
private fun MapFallbackOverlay(gps: GpsPosition, title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            modifier = Modifier.padding(AppSpacing.lg)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(AppIconSize.lg)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${formatCoord(gps.latitude)}, ${formatCoord(gps.longitude)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatCoord(value: Double): String = (kotlin.math.round(value * COORD_SCALE) / COORD_SCALE).toString()

private fun openLocationInMaps(context: Context, gps: GpsPosition, title: String) {
    val encoded = Uri.encode(title)
    val mapsUri = "geo:${gps.latitude},${gps.longitude}?q=${gps.latitude},${gps.longitude}($encoded)&z=16"
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, mapsUri.toUri()))
    }
}

@Composable
actual fun LocationMapPicker(modifier: Modifier, onLocationSelected: (latitude: Double, longitude: Double) -> Unit) {
    val defaultLocation = LatLng(DEFAULT_LAT, DEFAULT_LON)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, DEFAULT_ZOOM)
    }
    val markerState = remember { MarkerState(position = defaultLocation) }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState
    ) {
        Marker(state = markerState)
    }

    LaunchedEffect(cameraPositionState.position.target) {
        val target = cameraPositionState.position.target
        markerState.position = target
        onLocationSelected(target.latitude, target.longitude)
    }
}
