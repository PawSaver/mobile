package com.pawsaver.app.network.di

import com.pawsaver.app.network.PawsaverApi
import com.pawsaver.app.network.PawsaverAuthApi
import com.pawsaver.app.network.PawsaverHttpClient
import org.koin.dsl.module

val networkModule = module {
    single { PawsaverHttpClient(get()) }
    single { PawsaverAuthApi(get()) }
    single { PawsaverApi(get()) }
}
