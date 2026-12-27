package com.pawsaver.app.network.dto

import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AdoptionListingDetail
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.ApiError
import com.pawsaver.app.data.model.ContactInfo
import com.pawsaver.app.data.model.FieldError
import com.pawsaver.app.data.model.Gender
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.data.model.LostListingDetail
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.data.model.UserProfile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactInfoDto(
    @SerialName("full_name")
    val fullName: String = "",
    val email: String = "",
    val phone: String? = null,
    @SerialName("is_shelter")
    val isShelter: Boolean = false,
    val address: String? = null,
    val website: String? = null
)

@Serializable
data class AdoptionListingItemDto(
    val id: Int,
    val name: String = "",
    val age: Int? = null,
    val type: String = "other",
    val breed: String = "",
    val description: String = "",
    @SerialName("main_photo_url")
    val photoUrl: String? = null
)

@Serializable
data class AdoptionListingsPageDto(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<AdoptionListingItemDto> = emptyList()
)

@Serializable
data class AdoptionListingDetailDto(
    val id: Int,
    val name: String = "",
    val age: Int? = null,
    val type: String = "other",
    val breed: String = "",
    val description: String = "",
    @SerialName("main_photo_url")
    val photoUrl: String? = null,
    @SerialName("is_vaccinated")
    val isVaccinated: Boolean = false,
    val gender: String = "male",
    val weight: Double = 0.0,
    @SerialName("listing_date")
    val listingDate: String = "",
    @SerialName("contact_info")
    val contactInfo: ContactInfoDto = ContactInfoDto(),
    @SerialName("is_bookmarked")
    val isBookmarked: Boolean = false
)

@Serializable
data class LostListingItemDto(
    val id: Int,
    val name: String = "",
    val age: Int? = null,
    val type: String = "other",
    val breed: String = "",
    val description: String = "",
    @SerialName("distance_in_km")
    val distanceInKm: Double? = null,
    @SerialName("main_photo_url")
    val photoUrl: String? = null,
    @SerialName("last_seen_date")
    val lastSeenDate: String? = null
)

@Serializable
data class LostListingsPageDto(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<LostListingItemDto> = emptyList()
)

@Serializable
data class LostListingDetailDto(
    val id: Int,
    val name: String = "",
    val age: Int? = null,
    val type: String = "other",
    val breed: String = "",
    val description: String = "",
    @SerialName("distance_in_km")
    val distanceInKm: Double? = null,
    @SerialName("is_vaccinated")
    val isVaccinated: Boolean = false,
    @SerialName("main_photo_url")
    val photoUrl: String? = null,
    @SerialName("last_seen_date")
    val lastSeenDate: String? = null,
    val gender: String = "male",
    val weight: Double = 0.0,
    @SerialName("last_seen_location_latitude")
    val latitude: String? = null,
    @SerialName("last_seen_location_longitude")
    val longitude: String? = null,
    @SerialName("listing_date")
    val listingDate: String = "",
    @SerialName("contact_info")
    val contactInfo: ContactInfoDto = ContactInfoDto()
)

@Serializable
data class ProfileDto(
    val id: Int,
    val email: String = "",
    @SerialName("full_name")
    val fullName: String = "",
    @SerialName("date_joined")
    val dateJoined: String = "",
    val phone: String? = null,
    @SerialName("user_type")
    val userType: String = "individual"
)

fun ApiErrorDto.toDomain(): ApiError {
    val mapped = errors?.map { FieldError(identifier = it.identifier, message = it.message) }
    return if (mapped.isNullOrEmpty()) ApiError() else ApiError(mapped)
}

fun ContactInfoDto.toDomain(): ContactInfo = ContactInfo(
    fullName = fullName,
    email = email,
    phone = phone.orEmpty(),
    isShelter = isShelter,
    address = address,
    website = website
)

fun AdoptionListingItemDto.toDomain(): AdoptionListing = AdoptionListing(
    id = id,
    name = name,
    age = age ?: 0,
    type = AnimalType.fromSerialName(type),
    breed = breed,
    description = description,
    photoUrl = photoUrl
)

fun AdoptionListingsPageDto.toDomain(): PaginatedResult<AdoptionListing> = PaginatedResult(
    count = count,
    next = next,
    previous = previous,
    results = results.map { it.toDomain() }
)

fun AdoptionListingDetailDto.toDomain(): AdoptionListingDetail = AdoptionListingDetail(
    id = id,
    name = name,
    age = (age ?: 0).toString(),
    type = AnimalType.fromSerialName(type),
    breed = breed,
    description = description,
    photoUrl = photoUrl,
    isVaccinated = isVaccinated,
    gender = Gender.fromSerialName(gender),
    weight = weight,
    listingDate = listingDate,
    contactInfo = contactInfo.toDomain(),
    isBookmarked = isBookmarked
)

fun LostListingItemDto.toDomain(): LostListing = LostListing(
    id = id,
    name = name,
    age = age ?: 0,
    type = AnimalType.fromSerialName(type),
    breed = breed,
    description = description,
    distanceKm = distanceInKm,
    photoUrl = photoUrl,
    lastSeenDate = lastSeenDate
)

fun LostListingsPageDto.toDomain(): PaginatedResult<LostListing> = PaginatedResult(
    count = count,
    next = next,
    previous = previous,
    results = results.map { it.toDomain() }
)

fun LostListingDetailDto.toDomain(): LostListingDetail = LostListingDetail(
    id = id,
    name = name,
    age = (age ?: 0).toString(),
    type = AnimalType.fromSerialName(type),
    breed = breed,
    description = description,
    distanceKm = distanceInKm,
    isVaccinated = isVaccinated,
    photoUrl = photoUrl,
    lastSeenDate = lastSeenDate,
    gender = Gender.fromSerialName(gender),
    weight = weight,
    latitude = latitude?.toDoubleOrNull(),
    longitude = longitude?.toDoubleOrNull(),
    listingDate = listingDate,
    contactInfo = contactInfo.toDomain()
)

fun ProfileDto.toDomain(): UserProfile = UserProfile(
    id = id,
    email = email,
    fullName = fullName,
    dateJoined = dateJoined,
    phone = phone.orEmpty(),
    userType = userType
)
