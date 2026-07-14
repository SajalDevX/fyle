package app.fyle.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import app.fyle.ai.data.repository.OnboardingRepository
import app.fyle.ai.ui.navigation.AppNavigation
import app.fyle.ai.ui.navigation.NavGraph
import app.fyle.ai.ui.theme.FyleTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val onboardingRepository: OnboardingRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isOnboardingCompleted by onboardingRepository.isOnboardingCompleted
                .collectAsState(initial = null)

            FyleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (isOnboardingCompleted != null) {
                            val navController = rememberNavController()
                            val startDestination = if (isOnboardingCompleted == true) {
                                NavGraph.Main
                            } else {
                                NavGraph.Onboarding
                            }

                            AppNavigation(
                                navController = navController,
                                startDestination = startDestination
                            )
                        }
                    }
                }
            }
        }
    }
}
