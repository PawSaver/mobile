package com.pawsaver.app.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object AppSpacing {
    val none: Dp = 0.dp
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

object AppLayout {
    val MaxFormWidth: Dp = 440.dp
    val MaxContentWidth: Dp = 720.dp
    val SidebarWidth: Dp = 360.dp
    val HingeGutter: Dp = 16.dp
    val HingeGutterWide: Dp = 32.dp
    val ButtonHeight: Dp = 50.dp
    val InputHeight: Dp = 56.dp
    val CardImageHeight: Dp = 210.dp
    val LostCardImageHeight: Dp = 188.dp
    val HeroImageHeight: Dp = 300.dp
    val MapPreviewHeight: Dp = 220.dp
    val AvatarSize: Dp = 72.dp
    val HairlineBorder: Dp = 1.dp
    val ProgressStroke: Dp = 2.5.dp
    val FabListBottomPadding: Dp = 96.dp
    const val TWO_PANE_SPLIT_EQUAL: Float = 0.5f
    const val TWO_PANE_SPLIT_PRIMARY: Float = 0.46f
    const val TWO_PANE_SPLIT_DETAIL: Float = 0.48f
    const val GRID_MIN_CELL_DP: Int = 340
}

object AppIconSize {
    val xs: Dp = 14.dp
    val sm: Dp = 16.dp
    val md: Dp = 24.dp
    val lg: Dp = 36.dp
    val xl: Dp = 48.dp
    val emptyEmblem: Dp = 80.dp
    val brandEmblem: Dp = 64.dp
}

object AppMotion {
    const val TAB_FADE_DURATION_MS: Int = 180
    const val SCREEN_TRANSITION_MS: Int = 280
}
