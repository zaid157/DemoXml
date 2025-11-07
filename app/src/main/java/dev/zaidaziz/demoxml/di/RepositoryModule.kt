package dev.zaidaziz.demoxml.di

import dev.zaidaziz.shared.data.repository.AlbumRepository
import org.koin.dsl.module

/**
 * Koin module for repository-related dependencies.
 * Provides data repositories for the app.
 */
val repositoryModule = module {

    // Album Repository (uses SQLDelight database)
    single { AlbumRepository(get()) }

    // Add other repositories here as you migrate more tables to SQLDelight
    // single { UserRepository(get()) }
    // single { PostRepository(get()) }
}
