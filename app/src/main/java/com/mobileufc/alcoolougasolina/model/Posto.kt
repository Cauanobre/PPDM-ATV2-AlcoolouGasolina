package com.mobileufc.alcoolougasolina.model

data class Posto(
    val id: String = java.util.UUID.randomUUID().toString(),
    val nome:String,
    val precoAlcool: Double,
    val precoGasolina: Double,
    val coordenadas: Coordenadas,
    val dataCadastro: String = ""
)