package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LostListingsResponse(
    val count: Int,
    val next: String? = null,
    val previous: String? = null,
    val results: List<Listing>,
) {
    @Serializable
    data class Listing(
        val id: Int,
        val name: String,
        val age: Int,
        val type: AnimalType,
        val breed: String,
        val description: String,
        @SerialName("distance_in_km")
        val distance: String?,
        @SerialName("main_photo_url")
        val photoUrl: String,
        @SerialName("last_seen_date")
        val lastSeenDate: String?,
    )
}