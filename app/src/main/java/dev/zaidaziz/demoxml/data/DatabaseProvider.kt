package dev.zaidaziz.demoxml.data

import dev.zaidaziz.demoxml.DemoApplication
import dev.zaidaziz.shared.data.repository.AlbumRepository

/**
 * Singleton object providing access to database repositories.
 * Following KMP best practices for dependency management.
 */
object DatabaseProvider {

    private val database by lazy {
        DemoApplication.getInstance().database
    }

    /**
     * Provides a singleton instance of AlbumRepository.
     */
    val albumRepository: AlbumRepository by lazy {
        AlbumRepository(database)
    }

    // Add other repositories here as you migrate more tables
    // val userRepository: UserRepository by lazy { UserRepository(database) }
    // val photoRepository: PhotoRepository by lazy { PhotoRepository(database) }
}
