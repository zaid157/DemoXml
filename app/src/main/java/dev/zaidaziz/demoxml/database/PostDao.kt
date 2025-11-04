package dev.zaidaziz.demoxml.database

import android.content.ContentValues
import android.content.Context
import dev.zaidaziz.demoxml.model.Post

class PostDao(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertPosts(posts: List<Post>) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Clear existing data
            db.delete(DatabaseHelper.TABLE_POSTS, null, null)

            // Insert new data
            for (post in posts) {
                val values = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_ID, post.id)
                    put(DatabaseHelper.COLUMN_USER_ID, post.userId)
                    put(DatabaseHelper.COLUMN_TITLE, post.title)
                    put(DatabaseHelper.COLUMN_BODY, post.body)
                }
                db.insert(DatabaseHelper.TABLE_POSTS, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getAllPosts(): List<Post> {
        val posts = mutableListOf<Post>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_POSTS,
            null,
            null,
            null,
            null,
            null,
            "${DatabaseHelper.COLUMN_ID} DESC"
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val id = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID))
                    val userId = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID))
                    val title = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE))
                    val body = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BODY))

                    posts.add(Post(id, userId, title, body))
                } while (it.moveToNext())
            }
        }
        db.close()
        return posts
    }

    fun deleteAllPosts() {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_POSTS, null, null)
        db.close()
    }
}
