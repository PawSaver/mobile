package com.pawsaver.app.lost.data.usecases

import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.data.model.LostListingDetail
import com.pawsaver.app.data.model.NewLostListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.lost.domain.repository.LostRepository
import com.pawsaver.app.lost.domain.usecases.AddLostListingUseCase
import com.pawsaver.app.lost.domain.usecases.GetLostListingDetailUseCase
import com.pawsaver.app.lost.domain.usecases.GetLostListingsUseCase
import com.pawsaver.app.lost.domain.usecases.GetLostSpeciesUseCase
import com.pawsaver.app.lost.domain.usecases.ReverseGeocodeUseCase

internal class GetLostListingsUseCaseImpl(private val repository: LostRepository) : GetLostListingsUseCase {
    override suspend fun invoke(page: Int): Result<PaginatedResult<LostListing>> = repository.getListings(page)
}

internal class GetLostListingDetailUseCaseImpl(private val repository: LostRepository) : GetLostListingDetailUseCase {
    override suspend fun invoke(id: Int): Result<LostListingDetail> = repository.getListingDetail(id)
}

internal class AddLostListingUseCaseImpl(private val repository: LostRepository) : AddLostListingUseCase {
    override suspend fun invoke(listing: NewLostListing): Result<Unit> = repository.addListing(listing)
}

internal class GetLostSpeciesUseCaseImpl(private val repository: LostRepository) : GetLostSpeciesUseCase {
    override suspend fun invoke(type: AnimalType): Result<List<String>> = repository.getSpecies(type)
}

internal class ReverseGeocodeUseCaseImpl(private val repository: LostRepository) : ReverseGeocodeUseCase {
    override suspend fun invoke(latitude: Double, longitude: Double): String =
        repository.reverseGeocode(latitude, longitude)
}
