package com.anunciosloc.dam.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.R
import com.anunciosloc.dam.models.TransacaoItem

class TransacoesAdapter(
    private val items: List<TransacaoItem>
) : RecyclerView.Adapter<TransacoesAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transacao, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvTitulo.text = item.titulo
        holder.tvDescricao.text = item.descricao

        val sinal = if (item.pontos > 0) "+" else ""
        holder.tvPontos.text = "$sinal${item.pontos} pts"
        holder.tvPontos.setTextColor(if (item.pontos > 0) android.graphics.Color.parseColor("#4CAF50") else android.graphics.Color.parseColor("#FF4444"))
    }

    override fun getItemCount() = items.size

    class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.tvTitulo)
        val tvDescricao: TextView = view.findViewById(R.id.tvDescricao)
        val tvPontos: TextView = view.findViewById(R.id.tvPontos)
    }
}