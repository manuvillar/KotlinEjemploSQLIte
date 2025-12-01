package com.example.kotlinejemplosqlite.adapter

import androidx.recyclerview.widget.RecyclerView
import com.example.kotlinejemplosqlite.Task
import com.example.kotlinejemplosqlite.databinding.ItemTaskBinding

// El ViewHolder es como una "tarjeta de memoria" que guarda las referencias
// a las vistas de CADA elemento de la lista. RecyclerView reutiliza estos ViewHolders
// para ahorrar memoria, en lugar de crear uno nuevo para cada ítem.
class TaskViewHolder(
    private val binding: ItemTaskBinding
) : RecyclerView.ViewHolder(binding.root) {

    // Esta función se encarga de "rellenar" las vistas con los datos de una tarea concreta.
    // Se llama cada vez que RecyclerView necesita mostrar un elemento en pantalla.
    fun bind(
        task: Task,
        onTaskClick: (Task) -> Unit,
        onDeleteClick: (Task) -> Unit
    ) {

        // Asignamos el título de la tarea al TextView
        binding.tvTaskName.text = task.name

        // Mostramos el estado de la tarea (completada o no)
        binding.cbIsDone.isChecked = task.isDone

        // Cuando hagáis clic en el CheckBox, llamamos a la función que nos pasaron.
        // Esto permite que el Adapter (o quien sea) decida qué hacer cuando se marque la tarea.
        binding.cbIsDone.setOnClickListener {
            // Creamos una copia de la tarea con el estado invertido
            val tareaActualizada = task.copy(isDone = binding.cbIsDone.isChecked)
            onTaskClick(tareaActualizada)
        }

        // Botón para eliminar la tarea
        binding.btnDelete.setOnClickListener {
            onDeleteClick(task)
        }

        // También podemos hacer que toda la fila sea clickable (opcional)
        binding.root.setOnClickListener {
            // Aquí podríais abrir una pantalla de detalle, por ejemplo
            onTaskClick(task)
        }
    }
}