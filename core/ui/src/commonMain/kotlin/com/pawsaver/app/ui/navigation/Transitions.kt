package com.pawsaver.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import com.pawsaver.app.ui.theme.AppMotion

private const val PARALLAX_DIVISOR = 4
private const val PARALLAX_ALPHA = 0.85f

fun appEnterTransition(reducedMotion: Boolean = false): EnterTransition = if (reducedMotion) {
    fadeIn(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS))
} else {
    slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(AppMotion.SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)
    )
}

fun appExitTransition(reducedMotion: Boolean = false): ExitTransition = if (reducedMotion) {
    fadeOut(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS))
} else {
    slideOutHorizontally(
        targetOffsetX = { -it / PARALLAX_DIVISOR },
        animationSpec = tween(AppMotion.SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)
    ) + fadeOut(
        animationSpec = tween(AppMotion.SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
        targetAlpha = PARALLAX_ALPHA
    )
}

fun appPopEnterTransition(reducedMotion: Boolean = false): EnterTransition = if (reducedMotion) {
    fadeIn(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS))
} else {
    slideInHorizontally(
        initialOffsetX = { -it / PARALLAX_DIVISOR },
        animationSpec = tween(AppMotion.SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)
    ) + fadeIn(
        animationSpec = tween(AppMotion.SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing),
        initialAlpha = PARALLAX_ALPHA
    )
}

fun appPopExitTransition(reducedMotion: Boolean = false): ExitTransition = if (reducedMotion) {
    fadeOut(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS))
} else {
    slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(AppMotion.SCREEN_TRANSITION_MS, easing = FastOutSlowInEasing)
    )
}

fun NavController.safeNavigateUp(): Boolean {
    if (currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED) {
        return false
    }
    return navigateUp()
}
