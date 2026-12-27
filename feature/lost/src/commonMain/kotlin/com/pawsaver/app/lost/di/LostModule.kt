package com.pawsaver.app.lost.di

import com.pawsaver.app.lost.data.repository.LostRepositoryImpl
import com.pawsaver.app.lost.data.usecases.AddLostListingUseCaseImpl
import com.pawsaver.app.lost.data.usecases.GetLostListingDetailUseCaseImpl
import com.pawsaver.app.lost.data.usecases.GetLostListingsUseCaseImpl
import com.pawsaver.app.lost.data.usecases.GetLostSpeciesUseCaseImpl
import com.pawsaver.app.lost.data.usecases.ReverseGeocodeUseCaseImpl
import com.pawsaver.app.lost.domain.repository.LostRepository
import com.pawsaver.app.lost.domain.usecases.AddLostListingUseCase
import com.pawsaver.app.lost.domain.usecases.GetLostListingDetailUseCase
import com.pawsaver.app.lost.domain.usecases.GetLostListingsUseCase
import com.pawsaver.app.lost.domain.usecases.GetLostSpeciesUseCase
import com.pawsaver.app.lost.domain.usecases.ReverseGeocodeUseCase
import com.pawsaver.app.lost.ui.screens.add.AddLostListingViewModel
import com.pawsaver.app.lost.ui.screens.details.LostDetailsViewModel
import com.pawsaver.app.lost.ui.screens.feed.LostFeedViewModel
import com.pawsaver.app.lost.ui.screens.locationpicker.LocationPickerViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val lostModule = module {
    single<LostRepository> { LostRepositoryImpl(get()) }

    factory<GetLostListingsUseCase> { GetLostListingsUseCaseImpl(get()) }
    factory<GetLostListingDetailUseCase> { GetLostListingDetailUseCaseImpl(get()) }
    factory<AddLostListingUseCase> { AddLostListingUseCaseImpl(get()) }
    factory<GetLostSpeciesUseCase> { GetLostSpeciesUseCaseImpl(get()) }
    factory<ReverseGeocodeUseCase> { ReverseGeocodeUseCaseImpl(get()) }

    viewModelOf(::LostFeedViewModel)
    viewModelOf(::LostDetailsViewModel)
    viewModelOf(::AddLostListingViewModel)
    viewModelOf(::LocationPickerViewModel)
}
