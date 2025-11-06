package dev.zaidaziz.shared.data.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.zaidaziz.demoxml.AppDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        // Create a custom schema that handles migration from existing database version 2
        val customSchema = object : SqlSchema<QueryResult.Value<Unit>> by AppDatabase.Schema {
            override val version: Long = 2  // Match the existing database version

            override fun migrate(
                driver: SqlDriver,
                oldVersion: Long,
                newVersion: Long,
                vararg callbacks: AfterVersion
            ): QueryResult.Value<Unit> {
                // If database already exists at version 2, no migration needed
                if (oldVersion == 2L && newVersion == 2L) {
                    return QueryResult.Unit
                }
                // For any other case, use default migration
                return AppDatabase.Schema.migrate(driver, oldVersion, newVersion, *callbacks)
            }
        }

        return AndroidSqliteDriver(
            schema = customSchema,
            context = context,
            name = "app_data.db"  // Same database name as your existing SQLite database
        )
    }
}
