package com.anunciosloc.dam.models

import java.io.Serializable

data class LocalItem(
    val nome: String,
    val descricao: String,
    val capacidade: String? = null,
    val wifiSsids: List<String> = emptyList()
) : Serializable