package com.faris.tasapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.faris.tasapplication.databinding.ItemFavoriteBinding

class FavoriteAdapter(private val onDeleteClick: (String) -> Unit) :
    ListAdapter<WisataFavorit, FavoriteAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFavoriteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemFavoriteBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: WisataFavorit) {
            binding.tvNama.text = item.nama
            binding.tvKategori.text = "Kategori: ${item.kategori} (${item.sumber})"
            binding.tvAlamat.text = item.alamat
            binding.btnHapus.setOnClickListener { onDeleteClick(item.id) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<WisataFavorit>() {
        override fun areItemsTheSame(oldItem: WisataFavorit, newItem: WisataFavorit): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: WisataFavorit, newItem: WisataFavorit): Boolean =
            oldItem == newItem
    }
}