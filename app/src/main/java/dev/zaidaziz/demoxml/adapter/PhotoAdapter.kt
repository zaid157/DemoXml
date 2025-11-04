package dev.zaidaziz.demoxml.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.zaidaziz.demoxml.R
import dev.zaidaziz.demoxml.model.Photo

class PhotoAdapter(private var photos: List<Photo>) : RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPhotoId: TextView = itemView.findViewById(R.id.tvPhotoId)
        val tvPhotoTitle: TextView = itemView.findViewById(R.id.tvPhotoTitle)
        val tvAlbumId: TextView = itemView.findViewById(R.id.tvAlbumId)
        val tvPhotoUrl: TextView = itemView.findViewById(R.id.tvPhotoUrl)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_photo, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val photo = photos[position]
        holder.tvPhotoId.text = "Photo #${photo.id}"
        holder.tvPhotoTitle.text = photo.title
        holder.tvAlbumId.text = "Album ID: ${photo.albumId}"
        holder.tvPhotoUrl.text = photo.url
    }

    override fun getItemCount(): Int = photos.size

    fun updateData(newPhotos: List<Photo>) {
        photos = newPhotos
        notifyDataSetChanged()
    }
}
