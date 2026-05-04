package com.mobileufc.alcoolougasolina.model

import java.util.UUID

data class Posto(
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val precoAlcool: Double,
    val precoGasolina: Double,
    val coordenadas: Coordenadas?,
    val dataCadastro: String = ""
)