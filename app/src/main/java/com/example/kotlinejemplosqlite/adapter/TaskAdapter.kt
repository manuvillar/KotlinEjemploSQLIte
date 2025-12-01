package com.example.kotlinejemplosqlite.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlinejemplosqlite.Task
import com.example.kotlinejemplosqlite.databinding.ItemTaskBinding

// El Adapter es el "puente" entre los datos (la lista de tareas)
// y el RecyclerView (la lista visual en pantalla).
// Es responsable de crear los ViewHolders y decirles qué datos mostrar.
class TaskAdapter(
    private var taskList: MutableList<Task>,
    private val onTaskClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskViewHolder>() {

    // Esta función se llama cuando RecyclerView necesita crear un nuevo ViewHolder.
    // Esto ocurre solo cuando no hay ViewHolders reciclables disponibles.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        // Inflamos el layout del ítem usando ViewBinding
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        // Devolvemos un nuevo ViewHolder con ese binding
        return TaskViewHolder(binding)
    }

    // Esta función se llama cada vez que RecyclerView quiere mostrar un elemento.
    // Aquí le decimos al ViewHolder qué tarea debe mostrar en la posición indicada.
    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val tarea = taskList[position]
        holder.bind(tarea, onTaskClick, onDeleteClick)
    }

    // RecyclerView necesita saber cuántos elementos tiene la lista
    // para calcular cuánto espacio necesita y cuándo hacer scroll.
    override fun getItemCount(): Int = taskList.size

    // Esta función permite actualizar la lista completa del Adapter.
    // Es útil cuando recargáis los datos desde la base de datos.
    fun updateTasks(newTaskList: MutableList<Task>) {
        taskList = newTaskList
        // notifyDataSetChanged() le dice al RecyclerView que recargue TODO
        notifyDataSetChanged()
    }

    // (Opcional) Si queréis añadir una sola tarea sin recargar toda la lista:
    fun addTask(task: Task) {
        taskList.add(task)
        notifyItemInserted(taskList.size - 1) // Solo actualiza el último elemento
    }

    // (Opcional) Para eliminar una tarea específica:
    fun removeTask(task: Task) {
        val index = taskList.indexOf(task)
        if (index != -1) {
            taskList.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}