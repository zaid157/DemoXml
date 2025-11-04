package dev.zaidaziz.demoxml.database

import android.content.ContentValues
import android.content.Context
import dev.zaidaziz.demoxml.model.Todo

class TodoDao(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertTodos(todos: List<Todo>) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            // Clear existing data
            db.delete(DatabaseHelper.TABLE_TODOS, null, null)

            // Insert new data
            for (todo in todos) {
                val values = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_ID, todo.id)
                    put(DatabaseHelper.COLUMN_USER_ID, todo.userId)
                    put(DatabaseHelper.COLUMN_TITLE, todo.title)
                    put(DatabaseHelper.COLUMN_COMPLETED, if (todo.completed) 1 else 0)
                }
                db.insert(DatabaseHelper.TABLE_TODOS, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getAllTodos(): List<Todo> {
        val todos = mutableListOf<Todo>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_TODOS,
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
                    val completed = it.getInt(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COMPLETED)) == 1

                    todos.add(Todo(id, userId, title, completed))
                } while (it.moveToNext())
            }
        }
        db.close()
        return todos
    }

    fun deleteAllTodos() {
        val db = dbHelper.writableDatabase
        db.delete(DatabaseHelper.TABLE_TODOS, null, null)
        db.close()
    }
}
