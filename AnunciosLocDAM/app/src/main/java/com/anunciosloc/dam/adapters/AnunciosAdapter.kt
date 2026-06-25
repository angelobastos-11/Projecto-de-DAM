package com.anunciosloc.dam.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.anunciosloc.dam.R
import com.anunciosloc.dam.models.AnuncioItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnunciosAdapter(
    private val items: List<AnuncioItem>
) : RecyclerView.Adapter<AnunciosAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_anuncio, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
      //  holder.tvAutor.text = item.autorEmail.substringBefore("@")
        val nomeAutor = item.autorEmail.substringBefore("@")
        holder.tvAutor.text = capitalizarNome(nomeAutor)

        holder.tvData.text = formatarData(item.dataPublicacao)
        holder.tvConteudo.text = item.conteudo
        holder.tvLocal.text = item.localNome

        // Simular tipo com base no conteúdo (exemplo)
        val tipo = when {
            item.conteudo.contains("evento", ignoreCase = true) -> "EVENTOS"
            item.conteudo.contains("perdido", ignoreCase = true) -> "PERDIDOS E ACHADOS"
            else -> "AVISOS OFICIAIS"
        }
        holder.tvTipo.text = tipo
    }

    override fun getItemCount() = items.size

    private fun formatarData(dataStr: String): String {
        return try {
            val timestamp = dataStr.toLongOrNull()
            if (timestamp != null) {
                val date = Date(timestamp)
                SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(date)
            } else {
                dataStr
            }
        } catch (e: Exception) {
            dataStr
        }
    }

    private fun capitalizarNome(nome: String): String {
        if (nome.isBlank()) return nome
        return nome.split(" ").joinToString(" ") { palavra ->
            if (palavra.isNotEmpty()) {
                palavra.substring(0, 1).uppercase() + palavra.substring(1).lowercase()
            } else {
                palavra
            }
        }
    }

    class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val tvAutor: TextView = view.findViewById(R.id.tvAutor)

        val tvData: TextView = view.findViewById(R.id.tvData)
        val tvCargo: TextView = view.findViewById(R.id.tvCargo)
        val tvTipo: TextView = view.findViewById(R.id.tvTipo)
        val tvConteudo: TextView = view.findViewById(R.id.tvConteudo)
        val tvVisualizacoes: TextView = view.findViewById(R.id.tvVisualizacoes)
        val tvComentarios: TextView = view.findViewById(R.id.tvComentarios)
        val tvLocal: TextView = view.findViewById(R.id.tvLocal)
    }
}