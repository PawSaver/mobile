package com.pawsaver.app.data.model

data class GpsPosition(val latitude: Double, val longitude: Double)

data class ContactInfo(
    val fullName: String,
    val email: String,
    val phone: String,
    val isShelter: Boolean,
    val address: String?,
    val website: String?
)

data class PaginatedResult<T>(val count: Int, val next: String?, val previous: String?, val results: List<T>)

data class AdoptionListing(
    val id: Int,
    val name: String,
    val age: Int,
    val type: AnimalType,
    val breed: String,
    val description: String,
    val photoUrl: String?
)

data class AdoptionListingDetail(
    val id: Int,
    val name: String,
    val age: String,
    val type: AnimalType,
    val breed: String,
    val description: String,
    val photoUrl: String?,
    val isVaccinated: Boolean,
    val gender: Gender,
    val weight: Double,
    val listingDate: String,
    val contactInfo: ContactInfo,
    val isBookmarked: Boolean
)

data class LostListing(
    val id: Int,
    val name: String,
    val age: Int,
    val type: AnimalType,
    val breed: String,
    val description: String,
    val distanceKm: Double?,
    val photoUrl: String?,
    val lastSeenDate: String?
)

data class LostListingDetail(
    val id: Int,
    val name: String,
    val age: String,
    val type: AnimalType,
    val breed: String,
    val description: String,
    val distanceKm: Double?,
    val isVaccinated: Boolean,
    val photoUrl: String?,
    val lastSeenDate: String?,
    val gender: Gender,
    val weight: Double,
    val latitude: Double?,
    val longitude: Double?,
    val listingDate: String,
    val contactInfo: ContactInfo
)

data class UserProfile(
    val id: Int,
    val email: String,
    val fullName: String,
    val dateJoined: String,
    val phone: String,
    val userType: String
)

data class AuthTokens(val access: String, val refresh: String)

data class PasswordResetResult(val encodedPk: String, val resetToken: String? = null)

data class AdoptionFilter(
    val page: Int = 1,
    val type: AnimalType? = null,
    val breed: String? = null,
    val gender: Gender? = null,
    val minAge: Int? = null,
    val maxAge: Int? = null,
    val minWeight: Float? = null,
    val maxWeight: Float? = null,
    val search: String? = null,
    val isVaccinated: Boolean? = null
)

data class NewAdoptionListing(
    val name: String,
    val type: AnimalType,
    val breed: String,
    val birthDate: String,
    val weight: Double,
    val gender: Gender,
    val photoBytes: ByteArray,
    val photoName: String,
    val description: String,
    val isVaccinated: Boolean
)

data class NewLostListing(
    val name: String,
    val type: AnimalType,
    val breed: String,
    val birthDate: String,
    val weight: Double,
    val gender: Gender,
    val photoBytes: ByteArray,
    val photoName: String,
    val description: String,
    val isVaccinated: Boolean,
    val latitude: Double,
    val longitude: Double,
    val lastSeenDate: String
)
