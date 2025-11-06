package dev.zaidaziz.demoxml.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.zaidaziz.demoxml.R
import dev.zaidaziz.shared.data.model.Album

class AlbumAdapter(private var albums: List<Album>) : RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder>() {

    class AlbumViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAlbumId: TextView = itemView.findViewById(R.id.tvAlbumId)
        val tvAlbumTitle: TextView = itemView.findViewById(R.id.tvAlbumTitle)
        val tvAlbumUserId: TextView = itemView.findViewById(R.id.tvAlbumUserId)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_album, parent, false)
        return AlbumViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlbumViewHolder, position: Int) {
        val album = albums[position]
        holder.tvAlbumId.text = "Album #${album.id}"
        holder.tvAlbumTitle.text = album.title
        holder.tvAlbumUserId.text = "User ID: ${album.userId}"
    }

    override fun getItemCount(): Int = albums.size

    fun updateData(newAlbums: List<Album>) {
        albums = newAlbums
        notifyDataSetChanged()
    }
}
