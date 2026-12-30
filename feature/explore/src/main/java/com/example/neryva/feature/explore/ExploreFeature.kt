package com.example.neryva.feature.explore

import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.feature.explore.data.AnimalRepository
import com.example.neryva.feature.explore.data.ObisRepository
import com.example.neryva.feature.explore.data.OceanSpecies
import com.example.neryva.feature.explore.presentation.AboutNeryvaScreen
import com.example.neryva.feature.explore.presentation.AccessibilityScreen
import com.example.neryva.feature.explore.presentation.AnimalFilter
import com.example.neryva.feature.explore.presentation.AnimalScreen
import com.example.neryva.feature.explore.presentation.AppSettings
import com.example.neryva.feature.explore.presentation.AppSettingsStore
import com.example.neryva.feature.explore.presentation.CollectionScreen
import com.example.neryva.feature.explore.presentation.CompareScreen
import com.example.neryva.feature.explore.presentation.DescentScreen
import com.example.neryva.feature.explore.presentation.DailyEncounterScreen
import com.example.neryva.feature.explore.presentation.DiscoveriesScreen
import com.example.neryva.feature.explore.presentation.DiscoveryDetailsScreen
import com.example.neryva.feature.explore.presentation.ExploreCatalogScreen
import com.example.neryva.feature.explore.presentation.ExploreScreen
import com.example.neryva.feature.explore.presentation.ExploreViewModel
import com.example.neryva.feature.explore.presentation.FavoritesScreen
import com.example.neryva.feature.explore.presentation.FiltersScreen
import com.example.neryva.feature.explore.presentation.GlobalMapScreen
import com.example.neryva.feature.explore.presentation.IrisId
import com.example.neryva.feature.explore.presentation.LanguageScreen
import com.example.neryva.feature.explore.presentation.LocalAnimals
import com.example.neryva.feature.explore.presentation.LocalAppSettings
import com.example.neryva.feature.explore.presentation.LocationHistoryScreen
import com.example.neryva.feature.explore.presentation.NewAnimalDetailsScreen
import com.example.neryva.feature.explore.presentation.NotificationPreferencesScreen
import com.example.neryva.feature.explore.presentation.NotificationsScreen
import com.example.neryva.feature.explore.presentation.OceanSpeciesScreen
import com.example.neryva.feature.explore.presentation.OceanViewModel
import com.example.neryva.feature.explore.presentation.OnboardingScreen
import com.example.neryva.feature.explore.presentation.ProfileScreen
import com.example.neryva.feature.explore.presentation.SavedAnimal
import com.example.neryva.feature.explore.presentation.ScientificSourcesScreen
import com.example.neryva.feature.explore.presentation.SearchScreen
import com.example.neryva.feature.explore.presentation.SettingsScreen
import com.example.neryva.feature.explore.presentation.SpeciesAboutScreen
import com.example.neryva.feature.explore.presentation.TrackingScreen
import com.example.neryva.feature.explore.presentation.WelcomeScreen
import com.example.neryva.feature.explore.presentation.WhaleStoryTitle
import com.example.neryva.feature.explore.presentation.animalId
import com.example.neryva.feature.explore.presentation.animalKey
import com.example.neryva.feature.explore.presentation.hasStory
import com.example.neryva.feature.explore.presentation.localDay
import com.example.neryva.feature.explore.presentation.ofDay
import com.example.neryva.feature.explore.presentation.rememberAppSettingsStore
import com.example.neryva.feature.explore.presentation.rememberDiveLogStore
import com.example.neryva.feature.explore.presentation.toSaved
import com.example.neryva.feature.explore.presentation.toSpecies

private const val WelcomeRoute = "welcome"
private const val OnboardingRoute = "onboarding/{step}"
private const val OnboardingStartRoute = "onboarding/1"
private const val ExploreRoute = "explore"
private const val ExploreCatalogRoute = "explore/catalog"
private const val SearchRoute = "search"
private const val FiltersRoute = "filters"
private const val GlobalMapRoute = "global-map"
private const val OceanSpeciesRoute = "global-map/species"
private const val TrackingRoute = "tracking/{speciesId}"
private const val LocationHistoryRoute = "location-history/{speciesId}"
private const val DailyEncounterRoute = "daily-encounter"
private const val CollectionRoute = "collection"
private const val DescentRoute = "descent"
private const val CompareRoute = "compare/{speciesId}"
private const val SpeciesAboutRoute = "species-about/{speciesId}"
private const val SpeciesDetailsRoute = "species/{speciesId}"
private const val FavoritesRoute = "favorites"
private const val DiscoveriesRoute = "discoveries"
private const val DiscoveryDetailsRoute = "discovery/{title}"
private const val NotificationsRoute = "notifications"
private const val ProfileRoute = "profile"
private const val SettingsRoute = "settings"
private const val LanguageRoute = "language"
private const val AccessibilityRoute = "accessibility"
private const val NotificationPreferencesRoute = "notification-preferences"
private const val ScientificSourcesRoute = "scientific-sources"
private const val AboutNeryvaRoute = "about-neryva"

private val TabRoutes = listOf(ExploreRoute, ExploreCatalogRoute, GlobalMapRoute, FavoritesRoute, ProfileRoute)

@Composable
fun ExploreFeature() {
    val store = rememberAppSettingsStore()
    val density = LocalDensity.current
    val scaledDensity = Density(density.density, density.fontScale * store.settings.textSize.scale)

    CompositionLocalProvider(LocalAppSettings provides store.settings, LocalDensity provides scaledDensity) {
        ExploreNavigation(store)
    }
}

@Composable
private fun ExploreNavigation(store: AppSettingsStore) {
    val navController = rememberNavController()
    val diveLog = rememberDiveLogStore()
    val viewModel: ExploreViewModel = viewModel(factory = ExploreViewModel.Factory)
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current.applicationContext
    val animals = remember { AnimalRepository(context, ObisRepository(context)) }
    val collection = remember { animals.catalog.sortedByDescending { hasStory(it.id) } }
    var filter by rememberSaveable(stateSaver = AnimalFilter.Saver) { mutableStateOf(AnimalFilter()) }
    var today by remember { mutableLongStateOf(localDay()) }
    LifecycleResumeEffect(Unit) {
        today = localDay()
        onPauseOrDispose {}
    }
    val animalOfDay = remember(today) { animals.catalog.ofDay(today) }
    val ocean: OceanViewModel = viewModel { OceanViewModel(animals.obis) }
    val onTabSelected: (Int) -> Unit = { navController.navigateBottomRoute(TabRoutes[it]) }
    val findAnimal: (String) -> SavedAnimal? = { key ->
        animalId(key)?.let { id -> animals.find(id)?.toSaved() ?: diveLog.found[id] }
    }
    val openAnimal: (OceanSpecies) -> Unit = { species ->
        if (!animals.isBundled(species.id) && species.id !in diveLog.found) {
            diveLog.remember(SavedAnimal(species.id, species.scientificName, species.name))
        }
        navController.navigate("species/${animalKey(species.id)}")
    }
    val showOnMap: (SavedAnimal) -> Unit = { animal ->
        ocean.selectSpecies(OceanSpecies(animal.id, animal.scientificName, animal.name, null))
        // Restoring the tab's saved state could bring back the page the user is leaving.
        navController.navigate(GlobalMapRoute) {
            launchSingleTop = true
            popUpTo(ExploreRoute)
        }
    }

    CompositionLocalProvider(LocalAnimals provides animals) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Abyss)
    ) {
        NavHost(
        navController = navController,
        startDestination = WelcomeRoute,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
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
                animalOfDay = animalOfDay,
                onAnimalOfDayClick = { navController.navigate(DailyEncounterRoute) },
                onTabSelected = onTabSelected,
                onDiscoveriesClick = { navController.navigate(DiscoveriesRoute) },
                onDescendClick = { navController.navigate(DescentRoute) },
                onNotificationsClick = { navController.navigate(NotificationsRoute) },
                onDepthReached = diveLog::reach,
                onSpeciesClick = { species ->
                    viewModel.selectSpecies(species.id)
                    navController.navigate("species/${species.id}")
                }
            )
        }

        composable(route = ExploreCatalogRoute) {
            ExploreCatalogScreen(
                animals = remember(filter) { collection.filter(filter::matches) },
                filter = filter,
                onFilterChange = { filter = it },
                favoriteIds = diveLog.favoriteIds,
                onFavoriteToggle = diveLog::toggleFavorite,
                onAnimalClick = { openAnimal(it.toSpecies()) },
                onSearchClick = { navController.navigate(SearchRoute) },
                onFiltersClick = { navController.navigate(FiltersRoute) },
                onTabSelected = onTabSelected
            )
        }

        composable(route = SearchRoute) {
            val search: OceanViewModel = viewModel { OceanViewModel(animals.obis) }
            val state by search.list.collectAsState()
            SearchScreen(
                animals = remember(filter) { collection.filter(filter::matches) },
                filter = filter,
                onFilterClear = { filter = AnimalFilter() },
                state = state,
                onQueryChange = search::search,
                onSpeciesClick = openAnimal,
                onFiltersClick = { navController.navigate(FiltersRoute) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = FiltersRoute) {
            FiltersScreen(
                animals = collection,
                applied = filter,
                onApply = {
                    filter = it
                    navController.popBackStack()
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = GlobalMapRoute) {
            val state by ocean.map.collectAsState()
            GlobalMapScreen(
                state = state,
                showHint = !diveLog.mapHintSeen,
                onHintDismiss = diveLog::dismissMapHint,
                onStart = ocean::start,
                onGroupClick = ocean::selectGroup,
                onSpeciesClick = ocean::selectSpecies,
                onClearSpecies = ocean::clearSpecies,
                onPlaceClick = ocean::openPlace,
                onPlaceClose = ocean::closePlace,
                onChooseClick = { navController.navigate(OceanSpeciesRoute) },
                onAnimalClick = openAnimal,
                onRetry = ocean::loadMap,
                onTabSelected = onTabSelected
            )
        }

        composable(route = OceanSpeciesRoute) {
            val mapState by ocean.map.collectAsState()
            val state by ocean.list.collectAsState()
            OceanSpeciesScreen(
                group = mapState.group,
                state = state,
                onQueryChange = ocean::search,
                onLoadMore = ocean::loadMore,
                onSpeciesClick = {
                    ocean.selectSpecies(it)
                    navController.popBackStack()
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = TrackingRoute,
            arguments = listOf(navArgument("speciesId") { type = NavType.StringType })
        ) { entry ->
            val speciesId = entry.arguments?.getString("speciesId").orEmpty()
            TrackingScreen(
                speciesId = speciesId,
                onBackClick = { navController.popBackStack() },
                onHistoryClick = { navController.navigate("location-history/$speciesId") }
            )
        }

        composable(
            route = LocationHistoryRoute,
            arguments = listOf(navArgument("speciesId") { type = NavType.StringType })
        ) { entry ->
            LocationHistoryScreen(
                speciesId = entry.arguments?.getString("speciesId").orEmpty(),
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = DailyEncounterRoute) {
            val key = animalKey(animalOfDay.id)
            LaunchedEffect(key) { diveLog.meet(key) }
            DailyEncounterScreen(
                animal = animalOfDay,
                favorite = key in diveLog.favoriteIds,
                onFavoriteToggle = { diveLog.toggleFavorite(key) },
                onMapClick = { showOnMap(animalOfDay.toSaved()) },
                onAnimalClick = { openAnimal(animalOfDay.toSpecies()) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = DescentRoute) {
            DescentScreen(
                animals = collection,
                onAnimalClick = { openAnimal(it.toSpecies()) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = CollectionRoute) {
            CollectionScreen(
                animals = collection,
                metIds = diveLog.metIds,
                onAnimalClick = { openAnimal(it.toSpecies()) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = CompareRoute,
            arguments = listOf(navArgument("speciesId") { type = NavType.StringType })
        ) { entry ->
            CompareScreen(
                animals = collection,
                firstId = animalId(entry.arguments?.getString("speciesId").orEmpty()),
                onAnimalClick = { openAnimal(it.toSpecies()) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = FavoritesRoute) {
            FavoritesScreen(
                favorites = diveLog.favoriteIds.mapNotNull(findAnimal),
                find = findAnimal,
                onFavoriteToggle = diveLog::toggleFavorite,
                onAnimalClick = { navController.navigate("species/${it.key}") },
                onTrackingClick = { navController.navigate("tracking/${it.key}") },
                onMapClick = showOnMap,
                onTabSelected = onTabSelected
            )
        }

        composable(route = DiscoveriesRoute) {
            DiscoveriesScreen(
                onDiscoveryClick = { title -> navController.navigate("discovery/${Uri.encode(title)}") },
                onBackClick = { navController.popBackStack() },
                onTabSelected = onTabSelected
            )
        }

        composable(
            route = DiscoveryDetailsRoute,
            arguments = listOf(navArgument("title") { type = NavType.StringType })
        ) { entry ->
            val title = entry.arguments?.getString("title") ?: "Descoberta"
            LaunchedEffect(title) { if (title == WhaleStoryTitle) diveLog.meet(IrisId) }
            DiscoveryDetailsScreen(
                title = title,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = NotificationsRoute) {
            NotificationsScreen(
                settings = store.settings,
                onBackClick = { navController.popBackStack() },
                onTrackingClick = { navController.navigate("tracking/$it") },
                onHistoryClick = { navController.navigate("location-history/$it") },
                onDiscoveryClick = { navController.navigate("discovery/${Uri.encode(it)}") },
                onFavoritesClick = { navController.navigateBottomRoute(FavoritesRoute) },
                onPreferencesClick = {
                    navController.navigate(NotificationPreferencesRoute) { popUpTo(NotificationsRoute) { inclusive = true } }
                }
            )
        }

        composable(route = ProfileRoute) {
            ProfileScreen(
                collection = remember { collection.map { it.toSaved() } },
                found = remember(diveLog.found, diveLog.metIds) { diveLog.found.values.filter { it.key in diveLog.metIds } },
                favoriteCount = diveLog.favoriteIds.size,
                metIds = diveLog.metIds,
                maxDepth = diveLog.maxDepth,
                onAnimalClick = { navController.navigate("species/${it.key}") },
                onWhaleStoryClick = { navController.navigate("discovery/${Uri.encode(WhaleStoryTitle)}") },
                onDiscoveriesClick = { navController.navigate(DiscoveriesRoute) },
                onCollectionClick = { navController.navigate(CollectionRoute) },
                onSettingsClick = { navController.navigate(SettingsRoute) },
                onTabSelected = onTabSelected
            )
        }

        composable(route = SettingsRoute) {
            SettingsScreen(
                settings = store.settings,
                onBackClick = { navController.popBackStack() },
                onLanguageClick = { navController.navigate(LanguageRoute) },
                onAccessibilityClick = { navController.navigate(AccessibilityRoute) },
                onNotificationsClick = { navController.navigate(NotificationPreferencesRoute) },
                onScientificSourcesClick = { navController.navigate(ScientificSourcesRoute) },
                onAboutClick = { navController.navigate(AboutNeryvaRoute) },
                onRestoreClick = { store.update(AppSettings()) }
            )
        }

        composable(route = LanguageRoute) {
            LanguageScreen(store.settings, store::update, onBackClick = { navController.popBackStack() })
        }

        composable(route = AccessibilityRoute) {
            AccessibilityScreen(store.settings, store::update, onBackClick = { navController.popBackStack() })
        }

        composable(route = NotificationPreferencesRoute) {
            NotificationPreferencesScreen(
                settings = store.settings,
                onSettingsChange = store::update,
                onNotificationsClick = {
                    navController.navigate(NotificationsRoute) { popUpTo(NotificationPreferencesRoute) { inclusive = true } }
                },
                onBackClick = { navController.popBackStack() }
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
                val species = uiState.species.find { it.id == speciesId }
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
                val speciesId = entry.arguments?.getString("speciesId").orEmpty()
                val species = uiState.species.find { it.id == speciesId }
                val animal = findAnimal(speciesId)

                if (species == null && animal == null) {
                    Text("Esp\u00e9cie n\u00e3o encontrada.")
                } else if (species == null && animal != null) {
                    LaunchedEffect(speciesId) { diveLog.meet(speciesId) }
                    AnimalScreen(
                        animal = animal,
                        favorite = speciesId in diveLog.favoriteIds,
                        onLoaded = { if (!animals.isBundled(it.id)) diveLog.remember(it) },
                        onFavoriteToggle = { diveLog.toggleFavorite(speciesId) },
                        onMapClick = { showOnMap(animal) },
                        onCompareClick = { navController.navigate("compare/$speciesId") },
                        onBackClick = { navController.popBackStack() }
                    )
                } else if (species != null) {
                    LaunchedEffect(species.id) { diveLog.meet(species.id) }
                    NewAnimalDetailsScreen(
                        species = species,
                        favorite = species.id in diveLog.favoriteIds,
                        onFavoriteToggle = { diveLog.toggleFavorite(species.id) },
                        onBackClick = { navController.popBackStack() },
                        onTrackingClick = { navController.navigate("tracking/${species.id}") },
                        onMapClick = { animal?.let(showOnMap) },
                        onCompareClick = { navController.navigate("compare/${species.id}") },
                        onAboutClick = { navController.navigate("species-about/${species.id}") }
                    )
                }
            }
        }
    }
    }
}

private fun NavHostController.navigateBottomRoute(route: String) {
    navigate(route) {
        launchSingleTop = true
        restoreState = true
        popUpTo(ExploreRoute) {
            saveState = true
        }
    }
}
