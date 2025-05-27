package com.pawsaver.app.feature.main.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.pawsaver.app.core.data.GpsPosition
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import kotlinx.cinterop.cValue
import platform.CoreLocation.CLLocationCoordinate2D
import platform.Foundation.NSSelectorFromString
import platform.MapKit.MKCoordinateRegionMakeWithDistance
import platform.MapKit.MKMapView
import platform.MapKit.MKPointAnnotation
import platform.UIKit.UIGestureRecognizerDelegateProtocol
import platform.UIKit.UITapGestureRecognizer
import platform.UIKit.UIApplication
import platform.darwin.NSObject
import platform.Foundation.NSURL

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun LocationVisualizer(
    modifier: Modifier,
    gps: GpsPosition,
    title: String,
) {
    val location = cValue<CLLocationCoordinate2D> {
        latitude = gps.latitude
        longitude = gps.longitude
    }

    // Create annotation for the marker
    val annotation = remember {
        MKPointAnnotation().apply {
            setCoordinate(location)
            setTitle(title)
        }
    }

    // Create a target object for the tap gesture
    val tapGestureTarget = remember {
        object : NSObject() {
            @ObjCAction
            fun onTap() {
                val mapsUrl = "maps://?q=${title}&ll=${gps.latitude},${gps.longitude}&z=15"
                val url = NSURL(string = mapsUrl)
                if (UIApplication.sharedApplication.canOpenURL(url)) {
                    UIApplication.sharedApplication.openURL(url, mapOf<Any?, Any?>(), null)
                }
            }
        }
    }

    // Gesture recognizer delegate
    val tapGestureDelegate = remember {
        object : NSObject(), UIGestureRecognizerDelegateProtocol {
            override fun gestureRecognizerShouldBegin(gestureRecognizer: platform.UIKit.UIGestureRecognizer): Boolean {
                return true
            }
        }
    }

    val mkMapView = remember {
        MKMapView().apply {
            addAnnotation(annotation)
            // Disable all user interactions except taps
            userInteractionEnabled = true // Needed for tap gesture to work
            scrollEnabled = false
            zoomEnabled = false
            rotateEnabled = false
            pitchEnabled = false

            // Add tap gesture recognizer to open Apple Maps
            val tapGesture = UITapGestureRecognizer(
                target = tapGestureTarget,
                action = NSSelectorFromString("onTap")
            ).apply {
                delegate = tapGestureDelegate
            }
            addGestureRecognizer(tapGesture)
        }
    }

    UIKitView(
        factory = { mkMapView },
        modifier = modifier,
        update = {
            mkMapView.setRegion(
                MKCoordinateRegionMakeWithDistance(
                    centerCoordinate = location,
                    latitudinalMeters = 500.0,
                    longitudinalMeters = 500.0
                ),
                animated = false
            )
        },
        properties = UIKitInteropProperties(
            isInteractive = true, // Required for tap gesture to work
            isNativeAccessibilityEnabled = true
        )
    )
}