package com.anunciosloc.dam.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.R
import com.anunciosloc.dam.models.InfraestruturaItem

class InfraestruturasAdapter(
    private val items: MutableList<InfraestruturaItem>,
    private val onConnectClick: (InfraestruturaItem) -> Unit,
    private val onDisconnectClick: (InfraestruturaItem) -> Unit,
    private val onItemClick: (InfraestruturaItem) -> Unit
) : RecyclerView.Adapter<InfraestruturasAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_infraestrutura, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvNome.text = item.nome
        holder.tvCapacidade.text = "Conexões: ${item.conexoesAtuais}/${item.capacidade}"
        holder.tvAnuncios.text = "Anúncios: ${item.totalAnuncios}"
        holder.ivFoto.setImageResource(item.fotoResId)

        holder.btnConectar.text = if (item.conectado) "Desconectar" else "Conectar"
        holder.btnConectar.setOnClickListener {
            if (item.conectado) onDisconnectClick(item) else onConnectClick(item)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount() = items.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoto: ImageView = view.findViewById(R.id.ivFoto)
        val tvNome: TextView = view.findViewById(R.id.tvNome)
        val tvCapacidade: TextView = view.findViewById(R.id.tvCapacidade)
        val tvAnuncios: TextView = view.findViewById(R.id.tvAnuncios)
        val btnConectar: com.google.android.material.button.MaterialButton = view.findViewById(R.id.btnConectar)
    }
}