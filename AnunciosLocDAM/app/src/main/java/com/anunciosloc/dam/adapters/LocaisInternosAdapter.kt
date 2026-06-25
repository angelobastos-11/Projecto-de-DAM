package com.anunciosloc.dam.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.R
import com.anunciosloc.dam.models.LocalItem

class LocaisInternosAdapter(
    private val items: List<LocalItem>,
    private val onPublicarClick: (LocalItem) -> Unit
) : RecyclerView.Adapter<LocaisInternosAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_local_interno, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvNome.text = item.nome
        holder.tvDescricao.text = item.descricao
        holder.btnPublicar.setOnClickListener { onPublicarClick(item) }
    }

    override fun getItemCount() = items.size

    class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val tvNome: TextView = view.findViewById(R.id.tvNomeLocal)
        val tvDescricao: TextView = view.findViewById(R.id.tvDescricaoLocal)
        val btnPublicar: Button = view.findViewById(R.id.btnPublicar)
    }
}