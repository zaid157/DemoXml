package dev.zaidaziz.demoxml.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.zaidaziz.demoxml.R
import dev.zaidaziz.demoxml.model.Todo

class TodoAdapter(private var todos: List<Todo>) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    class TodoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        val tvTodoId: TextView = itemView.findViewById(R.id.tvTodoId)
        val tvTodoTitle: TextView = itemView.findViewById(R.id.tvTodoTitle)
        val tvTodoUserId: TextView = itemView.findViewById(R.id.tvTodoUserId)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_todo, parent, false)
        return TodoViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = todos[position]
        holder.cbCompleted.isChecked = todo.completed
        holder.tvTodoId.text = "Todo #${todo.id}"
        holder.tvTodoTitle.text = todo.title
        holder.tvTodoUserId.text = "User ID: ${todo.userId}"
    }

    override fun getItemCount(): Int = todos.size

    fun updateData(newTodos: List<Todo>) {
        todos = newTodos
        notifyDataSetChanged()
    }
}
