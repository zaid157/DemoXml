package dev.zaidaziz.demoxml.database

import android.content.ContentValues
import android.content.Context
import dev.zaidaziz.demoxml.model.Comment

class CommentDao(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertComments(comments: List<Comment>) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Clear existing data
            db.delete(DatabaseHelper.TABLE_COMMENTS, null, null)

            // Insert new data (limit to 200 for performance)
            val limitedComments = comments.take(200)
            for (comment in limitedComments) {
                val values = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_ID, comment.id)
                    put(DatabaseHelper.COLUMN_POST_ID, comment.postId)
                    put(DatabaseHelper.COLUMN_NAME, comment.name)
                    put(DatabaseHelper.COLUMN_EMAIL, comment.email)
                    put(DatabaseHelper.COLUMN_BODY, comment.body)
                }
                db.insert(DatabaseHelper.TABLE_COMMENTS, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getAllComments(): List<Comment> {
        val comments = mutableListOf<Comment>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_COMMENTS,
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
                    val postId = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_ID))
                    val name = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME))
                    val email = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL))
                    val body = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BODY))

                    comments.add(Comment(id, postId, name, email, body))
                } while (it.moveToNext())
            }
        }
        db.close()
        return comments
    }

    fun deleteAllComments() {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_COMMENTS, null, null)
        db.close()
    }
}
