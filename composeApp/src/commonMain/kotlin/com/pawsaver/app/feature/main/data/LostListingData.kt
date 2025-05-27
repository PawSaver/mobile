package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LostListingResponse(
    val id: Int,
    val name: String,
    val age: String,
    val type: AnimalType,
    val breed: String,
    val description: String,
    @SerialName("distance_in_km")
    val distanceInKm: String?,
    @SerialName("is_vaccinated")
    val isVaccinated: Boolean,
    @SerialName("main_photo_url")
    val photoUrl: String?,
    @SerialName("last_seen_date")
    val lastSeenDate: String?,
    val gender: Gender,
    val weight: Double,
    @SerialName("last_seen_location_latitude")
    val latitude: String?,
    @SerialName("last_seen_location_longitude")
    val longitude: String?,
    @SerialName("listing_date")
    val listingDate: String,
    @SerialName("contact_info")
    val contactInfo: ContactInfo,
)