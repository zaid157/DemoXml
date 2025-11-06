package dev.zaidaziz.shared.data.repository

import dev.zaidaziz.shared.data.db.Database
import dev.zaidaziz.shared.data.model.Album

class AlbumRepository(private val database: Database) {

    /**
     * Save albums to database (replaces all existing albums).
     * Use this when you want to refresh the cache completely.
     */
    fun saveAlbums(albums: List<Album>) {
        database.albumQueries.transaction {

            // Insert new albums
            albums.forEach { album ->
                database.albumQueries.insertAlbums(
                    id = album.id.toLong(),
                    user_id = album.userId.toLong(),
                    title = album.title
                )
            }
        }
    }

    /**
     * Add albums to database (appends to existing albums).
     * Uses upsert logic - if album ID exists, it will be updated; otherwise inserted.
     * Use this when you want to add new data without losing existing data.
     */
    fun addAlbums(albums: List<Album>) {
        database.albumQueries.transaction {
            albums.forEach { album ->
                database.albumQueries.upsertAlbum(
                    id = album.id.toLong(),
                    user_id = album.userId.toLong(),
                    title = album.title
                )
            }
        }
    }

    /**
     * Get all albums from the database, ordered by ID ascending.
     */
    fun getAllAlbums(): List<Album> {
        return database.albumQueries.getAllAlbums().executeAsList().map { albumEntity ->
            Album(
                id = albumEntity.id.toInt(),
                userId = albumEntity.user_id?.toInt() ?: 0,
                title = albumEntity.title
            )
        }
    }

    /**
     * Get the count of albums in the database.
     */
    fun getAlbumCount(): Long {
        return database.albumQueries.getAlbumCount().executeAsOne()
    }

    /**
     * Clear all albums from the database.
     */
    fun clearAllAlbums() {
        database.albumQueries.deleteAllAlbums()
    }

    /**
     * @deprecated Use saveAlbums() instead for clarity
     */
    @Deprecated("Use saveAlbums() for replacing or addAlbums() for appending", ReplaceWith("saveAlbums(albums)"))
    fun insertAlbums(albums: List<Album>) = saveAlbums(albums)

    /**
     * @deprecated Use clearAllAlbums() instead for clarity
     */
    @Deprecated("Use clearAllAlbums() instead", ReplaceWith("clearAllAlbums()"))
    fun deleteAllAlbums() = clearAllAlbums()
}
