package dev.zaidaziz.demoxml.database

import android.content.ContentValues
import android.content.Context
import dev.zaidaziz.shared.data.model.Album

class AlbumDao(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertAlbums(albums: List<Album>) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Clear existing data
            db.delete(DatabaseHelper.TABLE_ALBUMS, null, null)

            // Insert new data
            for (album in albums) {
                val values = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_ID, album.id)
                    put(DatabaseHelper.COLUMN_USER_ID, album.userId)
                    put(DatabaseHelper.COLUMN_TITLE, album.title)
                }
                db.insert(DatabaseHelper.TABLE_ALBUMS, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getAllAlbums(): List<Album> {
        val albums = mutableListOf<Album>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_ALBUMS,
            null,
            null,
            null,
            null,
            null,
            "${DatabaseHelper.COLUMN_ID} ASC"
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val id = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                    val userId = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID))
                    val title = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE))

                    albums.add(Album(id, userId, title))
                } while (it.moveToNext())
            }
        }
        db.close()
        return albums
    }

    fun deleteAllAlbums() {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_ALBUMS, null, null)
        db.close()
    }
}
