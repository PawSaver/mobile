package com.pawsaver.app.adoption.domain.usecases

import com.pawsaver.app.data.model.AdoptionFilter
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AdoptionListingDetail
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.NewAdoptionListing
import com.pawsaver.app.data.model.PaginatedResult

internal interface GetAdoptionListingsUseCase {
    suspend operator fun invoke(filter: AdoptionFilter): Result<PaginatedResult<AdoptionListing>>
}

internal interface GetAdoptionListingDetailUseCase {
    suspend operator fun invoke(id: Int): Result<AdoptionListingDetail>
}

internal interface AddAdoptionListingUseCase {
    suspend operator fun invoke(listing: NewAdoptionListing): Result<Unit>
}

internal interface ToggleBookmarkUseCase {
    suspend operator fun invoke(id: Int, bookmark: Boolean): Result<Unit>
}

internal interface GetSpeciesUseCase {
    suspend operator fun invoke(type: AnimalType): Result<List<String>>
}

internal interface IsUserAuthenticatedUseCase {
    operator fun invoke(): Boolean
}
