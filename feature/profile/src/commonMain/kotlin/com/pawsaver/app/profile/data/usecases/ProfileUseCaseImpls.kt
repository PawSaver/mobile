package com.pawsaver.app.profile.data.usecases

import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.data.model.UserProfile
import com.pawsaver.app.profile.domain.repository.ProfileRepository
import com.pawsaver.app.profile.domain.usecases.GetBookmarksUseCase
import com.pawsaver.app.profile.domain.usecases.GetMyAdsUseCase
import com.pawsaver.app.profile.domain.usecases.GetProfileUseCase
import com.pawsaver.app.profile.domain.usecases.IsSignedInUseCase
import com.pawsaver.app.profile.domain.usecases.SignOutUseCase

internal class GetProfileUseCaseImpl(private val repository: ProfileRepository) : GetProfileUseCase {
    override suspend fun invoke(): Result<UserProfile> = repository.getProfile()
}

internal class GetMyAdsUseCaseImpl(private val repository: ProfileRepository) : GetMyAdsUseCase {
    override suspend fun invoke(): Result<PaginatedResult<AdoptionListing>> = repository.getMyAds()
}

internal class GetBookmarksUseCaseImpl(private val repository: ProfileRepository) : GetBookmarksUseCase {
    override suspend fun invoke(page: Int): Result<PaginatedResult<AdoptionListing>> = repository.getBookmarks(page)
}

internal class IsSignedInUseCaseImpl(private val repository: ProfileRepository) : IsSignedInUseCase {
    override fun invoke(): Boolean = repository.isAuthenticated()
}

internal class SignOutUseCaseImpl(private val repository: ProfileRepository) : SignOutUseCase {
    override fun invoke() = repository.signOut()
}
