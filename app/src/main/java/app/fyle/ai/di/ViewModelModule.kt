package app.fyle.ai.di

import app.fyle.ai.ui.browser.BrowserViewModel
import app.fyle.ai.ui.home.HomeViewModel
import app.fyle.ai.ui.main.MainViewModel
import app.fyle.ai.ui.onboarding.OnboardingViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    factory { MainViewModel(repository = get()) }
    viewModel { OnboardingViewModel(get(), get()) }
    viewModel { HomeViewModel(get()) }
    viewModel { BrowserViewModel(get(), get()) }
}
