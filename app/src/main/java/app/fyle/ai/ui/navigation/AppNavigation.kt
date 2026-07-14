package app.fyle.ai.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import app.fyle.ai.ui.browser.BrowserScreen
import app.fyle.ai.ui.home.HomeScreen
import app.fyle.ai.ui.onboarding.OnboardingUiEvent
import app.fyle.ai.ui.onboarding.OnboardingViewModel
import app.fyle.ai.ui.onboarding.screens.PermissionsScreen
import app.fyle.ai.ui.onboarding.screens.StorageSetupScreen
import app.fyle.ai.ui.onboarding.screens.WelcomeScreen
import org.koin.androidx.compose.koinViewModel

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
                WelcomeScreen(
                    onContinue = { navController.navigate(OnboardingRoute.Permissions) }
                )
            }
            composable<OnboardingRoute.Permissions> {
                PermissionsScreen(
                    onNext = { navController.navigate(OnboardingRoute.StorageSetup) }
                )
            }
            composable<OnboardingRoute.StorageSetup> {
                val onboardingViewModel: OnboardingViewModel = koinViewModel()
                StorageSetupScreen(
                    onFinish = {
                        onboardingViewModel.handleAction(OnboardingUiEvent.FinishOnboarding)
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
                HomeScreen(
                    onCategoryClick = { category ->
                        navController.navigate(MainRoute.Search)
                    },
                    onStorageClick = { volume ->
                        // volume.id for internal is "internal"
                        val path = if (volume.isInternal) null else volume.id
                        navController.navigate(MainRoute.Browser(path))
                    }
                )
            }
            composable<MainRoute.Browser> { backStackEntry ->
                val route = backStackEntry.toRoute<MainRoute.Browser>()
                BrowserScreen(
                    treeUri = route.treeUri,
                    onNavigateBack = { navController.navigateUp() },
                    onFolderClick = { folder ->
                        navController.navigate(MainRoute.Browser(folder.id))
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
