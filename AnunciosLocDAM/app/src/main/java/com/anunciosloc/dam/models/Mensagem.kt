package com.anunciosloc.dam.models



import java.util.Date

data class Mensagem(
    val id: String = "",
    val conteudo: String,
    val autorEmail: String,
    val localNome: String,
    val dataPublicacao: Date,
    val pontosPremio: Int = 0
)