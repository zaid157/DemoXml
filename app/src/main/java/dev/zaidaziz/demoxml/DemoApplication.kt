package dev.zaidaziz.demoxml

import android.app.Application
import dev.zaidaziz.shared.data.db.Database
import dev.zaidaziz.shared.data.db.DatabaseDriverFactory

class DemoApplication : Application() {

    lateinit var database: Database
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        initializeDatabase()
    }

    private fun initializeDatabase() {
        val driverFactory = DatabaseDriverFactory(this)
        database = Database(driverFactory)
    }

    companion object {
        private lateinit var instance: DemoApplication

        fun getInstance(): DemoApplication = instance
    }
}
