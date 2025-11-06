package dev.zaidaziz.shared.data.db

import dev.zaidaziz.demoxml.AppDatabase

class Database(databaseDriverFactory: DatabaseDriverFactory) {
    private val driver = databaseDriverFactory.createDriver()
    val database = AppDatabase(driver)

    val albumQueries = database.appDatabaseQueries
}
