package dev.zaidaziz.demoxml

import dev.zaidaziz.demoxml.api.ApiService
import dev.zaidaziz.demoxml.api.CommentService
import dev.zaidaziz.demoxml.api.TodoService
import dev.zaidaziz.shared.data.db.Database
import dev.zaidaziz.shared.data.network.AlbumService
import dev.zaidaziz.shared.data.repository.AlbumRepository
import org.koin.dsl.module
import org.mockito.Mockito.mock

/**
 * Test module for Koin that provides mocked dependencies for unit tests.
 * This allows us to test components in isolation without real implementations.
 */
val testModule = module {
    // Mock API services
    single<ApiService> { mock(ApiService::class.java) }
    single<CommentService> { mock(CommentService::class.java) }
    single<TodoService> { mock(TodoService::class.java) }
    single<AlbumService> { mock(AlbumService::class.java) }

    // Mock Database
    single<Database> { mock(Database::class.java) }

    // Provide real repository with mocked database
    single { AlbumRepository(get()) }
}
