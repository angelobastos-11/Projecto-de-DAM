package com.anunciosloc.dam.models

data class Coordenadas(val latitude: Double, val longitude: Double)

data class Local(
    val nome: String,
    val coordenadas: Coordenadas,
    val infraestruturaId: String,
    val wifiSsids: List<String> = emptyList()
)