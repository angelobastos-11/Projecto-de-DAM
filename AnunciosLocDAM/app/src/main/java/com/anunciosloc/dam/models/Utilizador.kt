package com.anunciosloc.dam.models



data class Utilizador(
    val email: String,
    val saldo: Int = 0,
    val senhaHash: String = ""
)