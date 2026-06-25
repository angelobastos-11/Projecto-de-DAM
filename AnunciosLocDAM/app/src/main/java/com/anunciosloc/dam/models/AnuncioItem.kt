package com.anunciosloc.dam.models

import java.io.Serializable

data class AnuncioItem(
    val conteudo: String,
    val autorEmail: String,
    val localNome: String,
    val dataPublicacao: String,
    val pontosPremio: Int
) : Serializable