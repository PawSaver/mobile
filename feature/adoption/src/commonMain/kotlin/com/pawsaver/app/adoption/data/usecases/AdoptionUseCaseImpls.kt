package com.pawsaver.app.adoption.data.usecases

import com.pawsaver.app.adoption.domain.repository.AdoptionRepository
import com.pawsaver.app.adoption.domain.usecases.AddAdoptionListingUseCase
import com.pawsaver.app.adoption.domain.usecases.GetAdoptionListingDetailUseCase
import com.pawsaver.app.adoption.domain.usecases.GetAdoptionListingsUseCase
import com.pawsaver.app.adoption.domain.usecases.GetSpeciesUseCase
import com.pawsaver.app.adoption.domain.usecases.IsUserAuthenticatedUseCase
import com.pawsaver.app.adoption.domain.usecases.ToggleBookmarkUseCase
import com.pawsaver.app.data.model.AdoptionFilter
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AdoptionListingDetail
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.NewAdoptionListing
import com.pawsaver.app.data.model.PaginatedResult

internal class GetAdoptionListingsUseCaseImpl(private val repository: AdoptionRepository) : GetAdoptionListingsUseCase {
    override suspend fun invoke(filter: AdoptionFilter): Result<PaginatedResult<AdoptionListing>> =
        repository.getListings(filter)
}

internal class GetAdoptionListingDetailUseCaseImpl(private val repository: AdoptionRepository) :
    GetAdoptionListingDetailUseCase {
    override suspend fun invoke(id: Int): Result<AdoptionListingDetail> = repository.getListingDetail(id)
}

internal class AddAdoptionListingUseCaseImpl(private val repository: AdoptionRepository) : AddAdoptionListingUseCase {
    override suspend fun invoke(listing: NewAdoptionListing): Result<Unit> = repository.addListing(listing)
}

internal class ToggleBookmarkUseCaseImpl(private val repository: AdoptionRepository) : ToggleBookmarkUseCase {
    override suspend fun invoke(id: Int, bookmark: Boolean): Result<Unit> = repository.setBookmarked(id, bookmark)
}

internal class GetSpeciesUseCaseImpl(private val repository: AdoptionRepository) : GetSpeciesUseCase {
    override suspend fun invoke(type: AnimalType): Result<List<String>> = repository.getSpecies(type)
}

internal class IsUserAuthenticatedUseCaseImpl(private val repository: AdoptionRepository) : IsUserAuthenticatedUseCase {
    override fun invoke(): Boolean = repository.isAuthenticated()
}
