package com.example.kotlinejemplosqlite

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kotlinejemplosqlite.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // Alumnos: lateinit nos permite declarar la variable sin inicializarla al momento.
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
        // Alumnos: Pasamos la función lambda para borrar. Cuando el adapter detecte un clic,
        // ejecutará este código aquí en la Activity.
        adapter = TaskAdapter(mutableListOf()) { idToDelete ->
            deleteTask(idToDelete)
        }
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun addTask() {
        val taskName = binding.etTaskName.text.toString()

        if (taskName.isNotEmpty()) {
            // Insertamos en BD
            dbHelper.insertTask(taskName)

            // Limpiamos el campo de texto
            binding.etTaskName.text.clear()

            // Recargamos la lista
            loadTasks()
        }
    }

    private fun deleteTask(id: Long) {
        // Borramos de BD
        dbHelper.deleteTask(id)
        // Recargamos la lista
        loadTasks()
    }

    private fun loadTasks() {
        // Pedimos todos los datos al helper y actualizamos el adaptador
        val tasks = dbHelper.getAllTasks()
        adapter.updateTasks(tasks)
    }

    override fun onDestroy() {
        // Alumnos: ¡Muy importante! Cerrad siempre la conexión al salir para no dejar fugas de memoria.
        dbHelper.close()
        super.onDestroy()
    }
}