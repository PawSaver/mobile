package com.pawsaver.app.adoption.domain.repository

import com.pawsaver.app.data.model.AdoptionFilter
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AdoptionListingDetail
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.NewAdoptionListing
import com.pawsaver.app.data.model.PaginatedResult

internal interface AdoptionRepository {
    suspend fun getListings(filter: AdoptionFilter): Result<PaginatedResult<AdoptionListing>>
    suspend fun getListingDetail(id: Int): Result<AdoptionListingDetail>
    suspend fun addListing(listing: NewAdoptionListing): Result<Unit>
    suspend fun setBookmarked(id: Int, bookmarked: Boolean): Result<Unit>
    suspend fun getSpecies(type: AnimalType): Result<List<String>>
    fun isAuthenticated(): Boolean
}
