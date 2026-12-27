package com.pawsaver.app.network

import com.pawsaver.app.data.model.AdoptionFilter
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AdoptionListingDetail
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.data.model.LostListingDetail
import com.pawsaver.app.data.model.NewAdoptionListing
import com.pawsaver.app.data.model.NewLostListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.data.model.UserProfile
import com.pawsaver.app.network.dto.AdoptionListingDetailDto
import com.pawsaver.app.network.dto.AdoptionListingsPageDto
import com.pawsaver.app.network.dto.BookmarkRequestDto
import com.pawsaver.app.network.dto.LostListingDetailDto
import com.pawsaver.app.network.dto.LostListingsPageDto
import com.pawsaver.app.network.dto.ProfileDto
import com.pawsaver.app.network.dto.toDomain
import io.ktor.client.request.forms.FormBuilder
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders

class PawsaverApi(private val client: PawsaverHttpClient) {
    private fun FormBuilder.appendPhoto(photoBytes: ByteArray, photoName: String) {
        append(
            "photo",
            photoBytes,
            Headers.build {
                append(HttpHeaders.ContentType, "image/*")
                append(HttpHeaders.ContentDisposition, "filename=\"$photoName\"")
            }
        )
    }

    suspend fun getAdoptionListings(filter: AdoptionFilter): Result<PaginatedResult<AdoptionListing>> =
        client.safeRequest<AdoptionListingsPageDto> {
            client.httpClient.get(ADOPTION_LISTINGS_ENDPOINT) {
                with(client) { addAuthToken() }
                parameter("page", filter.page)
                filter.type?.let { parameter("type", it.serialName) }
                filter.breed?.let { parameter("breed", it) }
                filter.gender?.let { parameter("gender", it.serialName) }
                filter.minAge?.let { parameter("min_age", it) }
                filter.maxAge?.let { parameter("max_age", it) }
                filter.minWeight?.let { parameter("min_weight", it) }
                filter.maxWeight?.let { parameter("max_weight", it) }
                filter.search?.let { parameter("search", it) }
                filter.isVaccinated?.let { parameter("is_vaccinated", it) }
            }
        }.map { it.toDomain() }

    suspend fun getAdoptionListing(id: Int): Result<AdoptionListingDetail> =
        client.safeRequest<AdoptionListingDetailDto> {
            client.httpClient.get("$ADOPTION_LISTINGS_ENDPOINT/$id") { with(client) { addAuthToken() } }
        }.map { it.toDomain() }

    suspend fun addAdoptionListing(listing: NewAdoptionListing): Result<Unit> = client.safeRequest<Unit> {
        client.httpClient.post(ADD_ADOPTION_LISTING_ENDPOINT) {
            with(client) { addAuthToken() }
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append("name", listing.name)
                        append("type", listing.type.serialName)
                        append("breed", listing.breed)
                        append("birth_date", listing.birthDate)
                        append("weight", listing.weight)
                        append("gender", listing.gender.serialName)
                        appendPhoto(listing.photoBytes, listing.photoName)
                        append("description", listing.description)
                        append("is_vaccinated", listing.isVaccinated)
                    }
                )
            )
        }
    }

    suspend fun bookmark(id: Int): Result<Unit> = client.safeRequest<Unit> {
        client.httpClient.post(BOOKMARK_ENDPOINT) {
            with(client) { addAuthToken() }
            setBody(BookmarkRequestDto(id))
        }
    }

    suspend fun unmark(id: Int): Result<Unit> = client.safeRequest<Unit> {
        client.httpClient.post(UNMARK_ENDPOINT) {
            with(client) { addAuthToken() }
            setBody(BookmarkRequestDto(id))
        }
    }

    suspend fun getBookmarks(page: Int = 1): Result<PaginatedResult<AdoptionListing>> =
        client.safeRequest<AdoptionListingsPageDto> {
            client.httpClient.get(BOOKMARKS_ENDPOINT) {
                with(client) { addAuthToken() }
                parameter("page", page)
            }
        }.map { it.toDomain() }

    suspend fun getLostListings(
        page: Int = 1,
        latitude: Float? = null,
        longitude: Float? = null
    ): Result<PaginatedResult<LostListing>> = client.safeRequest<LostListingsPageDto> {
        client.httpClient.get(LOST_LISTINGS_ENDPOINT) {
            with(client) { addAuthToken() }
            parameter("page", page)
            if (latitude != null && longitude != null) {
                parameter("user_latitude", latitude)
                parameter("user_longitude", longitude)
            }
        }
    }.map { it.toDomain() }

    suspend fun getLostListing(id: Int): Result<LostListingDetail> = client.safeRequest<LostListingDetailDto> {
        client.httpClient.get("$LOST_LISTINGS_ENDPOINT/$id") { with(client) { addAuthToken() } }
    }.map { it.toDomain() }

    suspend fun addLostListing(listing: NewLostListing): Result<Unit> = client.safeRequest<Unit> {
        client.httpClient.post(ADD_LOST_LISTING_ENDPOINT) {
            with(client) { addAuthToken() }
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append("name", listing.name)
                        append("type", listing.type.serialName)
                        append("breed", listing.breed)
                        append("birth_date", listing.birthDate)
                        append("weight", listing.weight)
                        append("gender", listing.gender.serialName)
                        appendPhoto(listing.photoBytes, listing.photoName)
                        append("description", listing.description)
                        append("is_vaccinated", listing.isVaccinated)
                        append("last_seen_location_longitude", listing.longitude.toString())
                        append("last_seen_location_latitude", listing.latitude.toString())
                        append("last_seen_date", listing.lastSeenDate)
                    }
                )
            )
        }
    }

    suspend fun getProfile(): Result<UserProfile> = client.safeRequest<ProfileDto> {
        client.httpClient.get(PROFILE_ENDPOINT) { with(client) { addAuthToken() } }
    }.map { it.toDomain() }

    suspend fun getSpecies(typeSerialName: String): Result<List<String>> = client.safeRequest<List<String>> {
        client.httpClient.get(SPECIES_ENDPOINT) {
            with(client) { addAuthToken() }
            parameter("type", typeSerialName)
        }
    }

    suspend fun getMyAds(): Result<PaginatedResult<AdoptionListing>> = client.safeRequest<AdoptionListingsPageDto> {
        client.httpClient.get(MY_ADS_ENDPOINT) { with(client) { addAuthToken() } }
    }.map { it.toDomain() }

    companion object {
        private val BASE_URL = BuildKonfig.API_URL
        val ADOPTION_LISTINGS_ENDPOINT = "$BASE_URL/user/listings/adoptions"
        val ADD_ADOPTION_LISTING_ENDPOINT = "$BASE_URL/user/listings/adoptions/add"
        val BOOKMARK_ENDPOINT = "$BASE_URL/user/listings/bookmark"
        val UNMARK_ENDPOINT = "$BASE_URL/user/listings/unmark"
        val BOOKMARKS_ENDPOINT = "$BASE_URL/user/listings/get-bookmarks"
        val LOST_LISTINGS_ENDPOINT = "$BASE_URL/user/listings/lost"
        val ADD_LOST_LISTING_ENDPOINT = "$BASE_URL/user/listings/lost/add"
        val PROFILE_ENDPOINT = "$BASE_URL/user/me"
        val MY_ADS_ENDPOINT = "$BASE_URL/user/listings/adoptions/my"
        val SPECIES_ENDPOINT = "$BASE_URL/species"
    }
}
