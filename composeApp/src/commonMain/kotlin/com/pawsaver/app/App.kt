package com.pawsaver.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import com.pawsaver.app.core.di.appModule
import com.pawsaver.app.core.ui.AppTheme
import com.pawsaver.app.feature.login.ui.LoginRouting
import com.pawsaver.app.feature.login.ui.loginRouting
import com.pawsaver.app.feature.main.ui.mainRouting
import io.github.vinceglb.filekit.coil.addPlatformFileSupport
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication

@Composable
@Preview
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                addPlatformFileSupport()
            }
            .build()
    }

    AppTheme {
        KoinApplication(application = {
            modules(appModule)
        }) {
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = LoginRouting.SignIn
            ) {
                loginRouting(navController)
                mainRouting(navController)
            }
        }
    }
}