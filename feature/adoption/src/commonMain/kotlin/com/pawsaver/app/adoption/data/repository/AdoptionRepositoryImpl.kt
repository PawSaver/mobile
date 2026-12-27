package com.pawsaver.app.adoption.data.repository

import com.pawsaver.app.adoption.domain.repository.AdoptionRepository
import com.pawsaver.app.data.model.AdoptionFilter
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AdoptionListingDetail
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.NewAdoptionListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.data.session.SessionManager
import com.pawsaver.app.network.PawsaverApi

internal class AdoptionRepositoryImpl(private val api: PawsaverApi, private val sessionManager: SessionManager) :
    AdoptionRepository {
    override suspend fun getListings(filter: AdoptionFilter): Result<PaginatedResult<AdoptionListing>> =
        api.getAdoptionListings(filter)

    override suspend fun getListingDetail(id: Int): Result<AdoptionListingDetail> = api.getAdoptionListing(id)

    override suspend fun addListing(listing: NewAdoptionListing): Result<Unit> = api.addAdoptionListing(listing)

    override suspend fun setBookmarked(id: Int, bookmarked: Boolean): Result<Unit> =
        if (bookmarked) api.bookmark(id) else api.unmark(id)

    override suspend fun getSpecies(type: AnimalType): Result<List<String>> = api.getSpecies(type.serialName)

    override fun isAuthenticated(): Boolean = sessionManager.isAuthenticated
}
