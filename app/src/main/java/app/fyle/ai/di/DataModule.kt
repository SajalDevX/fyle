package app.fyle.ai.di

import androidx.room.Room
import app.fyle.ai.data.datasource.saf.SafDataSource
import app.fyle.ai.data.datasource.local.LocalFileDataSource
import app.fyle.ai.data.db.FyleDatabase
import app.fyle.ai.data.repository.DefaultFileRepository
import app.fyle.ai.data.repository.DefaultStorageRepository
import app.fyle.ai.data.repository.FileOperationRepository
import app.fyle.ai.data.repository.FileRepository
import app.fyle.ai.data.repository.OnboardingRepository
import app.fyle.ai.data.repository.StorageRepository
import app.fyle.ai.data.repository.WorkManagerFileOperationRepository
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val dataModule = module {
    // Dispatchers
    single(named("io")) { Dispatchers.IO }
    single(named("default")) { Dispatchers.Default }
    single(named("main")) { Dispatchers.Main }

    // Database
    single {
        Room.databaseBuilder(
            androidContext(),
            FyleDatabase::class.java,
            "fyle_db"
        ).build()
    }
    single { get<FyleDatabase>().storageGrantDao() }

    // Data Sources
    single { SafDataSource(androidContext(), get(named("io"))) }
    single { LocalFileDataSource(get(named("io"))) }

    // Repositories
    single { OnboardingRepository(androidContext()) }
    single<StorageRepository> { DefaultStorageRepository(androidContext(), get()) }
    single<FileRepository> { DefaultFileRepository(get(), get()) }
    single<FileOperationRepository> { WorkManagerFileOperationRepository(androidContext()) }
}
