package app.fyle.ai.di

import app.fyle.ai.data.repository.DefaultMainRepository
import app.fyle.ai.data.repository.MainRepository

/**
 * Main Koin module that aggregates all other sub-modules.
 */
val appModule = listOf(
    dataModule,
    viewModelModule,
    org.koin.dsl.module {
        single<MainRepository> { DefaultMainRepository() }
    }
)
