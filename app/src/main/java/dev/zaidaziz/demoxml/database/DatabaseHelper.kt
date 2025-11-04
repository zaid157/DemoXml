package dev.zaidaziz.demoxml.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "app_data.db"
        private const val DATABASE_VERSION = 2

        // Common columns
        const val COLUMN_ID = "id"
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_BODY = "body"

        // Posts table
        const val TABLE_POSTS = "posts"

        // Users table
        const val TABLE_USERS = "users"
        const val COLUMN_NAME = "name"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PHONE = "phone"
        const val COLUMN_WEBSITE = "website"

        // Photos table
        const val TABLE_PHOTOS = "photos"
        const val COLUMN_ALBUM_ID = "album_id"
        const val COLUMN_URL = "url"
        const val COLUMN_THUMBNAIL_URL = "thumbnail_url"

        // Comments table
        const val TABLE_COMMENTS = "comments"
        const val COLUMN_POST_ID = "post_id"
        // COLUMN_NAME, COLUMN_EMAIL, COLUMN_BODY reused

        // Albums table
        const val TABLE_ALBUMS = "albums"
        // COLUMN_ID, COLUMN_USER_ID, COLUMN_TITLE reused

        // Todos table
        const val TABLE_TODOS = "todos"
        const val COLUMN_COMPLETED = "completed"
        // COLUMN_ID, COLUMN_USER_ID, COLUMN_TITLE reused
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Create Posts table
        val createPostsTable = """
            CREATE TABLE $TABLE_POSTS (
                $COLUMN_ID INTEGER PRIMARY KEY,
                $COLUMN_USER_ID INTEGER,
                $COLUMN_TITLE TEXT,
                $COLUMN_BODY TEXT
            )
        """.trimIndent()
        db.execSQL(createPostsTable)

        // Create Users table
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_ID INTEGER PRIMARY KEY,
                $COLUMN_NAME TEXT,
                $COLUMN_USERNAME TEXT,
                $COLUMN_EMAIL TEXT,
                $COLUMN_PHONE TEXT,
                $COLUMN_WEBSITE TEXT
            )
        """.trimIndent()
        db.execSQL(createUsersTable)

        // Create Photos table
        val createPhotosTable = """
            CREATE TABLE $TABLE_PHOTOS (
                $COLUMN_ID INTEGER PRIMARY KEY,
                $COLUMN_ALBUM_ID INTEGER,
                $COLUMN_TITLE TEXT,
                $COLUMN_URL TEXT,
                $COLUMN_THUMBNAIL_URL TEXT
            )
        """.trimIndent()
        db.execSQL(createPhotosTable)

        // Create Comments table
        val createCommentsTable = """
            CREATE TABLE $TABLE_COMMENTS (
                $COLUMN_ID INTEGER PRIMARY KEY,
                $COLUMN_POST_ID INTEGER,
                $COLUMN_NAME TEXT,
                $COLUMN_EMAIL TEXT,
                $COLUMN_BODY TEXT
            )
        """.trimIndent()
        db.execSQL(createCommentsTable)

        // Create Albums table
        val createAlbumsTable = """
            CREATE TABLE $TABLE_ALBUMS (
                $COLUMN_ID INTEGER PRIMARY KEY,
                $COLUMN_USER_ID INTEGER,
                $COLUMN_TITLE TEXT
            )
        """.trimIndent()
        db.execSQL(createAlbumsTable)

        // Create Todos table
        val createTodosTable = """
            CREATE TABLE $TABLE_TODOS (
                $COLUMN_ID INTEGER PRIMARY KEY,
                $COLUMN_USER_ID INTEGER,
                $COLUMN_TITLE TEXT,
                $COLUMN_COMPLETED INTEGER
            )
        """.trimIndent()
        db.execSQL(createTodosTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_POSTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PHOTOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_COMMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ALBUMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TODOS")
        onCreate(db)
    }
}
