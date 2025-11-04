package dev.zaidaziz.demoxml.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.zaidaziz.demoxml.R
import dev.zaidaziz.demoxml.model.Comment

class CommentAdapter(private var comments: List<Comment>) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCommentId: TextView = itemView.findViewById(R.id.tvCommentId)
        val tvCommentName: TextView = itemView.findViewById(R.id.tvCommentName)
        val tvCommentEmail: TextView = itemView.findViewById(R.id.tvCommentEmail)
        val tvCommentBody: TextView = itemView.findViewById(R.id.tvCommentBody)
        val tvPostId: TextView = itemView.findViewById(R.id.tvPostId)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]
        holder.tvCommentId.text = "Comment #${comment.id}"
        holder.tvCommentName.text = comment.name
        holder.tvCommentEmail.text = comment.email
        holder.tvCommentBody.text = comment.body
        holder.tvPostId.text = "Post ID: ${comment.postId}"
    }

    override fun getItemCount(): Int = comments.size

    fun updateData(newComments: List<Comment>) {
        comments = newComments
        notifyDataSetChanged()
    }
}
