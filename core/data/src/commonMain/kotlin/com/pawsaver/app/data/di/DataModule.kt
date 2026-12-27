package com.pawsaver.app.data.di

import com.pawsaver.app.data.session.SessionManager
import com.russhwolf.settings.Settings
import org.koin.dsl.module

val dataModule = module {
    single<Settings> { Settings() }
    single { SessionManager(get()) }
}
