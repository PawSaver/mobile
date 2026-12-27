package com.pawsaver.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.pawsaver.app.data.model.GpsPosition
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_map_center
import com.pawsaver.app.ui.theme.AppIconSize
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import kotlinx.cinterop.cValue
import kotlinx.cinterop.useContents
import org.jetbrains.compose.resources.stringResource
import platform.CoreLocation.CLLocationCoordinate2D
import platform.Foundation.NSSelectorFromString
import platform.Foundation.NSURL
import platform.MapKit.MKCoordinateRegionMakeWithDistance
import platform.MapKit.MKMapTypeStandard
import platform.MapKit.MKMapView
import platform.MapKit.MKMapViewDelegateProtocol
import platform.MapKit.MKPointAnnotation
import platform.UIKit.UIApplication
import platform.UIKit.UIGestureRecognizer
import platform.UIKit.UIGestureRecognizerDelegateProtocol
import platform.UIKit.UITapGestureRecognizer
import platform.darwin.NSObject

private const val DEFAULT_LAT = 40.181112
private const val DEFAULT_LON = 44.513611
private const val DEFAULT_SPAN_METERS = 500.0

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun LocationVisualizer(modifier: Modifier, gps: GpsPosition, title: String) {
    val location = cValue<CLLocationCoordinate2D> {
        latitude = gps.latitude
        longitude = gps.longitude
    }
    val annotation = remember(gps, title) {
        MKPointAnnotation().apply {
            setCoordinate(location)
            setTitle(title)
        }
    }
    val tapTarget = remember(gps, title) {
        object : NSObject() {
            @ObjCAction
            fun onTap() {
                val url = NSURL(string = "maps://?q=$title&ll=${gps.latitude},${gps.longitude}&z=15")
                if (UIApplication.sharedApplication.canOpenURL(url)) {
                    UIApplication.sharedApplication.openURL(url, mapOf<Any?, Any?>(), null)
                }
            }
        }
    }
    val tapDelegate = remember {
        object : NSObject(), UIGestureRecognizerDelegateProtocol {
            override fun gestureRecognizerShouldBegin(gestureRecognizer: UIGestureRecognizer): Boolean = true
        }
    }
    val mkMapView = remember {
        MKMapView().apply {
            addAnnotation(annotation)
            userInteractionEnabled = true
            scrollEnabled = false
            zoomEnabled = false
            rotateEnabled = false
            pitchEnabled = false
            val gesture = UITapGestureRecognizer(
                target = tapTarget,
                action = NSSelectorFromString("onTap")
            ).apply {
                delegate = tapDelegate
            }
            addGestureRecognizer(gesture)
        }
    }

    UIKitView(
        factory = { mkMapView },
        modifier = modifier,
        update = { map ->
            map.setRegion(
                MKCoordinateRegionMakeWithDistance(location, DEFAULT_SPAN_METERS, DEFAULT_SPAN_METERS),
                animated = false
            )
        },
        properties = UIKitInteropProperties(isInteractive = true, isNativeAccessibilityEnabled = true)
    )
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun LocationMapPicker(modifier: Modifier, onLocationSelected: (latitude: Double, longitude: Double) -> Unit) {
    val defaultLocation = cValue<CLLocationCoordinate2D> {
        latitude = DEFAULT_LAT
        longitude = DEFAULT_LON
    }
    val mapDelegate = remember {
        object : NSObject(), MKMapViewDelegateProtocol {
            override fun mapView(mapView: MKMapView, regionDidChangeAnimated: Boolean) {
                mapView.centerCoordinate.useContents {
                    onLocationSelected(latitude, longitude)
                }
            }
        }
    }
    val mkMapView = remember {
        MKMapView().apply {
            mapType = MKMapTypeStandard
            showsBuildings = false
            showsUserLocation = false
            setRegion(
                MKCoordinateRegionMakeWithDistance(defaultLocation, DEFAULT_SPAN_METERS, DEFAULT_SPAN_METERS),
                animated = false
            )
            userInteractionEnabled = true
            scrollEnabled = true
            zoomEnabled = true
            delegate = mapDelegate
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        UIKitView(
            factory = { mkMapView },
            modifier = Modifier.fillMaxSize(),
            properties = UIKitInteropProperties(isInteractive = true, isNativeAccessibilityEnabled = true)
        )
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = stringResource(Res.string.core_map_center),
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(AppIconSize.xl).align(Alignment.Center)
        )
    }
}
