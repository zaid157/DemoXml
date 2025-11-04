package dev.zaidaziz.demoxml.database

import android.content.ContentValues
import android.content.Context
import dev.zaidaziz.demoxml.model.Photo

class PhotoDao(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertPhotos(photos: List<Photo>) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Clear existing data
            db.delete(DatabaseHelper.TABLE_PHOTOS, null, null)

            // Insert new data (limit to first 100 for performance)
            val limitedPhotos = photos.take(100)
            for (photo in limitedPhotos) {
                val values = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_ID, photo.id)
                    put(DatabaseHelper.COLUMN_ALBUM_ID, photo.albumId)
                    put(DatabaseHelper.COLUMN_TITLE, photo.title)
                    put(DatabaseHelper.COLUMN_URL, photo.url)
                    put(DatabaseHelper.COLUMN_THUMBNAIL_URL, photo.thumbnailUrl)
                }
                db.insert(DatabaseHelper.TABLE_PHOTOS, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getAllPhotos(): List<Photo> {
        val photos = mutableListOf<Photo>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_PHOTOS,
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
                    val albumId = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ALBUM_ID))
                    val title = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE))
                    val url = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_URL))
                    val thumbnailUrl = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_THUMBNAIL_URL))

                    photos.add(Photo(id, albumId, title, url, thumbnailUrl))
                } while (it.moveToNext())
            }
        }
        db.close()
        return photos
    }

    fun deleteAllPhotos() {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_PHOTOS, null, null)
        db.close()
    }
}
