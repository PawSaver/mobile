package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdoptionListingResponse(
    val id: Int,
    val name: String,
    val age: String,
    val type: AnimalType,
    val breed: String,
    val description: String,
    @SerialName("main_photo_url")
    val photoUrl: String?,
    @SerialName("is_vaccinated")
    val isVaccinated: Boolean,
    val gender: Gender,
    val weight: Double,
    @SerialName("listing_date")
    val listingDate: String,
    @SerialName("contact_info")
    val contactInfo: ContactInfo,
    @SerialName("is_bookmarked")
    val isBookmarked: Boolean,
)