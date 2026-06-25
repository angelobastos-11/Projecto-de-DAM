package com.anunciosloc.dam.models

data class InfraestruturaInfo(
    val id: String,
    val nome: String,
    val coordenadas: Coordenadas,
    val capacidade: Int,
    val conexoesAtuais: Int,
    val premioEntrega: Int,
    val totalAnuncios: Int,
    val totalEntregas: Int
)