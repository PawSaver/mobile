package com.pawsaver.app.profile.domain.usecases

import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.data.model.UserProfile

internal interface GetProfileUseCase {
    suspend operator fun invoke(): Result<UserProfile>
}

internal interface GetMyAdsUseCase {
    suspend operator fun invoke(): Result<PaginatedResult<AdoptionListing>>
}

internal interface GetBookmarksUseCase {
    suspend operator fun invoke(page: Int = 1): Result<PaginatedResult<AdoptionListing>>
}

internal interface IsSignedInUseCase {
    operator fun invoke(): Boolean
}

internal interface SignOutUseCase {
    operator fun invoke()
}
