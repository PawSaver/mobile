package com.pawsaver.app.lost.domain.repository

import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.data.model.LostListingDetail
import com.pawsaver.app.data.model.NewLostListing
import com.pawsaver.app.data.model.PaginatedResult

internal interface LostRepository {
    suspend fun getListings(page: Int = 1): Result<PaginatedResult<LostListing>>
    suspend fun getListingDetail(id: Int): Result<LostListingDetail>
    suspend fun addListing(listing: NewLostListing): Result<Unit>
    suspend fun getSpecies(type: AnimalType): Result<List<String>>
    suspend fun reverseGeocode(latitude: Double, longitude: Double): String
}
