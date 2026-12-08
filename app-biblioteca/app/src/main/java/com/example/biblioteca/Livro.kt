package com.example.biblioteca

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

data class Livro(
    val id: String,
    val titulo: String,
    val autor: String,
    val ano: Int,
    val categoria: String,
    val sinopse: String = "",
    val capa: String = "",
    val favorito: Boolean = false,
    val simbolo: String = "✦",
    val cor: String = "#A63362",
    val corTexto: String = "#FFF5CD",
    val corFundo: String = "#FCE9B5"
)

fun normalizar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replace("\\p{M}+".toRegex(), "")
        .lowercase(Locale.ROOT)

class Catalogo(context: Context) {
    private val dados = context.getSharedPreferences("estante", Context.MODE_PRIVATE)
    private val iniciais by lazy {
        context.assets.open("livros.json").bufferedReader().use { it.readText() }
    }

    fun listar(): List<Livro> {
        val json = JSONArray(dados.getString("livros", null) ?: iniciais)
        return List(json.length()) { i ->
            val item = json.getJSONObject(i)
            val cores = item.getJSONArray("cores")
            Livro(
                item.getString("id"), item.getString("titulo"), item.getString("autor"),
                item.getInt("ano"), item.getString("categoria"), item.optString("sinopse"),
                item.optString("capa"), item.optBoolean("favorito"), item.optString("simbolo", "✦"),
                cores.getString(1), cores.getString(2), cores.getString(0)
            )
        }
    }

    fun salvar(livro: Livro) {
        val livros = listar().toMutableList()
        val posicao = livros.indexOfFirst { it.id == livro.id }
        if (posicao >= 0) livros[posicao] = livro else livros.add(0, livro)
        val json = JSONArray()
        for (item in livros) {
            json.put(JSONObject()
                .put("id", item.id)
                .put("titulo", item.titulo)
                .put("autor", item.autor)
                .put("ano", item.ano)
                .put("categoria", item.categoria)
                .put("sinopse", item.sinopse)
                .put("capa", item.capa)
                .put("favorito", item.favorito)
                .put("simbolo", item.simbolo)
                .put("cores", JSONArray(listOf(item.corFundo, item.cor, item.corTexto))))
        }
        dados.edit().putString("livros", json.toString()).apply()
    }
}
