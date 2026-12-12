package me.xahepgomez.colombiaapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import me.xahepgomez.colombiaapp.ui.components.MainTab
import me.xahepgomez.colombiaapp.ui.screens.ComunidadScreen
import me.xahepgomez.colombiaapp.ui.screens.LoginScreen
import me.xahepgomez.colombiaapp.ui.screens.MisLugaresScreen
import me.xahepgomez.colombiaapp.ui.screens.RegistrarLugarScreen
import me.xahepgomez.colombiaapp.ui.screens.RegistroScreen
import me.xahepgomez.colombiaapp.ui.viewmodel.ComunidadViewModel
import me.xahepgomez.colombiaapp.ui.viewmodel.LoginViewModel
import me.xahepgomez.colombiaapp.ui.viewmodel.MisLugaresViewModel
import me.xahepgomez.colombiaapp.ui.viewmodel.RegistrarLugarViewModel
import me.xahepgomez.colombiaapp.ui.viewmodel.RegistroViewModel

@Composable
fun RutaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val startDestination: RutaDestination = if (FirebaseAuth.getInstance().currentUser != null) {
        RutaDestination.MisLugares
    } else {
        RutaDestination.Login
    }

    val navigateToMainTab: (MainTab) -> Unit = { tab ->
        val target: RutaDestination = when (tab) {
            MainTab.MIS_LUGARES -> RutaDestination.MisLugares
            MainTab.COMUNIDAD -> RutaDestination.Comunidad
        }
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<RutaDestination.Login> {
            val viewModel: LoginViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isLoginSuccess) {
                if (uiState.isLoginSuccess) {
                    navController.navigate(RutaDestination.MisLugares) {
                        popUpTo<RutaDestination.Login> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            LoginScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onNavigateToRegister = {
                    navController.navigate(RutaDestination.Registro)
                }
            )
        }

        composable<RutaDestination.Registro> {
            val viewModel: RegistroViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isRegistered) {
                if (uiState.isRegistered) {
                    navController.navigate(RutaDestination.MisLugares) {
                        popUpTo<RutaDestination.Login> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            RegistroScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onBackClick = { navController.popBackStack() },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable<RutaDestination.MisLugares> {
            val viewModel: MisLugaresViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MisLugaresScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onSelectTab = navigateToMainTab,
                onAddPlaceClick = {
                    navController.navigate(RutaDestination.RegistrarLugar(placeId = null))
                },
                onEditPlaceClick = { place ->
                    navController.navigate(RutaDestination.RegistrarLugar(placeId = place.id))
                }
            )
        }

        composable<RutaDestination.Comunidad> {
            val viewModel: ComunidadViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ComunidadScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onSelectTab = navigateToMainTab
            )
        }

        composable<RutaDestination.RegistrarLugar> {
            val viewModel: RegistrarLugarViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isSaved) {
                if (uiState.isSaved) {
                    navController.popBackStack()
                }
            }

            RegistrarLugarScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
