package com.example.kotlinejemplosqlite

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kotlinejemplosqlite.SQLiteOpenHelper.TodoDbHelper
import com.example.kotlinejemplosqlite.adapter.TaskAdapter
import com.example.kotlinejemplosqlite.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // lateinit nos permite declarar la variable sin inicializarla al momento.
    // Prometemos a Kotlin que la inicializaremos en el onCreate.
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: TodoDbHelper
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Configuración de ViewBinding
        // Inflamos la vista y la convertimos en objetos Kotlin
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. Inicializamos la Base de Datos
        dbHelper = TodoDbHelper(this)

        // 3. Configuramos el RecyclerView
        setupRecyclerView()

        // 4. Cargar datos iniciales
        loadTasks()

        // 5. Configurar listener del botón añadir
        binding.btnAdd.setOnClickListener {
            addTask()
        }
    }

    private fun setupRecyclerView() {
        // Creamos el adapter con dos funciones lambda:
        // - onTaskClick: se ejecuta cuando se marca/desmarca el checkbox o se pulsa la fila
        // - onDeleteClick: se ejecuta cuando se pulsa el botón eliminar
        adapter = TaskAdapter(
            taskList = mutableListOf(),
            onTaskClick = { task ->
                // Actualizamos la tarea en la base de datos
                updateTask(task)
            },
            onDeleteClick = { task ->
                // Eliminamos la tarea
                deleteTask(task.id)
            }
        )

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun addTask() {
        val taskName = binding.etTaskName.text.toString()

        if (taskName.isNotEmpty()) {
            // Insertamos en BD
            val newId = dbHelper.insertTask(taskName)

            if (newId != -1L) {
                Toast.makeText(this, "Tarea añadida", Toast.LENGTH_SHORT).show()

                // Limpiamos el campo de texto
                binding.etTaskName.text.clear()

                // Recargamos la lista
                loadTasks()
            } else {
                Toast.makeText(this, "Error al añadir", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Escribe una tarea", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTask(task: Task) {
        // Actualizamos la tarea en la base de datos
        val rowsUpdated = dbHelper.updateTask(task)

        if (rowsUpdated > 0) {
            Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show()
            loadTasks()
        }
    }

    private fun deleteTask(id: Long) {
        // Borramos de BD
        val rowsDeleted = dbHelper.deleteTask(id)

        if (rowsDeleted > 0) {
            Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show()
            // Recargamos la lista
            loadTasks()
        } else {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadTasks() {
        // Pedimos todos los datos al helper y actualizamos el adaptador
        val tasks = dbHelper.getAllTasks()
        adapter.updateTasks(tasks)
    }

    override fun onDestroy() {
        // ¡Muy importante! Cerrad siempre la conexión al salir para no dejar fugas de memoria.
        dbHelper.close()
        super.onDestroy()
    }
}