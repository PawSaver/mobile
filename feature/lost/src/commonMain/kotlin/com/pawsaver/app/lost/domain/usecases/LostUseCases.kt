package com.pawsaver.app.lost.domain.usecases

import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.data.model.LostListingDetail
import com.pawsaver.app.data.model.NewLostListing
import com.pawsaver.app.data.model.PaginatedResult

internal interface GetLostListingsUseCase {
    suspend operator fun invoke(page: Int = 1): Result<PaginatedResult<LostListing>>
}

internal interface GetLostListingDetailUseCase {
    suspend operator fun invoke(id: Int): Result<LostListingDetail>
}

internal interface AddLostListingUseCase {
    suspend operator fun invoke(listing: NewLostListing): Result<Unit>
}

internal interface GetLostSpeciesUseCase {
    suspend operator fun invoke(type: AnimalType): Result<List<String>>
}

internal interface ReverseGeocodeUseCase {
    suspend operator fun invoke(latitude: Double, longitude: Double): String
}
