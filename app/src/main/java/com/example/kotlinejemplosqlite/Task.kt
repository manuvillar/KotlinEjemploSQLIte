package com.example.kotlinejemplosqlite

import android.provider.BaseColumns

// Esta clase es simple, solo datos (POJO/Data Class).
// Representa una fila de vuestra tabla.
data class Task(
    val id: Long = -1,
    val name: String,
    val isDone: Boolean = false
)

// El "Contrato" es un acuerdo para no equivocarnos al escribir nombres.
// Si cambiáis el nombre de la tabla aquí, se cambia en toda la app automáticamente.
object TaskContract {
    // Definimos la tabla 'tasks'
    object TaskEntry : BaseColumns { // BaseColumns nos regala la constante _ID
        const val TABLE_NAME = "tasks"
        const val COLUMN_NAME_TITLE = "title"
        const val COLUMN_NAME_DONE = "is_done"
    }
}