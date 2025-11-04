package dev.zaidaziz.demoxml.database

import android.content.ContentValues
import android.content.Context
import dev.zaidaziz.demoxml.model.User

class UserDao(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertUsers(users: List<User>) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Clear existing data
            db.delete(DatabaseHelper.TABLE_USERS, null, null)

            // Insert new data
            for (user in users) {
                val values = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_ID, user.id)
                    put(DatabaseHelper.COLUMN_NAME, user.name)
                    put(DatabaseHelper.COLUMN_USERNAME, user.username)
                    put(DatabaseHelper.COLUMN_EMAIL, user.email)
                    put(DatabaseHelper.COLUMN_PHONE, user.phone)
                    put(DatabaseHelper.COLUMN_WEBSITE, user.website)
                }
                db.insert(DatabaseHelper.TABLE_USERS, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getAllUsers(): List<User> {
        val users = mutableListOf<User>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS,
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
                    val name = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME))
                    val username = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME))
                    val email = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL))
                    val phone = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PHONE))
                    val website = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WEBSITE))

                    users.add(User(id, name, username, email, phone, website))
                } while (it.moveToNext())
            }
        }
        db.close()
        return users
    }

    fun deleteAllUsers() {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_USERS, null, null)
        db.close()
    }
}
