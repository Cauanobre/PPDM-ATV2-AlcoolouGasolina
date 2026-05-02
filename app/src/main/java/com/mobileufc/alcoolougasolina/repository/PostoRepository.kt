package com.mobileufc.alcoolougasolina.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mobileufc.alcoolougasolina.model.Posto

class PostoRepository(context: Context) {
    private val sharedPreferences = context.getSharedPreferences("postos_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun salvarPosto(posto: Posto): Boolean {
        val postos = listarPostos().toMutableList()

        // Verifica se o id já existe na lista (edição, no caso)
        val index = postos.indexOfFirst { it.id == posto.id }

        if (index != -1) {
            postos[index] = posto
        } else {
            // Se for um posto novo, verificamos se o limite de 10 foi alcançado
            if (postos.size >= 10) {
                return false // Se não salvou
            }
            postos.add(posto)
        }

        atualizarLista(postos)
        return true
    }

    fun excluirPosto(id: String) {
        val postos = listarPostos().toMutableList()
        postos.removeAll { it.id == id }
        atualizarLista(postos)
    }

    fun listarPostos(): List<Posto> {
        val json = sharedPreferences.getString("lista_postos", null) ?: return emptyList()
        val type = object : TypeToken<List<Posto>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun atualizarLista(lista: List<Posto>) {
        val json = gson.toJson(lista)
        sharedPreferences.edit().putString("lista_postos", json).apply()
    }

    fun buscarPostoPorId(id: String): Posto? {
        return listarPostos().find { it.id == id }
    }
}