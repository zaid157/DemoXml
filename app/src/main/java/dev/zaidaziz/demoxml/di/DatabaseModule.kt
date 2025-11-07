package dev.zaidaziz.demoxml.di

import dev.zaidaziz.demoxml.database.CommentDao
import dev.zaidaziz.demoxml.database.PhotoDao
import dev.zaidaziz.demoxml.database.PostDao
import dev.zaidaziz.demoxml.database.TodoDao
import dev.zaidaziz.demoxml.database.UserDao
import dev.zaidaziz.shared.data.db.Database
import dev.zaidaziz.shared.data.db.DatabaseDriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Koin module for database-related dependencies.
 * Provides DAOs and shared database instances.
 */
val databaseModule = module {

    // SQLDelight Database (KMP)
    single {
        DatabaseDriverFactory(androidContext())
    }

    single {
        Database(get())
    }

    // Legacy SQLite DAOs
    single { PostDao(androidContext()) }
    single { UserDao(androidContext()) }
    single { PhotoDao(androidContext()) }
    single { CommentDao(androidContext()) }
    single { TodoDao(androidContext()) }
}
