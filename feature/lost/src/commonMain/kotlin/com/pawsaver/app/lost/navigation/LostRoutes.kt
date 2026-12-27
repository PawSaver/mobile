package com.pawsaver.app.lost.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LostFeedRoute

@Serializable
data class LostDetailsScreenRoute(val id: Int)

@Serializable
data object AddLostListingScreenRoute

@Serializable
data object LocationPickerScreenRoute
