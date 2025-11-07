package dev.zaidaziz.demoxml.di

/**
 * Combines all Koin modules into a single list for easy initialization.
 */
val appModules = listOf(
    networkModule,
    databaseModule,
    repositoryModule
)
