package com.example.neryva.feature.explore

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.feature.explore.presentation.CompareScreen
import com.example.neryva.feature.explore.presentation.DiscoveriesScreen
import com.example.neryva.feature.explore.presentation.DiscoveryDetailsScreen
import com.example.neryva.feature.explore.presentation.ExploreCatalogScreen
import com.example.neryva.feature.explore.presentation.ExploreScreen
import com.example.neryva.feature.explore.presentation.ExploreViewModel
import com.example.neryva.feature.explore.presentation.FavoritesScreen
import com.example.neryva.feature.explore.presentation.FiltersScreen
import com.example.neryva.feature.explore.presentation.GlobalMapScreen
import com.example.neryva.feature.explore.presentation.LocationHistoryScreen
import com.example.neryva.feature.explore.presentation.NotificationPreferencesScreen
import com.example.neryva.feature.explore.presentation.NotificationsScreen
import com.example.neryva.feature.explore.presentation.NewAnimalDetailsScreen
import com.example.neryva.feature.explore.presentation.SearchScreen
import com.example.neryva.feature.explore.presentation.OnboardingScreen
import com.example.neryva.feature.explore.presentation.AboutNeryvaScreen
import com.example.neryva.feature.explore.presentation.ProfileScreen
import com.example.neryva.feature.explore.presentation.ScientificSourcesScreen
import com.example.neryva.feature.explore.presentation.SettingsScreen
import com.example.neryva.feature.explore.presentation.SpeciesAboutScreen
import com.example.neryva.feature.explore.presentation.TrackingScreen
import com.example.neryva.feature.explore.presentation.SpeciesDetailsScreen
import com.example.neryva.feature.explore.presentation.WelcomeScreen

private const val WelcomeRoute = "welcome"
private const val OnboardingRoute = "onboarding/{step}"
private const val OnboardingStartRoute = "onboarding/1"
private const val ExploreRoute = "explore"
private const val ExploreCatalogRoute = "explore/catalog"
private const val SearchRoute = "search"
private const val FiltersRoute = "filters"
private const val GlobalMapRoute = "global-map"
private const val TrackingRoute = "tracking"
private const val LocationHistoryRoute = "location-history"
private const val CompareRoute = "compare"
private const val SpeciesAboutRoute = "species-about/{speciesId}"
private const val SpeciesDetailsRoute = "species/{speciesId}"
private const val FavoritesRoute = "favorites"
private const val DiscoveriesRoute = "discoveries"
private const val DiscoveryDetailsRoute = "discovery/{title}"
private const val NotificationsRoute = "notifications"
private const val ProfileRoute = "profile"
private const val SettingsRoute = "settings"
private const val NotificationPreferencesRoute = "notification-preferences"
private const val ScientificSourcesRoute = "scientific-sources"
private const val AboutNeryvaRoute = "about-neryva"

@Composable
fun ExploreFeature() {
    val navController = rememberNavController()
    val viewModel: ExploreViewModel = viewModel(factory = ExploreViewModel.Factory)
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Abyss)
    ) {
        NavHost(
        navController = navController,
        startDestination = WelcomeRoute,
        enterTransition = {
            if (
                initialState.destination.route?.startsWith("onboarding/") == true &&
                targetState.destination.route == ExploreRoute
            ) {
                val duration = 650
                val easing = FastOutSlowInEasing
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(duration, easing = easing)
                ) + fadeIn(animationSpec = tween(duration, easing = easing)) +
                    scaleIn(
                        initialScale = 0.92f,
                        animationSpec = tween(duration, easing = easing)
                    )
            } else if (
                initialState.destination.route?.startsWith("onboarding/") == true &&
                targetState.destination.route?.startsWith("onboarding/") == true
            ) {
                fadeIn(animationSpec = tween(450, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.985f,
                        animationSpec = tween(450, easing = FastOutSlowInEasing)
                    )
            } else {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(520, easing = FastOutSlowInEasing))
            }
        },
        exitTransition = {
            if (
                initialState.destination.route?.startsWith("onboarding/") == true &&
                targetState.destination.route == ExploreRoute
            ) {
                val duration = 500
                val easing = FastOutSlowInEasing
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(duration, easing = easing)
                ) + fadeOut(animationSpec = tween(duration, easing = easing)) +
                    scaleOut(
                        targetScale = 1.06f,
                        animationSpec = tween(duration, easing = easing)
                    )
            } else if (
                initialState.destination.route?.startsWith("onboarding/") == true &&
                targetState.destination.route?.startsWith("onboarding/") == true
            ) {
                fadeOut(animationSpec = tween(300, easing = FastOutSlowInEasing)) +
                    scaleOut(
                        targetScale = 1.015f,
                        animationSpec = tween(450, easing = FastOutSlowInEasing)
                    )
            } else {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(350, easing = FastOutSlowInEasing))
            }
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(520, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(520, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.96f,
                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(520, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(350, easing = FastOutSlowInEasing)) +
                scaleOut(
                    targetScale = 1.04f,
                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                )
        }
    ) {
        composable(route = WelcomeRoute) {
            WelcomeScreen(
                onStartClick = {
                    navController.navigate(OnboardingStartRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = OnboardingRoute,
            arguments = listOf(navArgument("step") { type = NavType.IntType })
        ) { entry ->
            val step = entry.arguments?.getInt("step") ?: 1
            OnboardingScreen(
                step = step,
                onSkipClick = {
                    navController.navigate(ExploreRoute) {
                        popUpTo(OnboardingStartRoute) { inclusive = true }
                    }
                },
                onNextClick = {
                    if (step < 3) {
                        navController.navigate("onboarding/${step + 1}")
                    } else {
                        navController.navigate(ExploreRoute) {
                            popUpTo(OnboardingStartRoute) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(route = ExploreRoute) {
            ExploreScreen(
                uiState = uiState,
                onExploreClick = { navController.navigate(ExploreCatalogRoute) },
                onMapClick = { navController.navigate(GlobalMapRoute) },
                onDiscoveriesClick = { navController.navigate(DiscoveriesRoute) },
                onFavoritesClick = { navController.navigate(FavoritesRoute) },
                onProfileClick = { navController.navigate(ProfileRoute) },
                onNotificationsClick = { navController.navigate(NotificationsRoute) },
                onSpeciesClick = { species ->
                    viewModel.selectSpecies(species.id)
                    navController.navigate("species/${species.id}")
                }
            )
        }

        composable(route = ExploreCatalogRoute) {
            ExploreCatalogScreen(
                species = uiState.species,
                onSpeciesClick = { species ->
                    viewModel.selectSpecies(species.id)
                    navController.navigate("species/${species.id}")
                },
                onSearchClick = { navController.navigate(SearchRoute) },
                onFiltersClick = { navController.navigate(FiltersRoute) },
                onHomeClick = { navController.navigate(ExploreRoute) },
                onMapClick = { navController.navigate(GlobalMapRoute) },
                onFavoritesClick = { navController.navigate(FavoritesRoute) },
                onProfileClick = { navController.navigate(ProfileRoute) }
            )
        }

        composable(route = SearchRoute) {
            SearchScreen(
                species = uiState.species,
                onBackClick = { navController.popBackStack() },
                onSpeciesClick = { species ->
                    viewModel.selectSpecies(species.id)
                    navController.navigate("species/${species.id}")
                },
                onFiltersClick = { navController.navigate(FiltersRoute) }
            )
        }

        composable(route = FiltersRoute) {
            FiltersScreen(
                onBackClick = { navController.popBackStack() },
                onApplyClick = { navController.popBackStack() },
                onClearClick = {}
            )
        }

        composable(route = GlobalMapRoute) {
            GlobalMapScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = TrackingRoute) {
            TrackingScreen(
                onBackClick = { navController.popBackStack() },
                onHistoryClick = { navController.navigate(LocationHistoryRoute) }
            )
        }

        composable(route = LocationHistoryRoute) {
            LocationHistoryScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = CompareRoute) {
            CompareScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = FavoritesRoute) {
            FavoritesScreen(
                species = uiState.species,
                onSpeciesClick = { species ->
                    viewModel.selectSpecies(species.id)
                    navController.navigate("species/${species.id}")
                },
                onHomeClick = { navController.navigate(ExploreRoute) },
                onExploreClick = { navController.navigate(ExploreCatalogRoute) },
                onMapClick = { navController.navigate(GlobalMapRoute) },
                onDiscoveriesClick = { navController.navigate(DiscoveriesRoute) },
                onProfileClick = { navController.navigate(ProfileRoute) }
            )
        }

        composable(route = DiscoveriesRoute) {
            DiscoveriesScreen(
                onDiscoveryClick = { title -> navController.navigate("discovery/$title") },
                onBackClick = { navController.popBackStack() },
                onHomeClick = { navController.navigate(ExploreRoute) },
                onExploreClick = { navController.navigate(ExploreCatalogRoute) },
                onMapClick = { navController.navigate(GlobalMapRoute) },
                onFavoritesClick = { navController.navigate(FavoritesRoute) },
                onProfileClick = { navController.navigate(ProfileRoute) }
            )
        }

        composable(
            route = DiscoveryDetailsRoute,
            arguments = listOf(navArgument("title") { type = NavType.StringType })
        ) { entry ->
            DiscoveryDetailsScreen(
                title = entry.arguments?.getString("title") ?: "Descoberta",
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = NotificationsRoute) {
            NotificationsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = ProfileRoute) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onSettingsClick = { navController.navigate(SettingsRoute) },
                onContinueExploringClick = { navController.navigate(ExploreRoute) }
            )
        }

        composable(route = SettingsRoute) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onNotificationsClick = { navController.navigate(NotificationPreferencesRoute) },
                onScientificSourcesClick = { navController.navigate(ScientificSourcesRoute) },
                onAboutClick = { navController.navigate(AboutNeryvaRoute) }
            )
        }

        composable(route = NotificationPreferencesRoute) {
            NotificationPreferencesScreen(
                onBackClick = { navController.popBackStack() },
                onBackToSettingsClick = { navController.popBackStack() }
            )
        }

        composable(route = ScientificSourcesRoute) {
            ScientificSourcesScreen(onBackClick = { navController.popBackStack() })
        }

        composable(route = AboutNeryvaRoute) {
            AboutNeryvaScreen(
                onBackClick = { navController.popBackStack() },
                onScientificSourcesClick = { navController.navigate(ScientificSourcesRoute) }
            )
        }

        composable(
            route = SpeciesAboutRoute,
            arguments = listOf(navArgument("speciesId") { type = NavType.StringType })
        ) { entry ->
            val speciesId = entry.arguments?.getString("speciesId")
            val species = uiState.selectedSpecies?.takeIf { it.id == speciesId }
            if (species == null) {
                Text("Espécie não encontrada.")
            } else {
                SpeciesAboutScreen(species = species, onBackClick = { navController.popBackStack() })
            }
        }

        composable(
            route = SpeciesDetailsRoute,
            arguments = listOf(navArgument("speciesId") { type = NavType.StringType })
        ) { entry ->
            val speciesId = entry.arguments?.getString("speciesId")
            val species = uiState.selectedSpecies?.takeIf { it.id == speciesId }

            if (species == null) {
                Text("Esp\u00e9cie n\u00e3o encontrada.")
            } else {
                NewAnimalDetailsScreen(
                    species = species,
                    onBackClick = { navController.popBackStack() },
                    onTrackingClick = { navController.navigate(TrackingRoute) },
                    onDiscoveriesClick = { navController.navigate("species-about/${species.id}") }
                )
            }
        }
        }
    }
}
