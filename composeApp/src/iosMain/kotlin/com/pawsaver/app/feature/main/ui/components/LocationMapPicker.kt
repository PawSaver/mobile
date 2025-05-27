package com.pawsaver.app.feature.main.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.cValue
import kotlinx.cinterop.useContents
import platform.CoreLocation.CLLocationCoordinate2D
import platform.Foundation.NSLog
import platform.MapKit.MKCoordinateRegionMakeWithDistance
import platform.MapKit.MKMapView
import platform.MapKit.MKMapViewDelegateProtocol
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun LocationMapPicker(
    modifier: Modifier,
    onLocationSelected: (latitude: Double, longitude: Double) -> Unit,
) {
    // Default location (San Francisco: 37.7749°N, -122.4194°W)
    val defaultLocation =
        cValue<CLLocationCoordinate2D> {
            latitude = 37.7749
            longitude = -122.4194
        }
    var currentMapCenter by remember { mutableStateOf(defaultLocation) }

    // Log initial coordinates for debugging
    defaultLocation.useContents {
        NSLog("LocationMapPicker: Initial center at lat=$latitude, lng=$longitude")
    }

    // Validate coordinates
    if (!isValidCoordinate(defaultLocation)) {
        NSLog("LocationMapPicker: Invalid default coordinates, falling back to safe defaults")
        currentMapCenter =
            cValue {
                latitude = 37.7749
                longitude = -122.4194
            }
    }

    // Remember the map delegate to track region changes
    val mapViewDelegate =
        remember {
            object : NSObject(), MKMapViewDelegateProtocol {
                override fun mapView(
                    mapView: MKMapView,
                    regionDidChangeAnimated: Boolean,
                ) {
                    val newCenter = mapView.centerCoordinate
                    if (isValidCoordinate(newCenter)) {
                        currentMapCenter = newCenter
                        newCenter.useContents {
                            NSLog("LocationMapPicker: Map center updated to lat=$latitude, lng=$longitude")
                            onLocationSelected(latitude, longitude)
                        }
                    } else {
                        NSLog("LocationMapPicker: Invalid map center, ignoring update")
                    }
                }
            }
        }

    // Initialize MKMapView
    val mkMapView =
        remember {
            MKMapView().apply {
                mapType = platform.MapKit.MKMapTypeStandard
                showsBuildings = false
                showsUserLocation = false // Match Android behavior
                // Set initial region to a 500m span
                setRegion(
                    MKCoordinateRegionMakeWithDistance(
                        centerCoordinate = defaultLocation,
                        latitudinalMeters = 500.0,
                        longitudinalMeters = 500.0,
                    ),
                    animated = false,
                )
                userInteractionEnabled = true
                scrollEnabled = true
                zoomEnabled = true
                delegate = mapViewDelegate
            }
        }

    Box(modifier = modifier.fillMaxSize()) {
        // Native MapKit view
        UIKitView(
            factory = { mkMapView },
            modifier = Modifier.fillMaxSize(),
            properties =
                UIKitInteropProperties(
                    isInteractive = true,
                    isNativeAccessibilityEnabled = true,
                ),
        )

        // Center marker (visual overlay, not a native annotation)
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "Map Center Indicator",
            modifier =
                Modifier
                    .size(48.dp)
                    .align(Alignment.Center),
        )
    }
}

// Helper function to validate coordinates
@OptIn(ExperimentalForeignApi::class)
private fun isValidCoordinate(coordinate: CValue<CLLocationCoordinate2D>): Boolean =
    coordinate.useContents {
        latitude in -90.0..90.0 && longitude in -180.0..180.0 && latitude != 0.0 && longitude != 0.0
    }
