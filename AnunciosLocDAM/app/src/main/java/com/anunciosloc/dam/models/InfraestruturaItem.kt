package com.anunciosloc.dam.models

import java.io.Serializable

data class InfraestruturaItem(
    val id: String,
    val nome: String,
    val capacidade: Int,
    val conexoesAtuais: Int,
    val totalAnuncios: Int,
    val fotoResId: Int,
    val premioEntrega: Int,
    var conectado: Boolean = false
) : Serializable