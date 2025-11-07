package dev.zaidaziz.demoxml

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.zaidaziz.demoxml.api.ApiService
import dev.zaidaziz.demoxml.api.CommentService
import dev.zaidaziz.demoxml.api.TodoService
import dev.zaidaziz.demoxml.database.*
import dev.zaidaziz.shared.data.db.Database
import dev.zaidaziz.shared.data.db.DatabaseDriverFactory
import dev.zaidaziz.shared.data.network.AlbumService
import dev.zaidaziz.shared.data.repository.AlbumRepository
import org.junit.After
import org.junit.Before
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.mockito.Mockito.mock

/**
 * Base class for instrumented tests that need Koin DI.
 * Provides a test Koin module with mocked network services but real database.
 */
abstract class BaseKoinInstrumentedTest : KoinTest {

    protected lateinit var context: Context

    protected val testInstrumentedModule = module {
        // Mock API services for integration tests
        single<ApiService> { mock(ApiService::class.java) }
        single<CommentService> { mock(CommentService::class.java) }
        single<TodoService> { mock(TodoService::class.java) }
        single<AlbumService> { mock(AlbumService::class.java) }

        // Real database for integration testing
        single { DatabaseDriverFactory(androidContext()) }
        single { Database(get()) }

        // Real DAOs
        single { PostDao(androidContext()) }
        single { UserDao(androidContext()) }
        single { PhotoDao(androidContext()) }
        single { CommentDao(androidContext()) }
        single { TodoDao(androidContext()) }

        // Real Repository
        single { AlbumRepository(get()) }
    }

    @Before
    open fun setup() {
        context = ApplicationProvider.getApplicationContext()

        startKoin {
            androidContext(context)
            modules(testInstrumentedModule)
        }
    }

    @After
    open fun tearDown() {
        stopKoin()
    }
}
