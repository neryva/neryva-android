package com.example.neryva.feature.explore

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.neryva.feature.explore.presentation.ExploreScreen
import com.example.neryva.feature.explore.presentation.ExploreViewModel
import com.example.neryva.feature.explore.presentation.SpeciesDetailsScreen
import com.example.neryva.feature.explore.presentation.WelcomeScreen

private const val WelcomeRoute = "welcome"
private const val ExploreRoute = "explore"
private const val SpeciesDetailsRoute = "species/{speciesId}"

@Composable
fun ExploreFeature() {
    val navController = rememberNavController()
    val viewModel: ExploreViewModel = viewModel(factory = ExploreViewModel.Factory)
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = WelcomeRoute
    ) {
        composable(route = WelcomeRoute) {
            WelcomeScreen(
                onStartClick = {
                    navController.navigate(ExploreRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                    }
                }
            )
        }

        composable(route = ExploreRoute) {
            ExploreScreen(
                uiState = uiState,
                onSpeciesClick = { species ->
                    viewModel.selectSpecies(species.id)
                    navController.navigate("species/${species.id}")
                }
            )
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
                SpeciesDetailsScreen(
                    species = species,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
