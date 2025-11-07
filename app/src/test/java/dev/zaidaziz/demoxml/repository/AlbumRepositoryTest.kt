package dev.zaidaziz.demoxml.repository

import app.cash.sqldelight.Query
import dev.zaidaziz.demoxml.Albums
import dev.zaidaziz.demoxml.AppDatabaseQueries
import dev.zaidaziz.demoxml.BaseKoinTest
import dev.zaidaziz.shared.data.db.Database
import dev.zaidaziz.shared.data.model.Album
import dev.zaidaziz.shared.data.repository.AlbumRepository
import org.junit.Before
import org.junit.Test
import org.koin.test.inject
import org.mockito.kotlin.*
import kotlin.test.assertEquals

/**
 * Unit tests for AlbumRepository.
 * Tests all repository methods with mocked database interactions.
 */
class AlbumRepositoryTest : BaseKoinTest() {

    private val mockDatabase: Database by inject()
    private lateinit var repository: AlbumRepository
    private lateinit var mockQueries: AppDatabaseQueries

    @Before
    override fun setup() {
        super.setup()
        mockQueries = mock()
        whenever(mockDatabase.albumQueries).thenReturn(mockQueries)
        repository = AlbumRepository(mockDatabase)
    }

    @Test
    fun `test saveAlbums calls transaction`() {
        // Given
        val albums = listOf(
            Album(id = 1, userId = 1, title = "Album 1"),
            Album(id = 2, userId = 1, title = "Album 2")
        )

        // Mock the transaction to do nothing (we'll test actual behavior in integration tests)
        doNothing().whenever(mockQueries).transaction(any(), any())

        // When
        repository.saveAlbums(albums)

        // Then - Just verify transaction was called
        verify(mockQueries).transaction(any(), any())
    }

    @Test
    fun `test addAlbums calls transaction`() {
        // Given
        val albums = listOf(
            Album(id = 1, userId = 1, title = "Album 1"),
            Album(id = 2, userId = 1, title = "Album 2")
        )

        // Mock the transaction to do nothing
        doNothing().whenever(mockQueries).transaction(any(), any())

        // When
        repository.addAlbums(albums)

        // Then - Just verify transaction was called
        verify(mockQueries).transaction(any(), any())
    }

    @Test
    fun `test getAllAlbums returns mapped albums`() {
        // Given
        val albumEntities = listOf(
            Albums(id = 1, user_id = 1, title = "Album 1"),
            Albums(id = 2, user_id = 1, title = "Album 2")
        )

        val mockQuery = mock<Query<Albums>>()
        whenever(mockQuery.executeAsList()).thenReturn(albumEntities)
        whenever(mockQueries.getAllAlbums()).thenReturn(mockQuery)

        // When
        val result = repository.getAllAlbums()

        // Then
        assertEquals(2, result.size)
        assertEquals(1, result[0].id)
        assertEquals("Album 1", result[0].title)
        assertEquals(2, result[1].id)
        assertEquals("Album 2", result[1].title)
        verify(mockQueries).getAllAlbums()
    }

    @Test
    fun `test getAllAlbums returns empty list when no albums`() {
        // Given
        val mockQuery = mock<Query<Albums>>()
        whenever(mockQuery.executeAsList()).thenReturn(emptyList())
        whenever(mockQueries.getAllAlbums()).thenReturn(mockQuery)

        // When
        val result = repository.getAllAlbums()

        // Then
        assertEquals(0, result.size)
        verify(mockQueries).getAllAlbums()
    }

    @Test
    fun `test getAlbumCount returns correct count`() {
        // Given
        val expectedCount = 5L
        val mockQuery = mock<Query<Long>>()
        whenever(mockQuery.executeAsOne()).thenReturn(expectedCount)
        whenever(mockQueries.getAlbumCount()).thenReturn(mockQuery)

        // When
        val result = repository.getAlbumCount()

        // Then
        assertEquals(expectedCount, result)
        verify(mockQueries).getAlbumCount()
    }

    @Test
    fun `test clearAllAlbums deletes all albums`() {
        // When
        repository.clearAllAlbums()

        // Then
        verify(mockQueries).deleteAllAlbums()
    }

    @Test
    fun `test getAllAlbums handles null userId`() {
        // Given
        val albumEntities = listOf(
            Albums(id = 1, user_id = null, title = "Album 1")
        )

        val mockQuery = mock<Query<Albums>>()
        whenever(mockQuery.executeAsList()).thenReturn(albumEntities)
        whenever(mockQueries.getAllAlbums()).thenReturn(mockQuery)

        // When
        val result = repository.getAllAlbums()

        // Then
        assertEquals(1, result.size)
        assertEquals(0, result[0].userId) // Should default to 0
        assertEquals("Album 1", result[0].title)
    }
}
