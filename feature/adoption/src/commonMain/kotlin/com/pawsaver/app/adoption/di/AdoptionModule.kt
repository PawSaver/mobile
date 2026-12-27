package com.pawsaver.app.adoption.di

import com.pawsaver.app.adoption.data.repository.AdoptionRepositoryImpl
import com.pawsaver.app.adoption.data.usecases.AddAdoptionListingUseCaseImpl
import com.pawsaver.app.adoption.data.usecases.GetAdoptionListingDetailUseCaseImpl
import com.pawsaver.app.adoption.data.usecases.GetAdoptionListingsUseCaseImpl
import com.pawsaver.app.adoption.data.usecases.GetSpeciesUseCaseImpl
import com.pawsaver.app.adoption.data.usecases.IsUserAuthenticatedUseCaseImpl
import com.pawsaver.app.adoption.data.usecases.ToggleBookmarkUseCaseImpl
import com.pawsaver.app.adoption.domain.repository.AdoptionRepository
import com.pawsaver.app.adoption.domain.usecases.AddAdoptionListingUseCase
import com.pawsaver.app.adoption.domain.usecases.GetAdoptionListingDetailUseCase
import com.pawsaver.app.adoption.domain.usecases.GetAdoptionListingsUseCase
import com.pawsaver.app.adoption.domain.usecases.GetSpeciesUseCase
import com.pawsaver.app.adoption.domain.usecases.IsUserAuthenticatedUseCase
import com.pawsaver.app.adoption.domain.usecases.ToggleBookmarkUseCase
import com.pawsaver.app.adoption.ui.screens.add.AddAdoptionListingViewModel
import com.pawsaver.app.adoption.ui.screens.details.AdoptionDetailsViewModel
import com.pawsaver.app.adoption.ui.screens.feed.AdoptionFeedViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val adoptionModule = module {
    single<AdoptionRepository> { AdoptionRepositoryImpl(get(), get()) }

    factory<GetAdoptionListingsUseCase> { GetAdoptionListingsUseCaseImpl(get()) }
    factory<GetAdoptionListingDetailUseCase> { GetAdoptionListingDetailUseCaseImpl(get()) }
    factory<AddAdoptionListingUseCase> { AddAdoptionListingUseCaseImpl(get()) }
    factory<ToggleBookmarkUseCase> { ToggleBookmarkUseCaseImpl(get()) }
    factory<GetSpeciesUseCase> { GetSpeciesUseCaseImpl(get()) }
    factory<IsUserAuthenticatedUseCase> { IsUserAuthenticatedUseCaseImpl(get()) }

    viewModelOf(::AdoptionFeedViewModel)
    viewModelOf(::AdoptionDetailsViewModel)
    viewModelOf(::AddAdoptionListingViewModel)
}
