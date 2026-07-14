package app.fyle.ai.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: NavGraph
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Onboarding Nested Graph
        navigation<NavGraph.Onboarding>(
            startDestination = OnboardingRoute.Welcome
        ) {
            composable<OnboardingRoute.Welcome> {
                app.fyle.ai.ui.onboarding.screens.WelcomeScreen(
                    onContinue = { navController.navigate(OnboardingRoute.Permissions) }
                )
            }
            composable<OnboardingRoute.Permissions> {
                app.fyle.ai.ui.onboarding.screens.PermissionsScreen(
                    onGrant = { navController.navigate(OnboardingRoute.StorageSetup) }
                )
            }
            composable<OnboardingRoute.StorageSetup> {
                val onboardingViewModel: app.fyle.ai.ui.onboarding.OnboardingViewModel = org.koin.androidx.compose.koinViewModel()
                app.fyle.ai.ui.onboarding.screens.StorageSetupScreen(
                    onGrant = { uri, name ->
                        onboardingViewModel.handleAction(app.fyle.ai.ui.onboarding.OnboardingUiEvent.GrantStorage(uri, name))
                    },
                    onFinish = {
                        onboardingViewModel.handleAction(app.fyle.ai.ui.onboarding.OnboardingUiEvent.FinishOnboarding)
                        navController.navigate(NavGraph.Main) {
                            popUpTo(NavGraph.Onboarding) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Main App Nested Graph
        navigation<NavGraph.Main>(
            startDestination = MainRoute.Home
        ) {
            composable<MainRoute.Home> {
                app.fyle.ai.ui.home.HomeScreen(
                    onCategoryClick = { category ->
                        navController.navigate(MainRoute.Search) // Placeholder: Search with filter
                    },
                    onStorageClick = { volume ->
                        navController.navigate(MainRoute.Browser(volume.rootUri?.toString()))
                    }
                )
            }
            composable<MainRoute.Browser> { backStackEntry ->
                val route = backStackEntry.toRoute<MainRoute.Browser>()
                app.fyle.ai.ui.browser.BrowserScreen(
                    treeUri = route.treeUri,
                    onNavigateBack = { navController.navigateUp() },
                    onFolderClick = { folder ->
                        navController.navigate(MainRoute.Browser(folder.uri.toString()))
                    },
                    onFileClick = { file ->
                        // Placeholder for file opening
                    }
                )
            }
            composable<MainRoute.Search> {
                Text("Search Screen (Placeholder)")
            }
            composable<MainRoute.Settings> {
                Text("Settings Screen (Placeholder)")
            }
        }
    }
}
