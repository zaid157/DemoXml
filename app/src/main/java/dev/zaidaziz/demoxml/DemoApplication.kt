package dev.zaidaziz.demoxml

import android.app.Application
import dev.zaidaziz.demoxml.di.appModules
import dev.zaidaziz.shared.data.db.Database
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class DemoApplication : Application() {

    // Inject database from Koin instead of manual initialization
    val database: Database by inject()

    override fun onCreate() {
        super.onCreate()
        instance = this
        initializeKoin()
    }

    private fun initializeKoin() {
        startKoin {
            // Log Koin into Android logger
            androidLogger(Level.ERROR)
            // Reference Android context
            androidContext(this@DemoApplication)
            // Load modules
            modules(appModules)
        }
    }

    companion object {
        private lateinit var instance: DemoApplication

        fun getInstance(): DemoApplication = instance
    }
}
