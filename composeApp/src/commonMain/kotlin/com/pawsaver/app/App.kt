package com.pawsaver.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.pawsaver.app.adoption.di.adoptionModule
import com.pawsaver.app.adoption.navigation.AdoptionDetailsScreenRoute
import com.pawsaver.app.adoption.navigation.adoptionGlobalGraph
import com.pawsaver.app.auth.di.authModule
import com.pawsaver.app.auth.navigation.SignInScreenRoute
import com.pawsaver.app.auth.navigation.authGraph
import com.pawsaver.app.data.di.dataModule
import com.pawsaver.app.data.session.AuthState
import com.pawsaver.app.data.session.SessionManager
import com.pawsaver.app.lost.di.lostModule
import com.pawsaver.app.lost.navigation.lostGlobalGraph
import com.pawsaver.app.main.di.mainModule
import com.pawsaver.app.main.navigation.MainScreenRoute
import com.pawsaver.app.main.navigation.mainGraph
import com.pawsaver.app.network.di.networkModule
import com.pawsaver.app.profile.di.profileModule
import com.pawsaver.app.profile.navigation.profileGlobalGraph
import com.pawsaver.app.ui.components.AppCircularLoader
import com.pawsaver.app.ui.components.LocalNavController
import com.pawsaver.app.ui.navigation.appEnterTransition
import com.pawsaver.app.ui.navigation.appExitTransition
import com.pawsaver.app.ui.navigation.appPopEnterTransition
import com.pawsaver.app.ui.navigation.appPopExitTransition
import com.pawsaver.app.ui.navigation.rememberPrefersReducedMotion
import com.pawsaver.app.ui.theme.PawSaverTheme
import io.github.vinceglb.filekit.coil.addPlatformFileSupport
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.koinConfiguration

@OptIn(KoinExperimentalAPI::class)
@Composable
@Preview
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
                addPlatformFileSupport()
            }
            .crossfade(true)
            .build()
    }

    KoinApplication(
        configuration = koinConfiguration {
            modules(
                dataModule,
                networkModule,
                authModule,
                adoptionModule,
                lostModule,
                profileModule,
                mainModule
            )
        }
    ) {
        val sessionManager = koinInject<SessionManager>()
        val authState by sessionManager.authState.collectAsState()

        PawSaverTheme {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (authState is AuthState.Loading) {
                    AppCircularLoader()
                } else {
                    val navController = rememberNavController()
                    val reducedMotion = rememberPrefersReducedMotion()
                    val startDestination: Any = remember {
                        when (authState) {
                            AuthState.Authenticated, AuthState.Guest -> MainScreenRoute
                            else -> SignInScreenRoute
                        }
                    }
                    CompositionLocalProvider(LocalNavController provides navController) {
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            enterTransition = { appEnterTransition(reducedMotion) },
                            exitTransition = { appExitTransition(reducedMotion) },
                            popEnterTransition = { appPopEnterTransition(reducedMotion) },
                            popExitTransition = { appPopExitTransition(reducedMotion) }
                        ) {
                            authGraph(
                                onNavigateToMain = {
                                    navController.navigate(MainScreenRoute) {
                                        popUpTo<SignInScreenRoute> { inclusive = true }
                                    }
                                }
                            )
                            mainGraph(
                                onNavigateToSignIn = {
                                    navController.navigate(SignInScreenRoute) {
                                        popUpTo<MainScreenRoute> { inclusive = true }
                                    }
                                }
                            )
                            adoptionGlobalGraph()
                            lostGlobalGraph()
                            profileGlobalGraph(
                                onNavigateToAdoptionDetails = { id ->
                                    navController.navigate(AdoptionDetailsScreenRoute(id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
