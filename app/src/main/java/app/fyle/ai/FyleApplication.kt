package app.fyle.ai

import android.app.Application
import app.fyle.ai.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Application entry point responsible for bootstrapping Koin's dependency
 * injection container before any UI or component is created.
 */
class FyleApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            // Log Koin activity in debug builds for easier DI troubleshooting.
            androidLogger(Level.ERROR)
            androidContext(this@FyleApplication)
            modules(appModule)
        }
    }
}
