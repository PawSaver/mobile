package com.pawsaver.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

private val RadiusSmall = 8.dp
private val RadiusMedium = 12.dp
private val RadiusLarge = 16.dp
private val RadiusExtraLarge = 24.dp
private val RadiusPill = 100.dp

val AppShapes = Shapes(
    small = RoundedCornerShape(RadiusSmall),
    medium = RoundedCornerShape(RadiusMedium),
    large = RoundedCornerShape(RadiusLarge),
    extraLarge = RoundedCornerShape(RadiusExtraLarge)
)

val Shapes.button: RoundedCornerShape
    get() = RoundedCornerShape(RadiusMedium)

val Shapes.input: RoundedCornerShape
    get() = RoundedCornerShape(RadiusMedium)

val Shapes.card: RoundedCornerShape
    get() = RoundedCornerShape(RadiusLarge)

val Shapes.media: RoundedCornerShape
    get() = RoundedCornerShape(RadiusMedium)

val Shapes.pill: RoundedCornerShape
    get() = RoundedCornerShape(RadiusPill)
