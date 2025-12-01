package com.example.kotlinejemplosqlite.SQLiteOpenHelper

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import com.example.kotlinejemplosqlite.Task
import com.example.kotlinejemplosqlite.TaskContract

// Esta clase es el "cerebro" que gestiona la conexión con SQLite.
// Heredamos de SQLiteOpenHelper para que Android nos ayude con la creación y versiones.
class TodoDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        const val DATABASE_NAME = "TodoList.db"
        const val DATABASE_VERSION = 1

        // Cuidado con los espacios en estos Strings de SQL.
        // Es muy fácil romper la sentencia si olvidáis un espacio entre palabras.
        private const val SQL_CREATE_ENTRIES =
            "CREATE TABLE ${TaskContract.TaskEntry.TABLE_NAME} (" +
                    "${BaseColumns._ID} INTEGER PRIMARY KEY," +
                    "${TaskContract.TaskEntry.COLUMN_NAME_TITLE} TEXT," +
                    "${TaskContract.TaskEntry.COLUMN_NAME_DONE} INTEGER)"

        private const val SQL_DELETE_ENTRIES =
            "DROP TABLE IF EXISTS ${TaskContract.TaskEntry.TABLE_NAME}"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Se ejecuta solo la primera vez que la app se instala y abre la BD
        db.execSQL(SQL_CREATE_ENTRIES)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Si cambiamos la versión de la BD, aquí definimos qué hacer.
        // Por simplicidad, borramos todo y empezamos de cero (¡Ojo, esto borra datos de usuario!).
        db.execSQL(SQL_DELETE_ENTRIES)
        onCreate(db)
    }

    // --- MÉTODOS CRUD (Create, Read, Update, Delete) PARA HACERLO FÁCIL ---

    // Inserta una nueva tarea y devuelve su ID
    fun insertTask(taskName: String): Long {
        // Obtenemos la base de datos en modo escritura
        val db = this.writableDatabase

        // ContentValues es como un Map/Diccionario para pasar datos a SQL
        val values = ContentValues().apply {
            put(TaskContract.TaskEntry.COLUMN_NAME_TITLE, taskName)
            put(TaskContract.TaskEntry.COLUMN_NAME_DONE, 0) // 0 = false en SQLite
        }

        // insert devuelve el ID de la nueva fila o -1 si hubo error
        return db.insert(TaskContract.TaskEntry.TABLE_NAME, null, values)
    }

    // Obtiene todas las tareas de la base de datos
    fun getAllTasks(): MutableList<Task> {
        val tasks = mutableListOf<Task>()
        val db = this.readableDatabase

        // rawQuery nos permite escribir SQL directo. Es peligroso si no tenéis cuidado,
        // pero muy potente para aprender.
        val cursor = db.rawQuery("SELECT * FROM ${TaskContract.TaskEntry.TABLE_NAME}", null)

        // El cursor es como un dedo señalando filas. Empezamos antes de la primera.
        // moveToNext() mueve el dedo a la siguiente fila. Si devuelve false, se acabó.
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(BaseColumns._ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(TaskContract.TaskEntry.COLUMN_NAME_TITLE))
            val doneInt = cursor.getInt(cursor.getColumnIndexOrThrow(TaskContract.TaskEntry.COLUMN_NAME_DONE))
            tasks.add(Task(id, name, doneInt == 1))
        }

        // ¡Siempre cerrad el cursor para liberar memoria!
        cursor.close()
        return tasks
    }

    // Elimina una tarea por su ID
    fun deleteTask(id: Long): Int {
        val db = this.writableDatabase

        // whereClause: "id = ?"
        // whereArgs: arrayOf(id) -> Evita SQL Injection sustituyendo la ? por el valor
        return db.delete(
            TaskContract.TaskEntry.TABLE_NAME,
            "${BaseColumns._ID} = ?",
            arrayOf(id.toString())
        )
    }

    // Actualiza el estado de una tarea (completada o no)
    fun updateTask(task: Task): Int {
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(TaskContract.TaskEntry.COLUMN_NAME_TITLE, task.name)
            put(TaskContract.TaskEntry.COLUMN_NAME_DONE, if (task.isDone) 1 else 0)
        }

        return db.update(
            TaskContract.TaskEntry.TABLE_NAME,
            values,
            "${BaseColumns._ID} = ?",
            arrayOf(task.id.toString())
        )
    }
}