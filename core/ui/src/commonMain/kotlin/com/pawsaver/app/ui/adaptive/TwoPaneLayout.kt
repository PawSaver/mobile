package com.pawsaver.app.ui.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing

@Composable
fun TwoPaneLayout(
    primaryPane: @Composable () -> Unit,
    secondaryPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    primaryPaneRatio: Float = AppLayout.TWO_PANE_SPLIT_EQUAL,
    primaryPaneWidth: Dp? = null,
    hingeGutter: Dp = AppLayout.HingeGutter,
    compactStacked: Boolean = true,
    isExpanded: Boolean = true
) {
    if (isExpanded) {
        Row(
            modifier = modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = if (primaryPaneWidth != null) {
                    Modifier.width(primaryPaneWidth).fillMaxHeight()
                } else {
                    Modifier.weight(primaryPaneRatio).fillMaxHeight()
                }
            ) {
                primaryPane()
            }
            Spacer(modifier = Modifier.width(hingeGutter))
            Box(
                modifier = if (primaryPaneWidth != null) {
                    Modifier.weight(1f).fillMaxHeight()
                } else {
                    Modifier.weight(1f - primaryPaneRatio).fillMaxHeight()
                }
            ) {
                secondaryPane()
            }
        }
    } else if (compactStacked) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)
        ) {
            primaryPane()
            secondaryPane()
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            primaryPane()
        }
    }
}
