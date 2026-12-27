package com.pawsaver.app.lost.data.repository

import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.data.model.LostListingDetail
import com.pawsaver.app.data.model.NewLostListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.lost.domain.repository.LostRepository
import com.pawsaver.app.network.PawsaverApi
import dev.jordond.compass.Place
import dev.jordond.compass.Priority
import dev.jordond.compass.geocoder.Geocoder
import dev.jordond.compass.geocoder.mobile
import dev.jordond.compass.geocoder.placeOrNull
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.mobile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

internal class LostRepositoryImpl(private val api: PawsaverApi) : LostRepository {
    private val geolocator: Geolocator = Geolocator.mobile()
    private val geocoder: Geocoder = Geocoder.mobile()

    override suspend fun getListings(page: Int): Result<PaginatedResult<LostListing>> {
        val coordinates = withContext(Dispatchers.IO) {
            geolocator.current(Priority.HighAccuracy).getOrNull()?.coordinates
        }
        return api.getLostListings(
            page = page,
            latitude = coordinates?.latitude?.toFloat(),
            longitude = coordinates?.longitude?.toFloat()
        )
    }

    override suspend fun getListingDetail(id: Int): Result<LostListingDetail> = api.getLostListing(id)

    override suspend fun addListing(listing: NewLostListing): Result<Unit> = api.addLostListing(listing)

    override suspend fun getSpecies(type: AnimalType): Result<List<String>> = api.getSpecies(type.serialName)

    override suspend fun reverseGeocode(latitude: Double, longitude: Double): String = withContext(Dispatchers.IO) {
        geocoder.placeOrNull(latitude, longitude).formattedAddress()
    }
}

private fun Place?.formattedAddress(): String {
    if (this == null) return ""
    return listOfNotNull(
        subThoroughfare,
        thoroughfare,
        subLocality,
        locality,
        subAdministrativeArea,
        administrativeArea,
        postalCode,
        country
    ).joinToString(", ")
}
