package dev.zaidaziz.demoxml.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.zaidaziz.demoxml.BaseKoinInstrumentedTest
import dev.zaidaziz.shared.data.model.Album
import dev.zaidaziz.shared.data.network.AlbumService
import dev.zaidaziz.shared.data.repository.AlbumRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.test.inject
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Integration test for Album feature end-to-end flow.
 * Tests the complete flow: API -> Repository -> Database -> Repository
 */
@RunWith(AndroidJUnit4::class)
class AlbumIntegrationTest : BaseKoinInstrumentedTest() {

    private val albumService: AlbumService by inject()
    private val albumRepository: AlbumRepository by inject()

    @After
    override fun tearDown() {
        // Clean up database after each test
        runBlocking {
            albumRepository.clearAllAlbums()
        }
        super.tearDown()
    }

    @Test
    fun testCompleteAlbumFlow_fetchAndStore() = runBlocking {
        // Given - Mock API response
        val mockAlbums = listOf(
            Album(id = 1, userId = 1, title = "Test Album 1"),
            Album(id = 2, userId = 1, title = "Test Album 2"),
            Album(id = 3, userId = 2, title = "Test Album 3")
        )
        whenever(albumService.getAllAlbums()).thenReturn(mockAlbums)

        // When - Fetch from API and save to database
        val fetchedAlbums = albumService.getAllAlbums()
        albumRepository.saveAlbums(fetchedAlbums)

        // Then - Verify data is in database
        val storedAlbums = albumRepository.getAllAlbums()
        assertEquals(3, storedAlbums.size)
        assertEquals("Test Album 1", storedAlbums[0].title)
        assertEquals("Test Album 2", storedAlbums[1].title)
        assertEquals("Test Album 3", storedAlbums[2].title)
    }

    @Test
    fun testOfflineMode_loadFromCache() = runBlocking {
        // Given - Pre-populate database
        val cachedAlbums = listOf(
            Album(id = 10, userId = 5, title = "Cached Album 1"),
            Album(id = 11, userId = 5, title = "Cached Album 2")
        )
        albumRepository.saveAlbums(cachedAlbums)

        // When - Load from cache (offline mode)
        val loadedAlbums = albumRepository.getAllAlbums()

        // Then - Should get cached data
        assertEquals(2, loadedAlbums.size)
        assertEquals("Cached Album 1", loadedAlbums[0].title)
        assertEquals("Cached Album 2", loadedAlbums[1].title)
    }

    @Test
    fun testUpsertBehavior_appendMode() = runBlocking {
        // Given - Initial albums
        val initialAlbums = listOf(
            Album(id = 1, userId = 1, title = "Album 1"),
            Album(id = 2, userId = 1, title = "Album 2")
        )
        albumRepository.addAlbums(initialAlbums)

        // When - Add more albums (some new, some updates)
        val newAlbums = listOf(
            Album(id = 2, userId = 1, title = "Album 2 Updated"),
            Album(id = 3, userId = 2, title = "Album 3")
        )
        albumRepository.addAlbums(newAlbums)

        // Then - Should have updated album 2 and added album 3
        val allAlbums = albumRepository.getAllAlbums()
        assertEquals(3, allAlbums.size)

        val album2 = allAlbums.find { it.id == 2 }
        assertEquals("Album 2 Updated", album2?.title)
    }

    @Test
    fun testClearCache() = runBlocking {
        // Given - Database with albums
        val albums = listOf(
            Album(id = 1, userId = 1, title = "Album 1"),
            Album(id = 2, userId = 1, title = "Album 2")
        )
        albumRepository.saveAlbums(albums)

        val countBefore = albumRepository.getAlbumCount()
        assertEquals(2, countBefore)

        // When - Clear cache
        albumRepository.clearAllAlbums()

        // Then - Database should be empty
        val countAfter = albumRepository.getAlbumCount()
        assertEquals(0, countAfter)

        val albumsAfter = albumRepository.getAllAlbums()
        assertTrue(albumsAfter.isEmpty())
    }

    @Test
    fun testGetAlbumCount() = runBlocking {
        // Given - Empty database
        albumRepository.clearAllAlbums()
        assertEquals(0, albumRepository.getAlbumCount())

        // When - Add albums
        val albums = listOf(
            Album(id = 1, userId = 1, title = "Album 1"),
            Album(id = 2, userId = 1, title = "Album 2"),
            Album(id = 3, userId = 2, title = "Album 3")
        )
        albumRepository.addAlbums(albums)

        // Then - Count should be updated
        assertEquals(3, albumRepository.getAlbumCount())
    }

    @Test
    fun testEmptyDatabase_returnsEmptyList() = runBlocking {
        // Given - Empty database
        albumRepository.clearAllAlbums()

        // When - Get all albums
        val albums = albumRepository.getAllAlbums()

        // Then - Should return empty list
        assertTrue(albums.isEmpty())
        assertEquals(0, albumRepository.getAlbumCount())
    }
}
