package app.fyle.ai.ui.navigation

import kotlinx.serialization.Serializable

/**
 * High-level navigation graphs.
 */
@Serializable
sealed interface NavGraph {
    @Serializable data object Onboarding : NavGraph
    @Serializable data object Main : NavGraph
}

/**
 * Destinations within the Onboarding graph.
 */
@Serializable
sealed interface OnboardingRoute {
    @Serializable data object Welcome : OnboardingRoute
    @Serializable data object Permissions : OnboardingRoute
    @Serializable data object StorageSetup : OnboardingRoute
}

/**
 * Destinations within the Main app graph.
 */
@Serializable
sealed interface MainRoute {
    @Serializable data object Home : MainRoute
    @Serializable data class Browser(val treeUri: String? = null) : MainRoute
    @Serializable data object Search : MainRoute
    @Serializable data object Settings : MainRoute
}
