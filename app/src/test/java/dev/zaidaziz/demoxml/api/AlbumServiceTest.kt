package dev.zaidaziz.demoxml.api

import dev.zaidaziz.demoxml.BaseKoinTest
import dev.zaidaziz.shared.data.model.Album
import dev.zaidaziz.shared.data.network.AlbumService
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.koin.test.inject
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

/**
 * Unit tests for AlbumService.
 * Tests API calls with mocked responses.
 */
class AlbumServiceTest : BaseKoinTest() {

    private val albumService: AlbumService by inject()

    @Test
    fun `test getAllAlbums returns mocked data`() = runBlocking {
        // Given
        val expectedAlbums = listOf(
            Album(id = 1, userId = 1, title = "Test Album 1"),
            Album(id = 2, userId = 1, title = "Test Album 2")
        )

        whenever(albumService.getAllAlbums()).thenReturn(expectedAlbums)

        // When
        val result = albumService.getAllAlbums()

        // Then
        assertEquals(2, result.size)
        assertEquals("Test Album 1", result[0].title)
        assertEquals("Test Album 2", result[1].title)
    }

    @Test
    fun `test getAllAlbums returns empty list when no data`() = runBlocking {
        // Given
        whenever(albumService.getAllAlbums()).thenReturn(emptyList())

        // When
        val result = albumService.getAllAlbums()

        // Then
        assertEquals(0, result.size)
    }
}
