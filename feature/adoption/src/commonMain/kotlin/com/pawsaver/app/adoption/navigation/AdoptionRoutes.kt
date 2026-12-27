package com.pawsaver.app.adoption.navigation

import kotlinx.serialization.Serializable

@Serializable
data object AdoptionFeedRoute

@Serializable
data class AdoptionDetailsScreenRoute(val id: Int)

@Serializable
data object AddAdoptionListingScreenRoute
