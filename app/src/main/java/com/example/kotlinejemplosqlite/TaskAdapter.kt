package com.example.kotlinejemplosqlite

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlinejemplosqlite.databinding.ItemTaskBinding

// Aseguraos de que este import coincida con vuestro paquete

// Pasamos una lambda (onDeleteClick) para manejar el clic de borrar desde la Activity.
class TaskAdapter(
    private var tasks: MutableList<Task>,
    private val onDeleteClick: (Long) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    // Usamos ViewBinding en el ViewHolder para no usar findViewById nunca más
    inner class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        // Alumnos: Fijaos cómo inflamos el diseño usando el método estático del Binding
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        // Accedemos a las vistas directamente por su ID (tvTaskName, btnDelete)
        with(holder.binding) {
            tvTaskName.text = task.name
            cbIsDone.isChecked = task.isDone

            // Configurar el botón de borrar
            btnDelete.setOnClickListener {
                onDeleteClick(task.id)
            }
        }
    }

    override fun getItemCount() = tasks.size

    // Helper para actualizar la lista sin recargar todo brutalmente
    fun updateTasks(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }
}