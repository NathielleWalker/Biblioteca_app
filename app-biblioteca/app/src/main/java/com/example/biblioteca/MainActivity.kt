package com.example.biblioteca

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : Activity() {
    private lateinit var repositorio: Catalogo
    private lateinit var adaptador: LivrosAdapter
    private lateinit var busca: EditText
    private lateinit var filtros: LinearLayout
    private var livros = emptyList<Livro>()
    private var categorias = emptyList<String>()
    private var selecionada = ""
    private var aba = R.id.inicio

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        repositorio = Catalogo(this)
        aba = savedInstanceState?.getInt("aba", R.id.inicio) ?: R.id.inicio
        selecionada = savedInstanceState?.getString("categoria").orEmpty()

        busca = findViewById(R.id.busca)
        filtros = findViewById(R.id.filtros)
        adaptador = LivrosAdapter(
            abrir = { startActivity(Intent(this, DetalhesActivity::class.java).putExtra(EXTRA_ID, it.id)) },
            alternar = { livro ->
                val atual = repositorio.listar().find { it.id == livro.id } ?: return@LivrosAdapter
                repositorio.salvar(atual.copy(favorito = !atual.favorito))
                carregar()
            }
        )
        findViewById<RecyclerView>(R.id.lista_livros).apply {
            layoutManager = GridLayoutManager(this@MainActivity, if (resources.configuration.screenWidthDp >= 700) 4 else 2)
            adapter = adaptador
        }
        busca.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = atualizar()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        for (id in abas) findViewById<Button>(id).setOnClickListener { trocarAba(id) }
        findViewById<Button>(R.id.ver_catalogo).setOnClickListener { trocarAba(R.id.catalogo) }
        findViewById<Button>(R.id.adicionar).setOnClickListener {
            abrirCadastro()
        }
        atualizarAbas()
    }

    @Suppress("DEPRECATION")
    private fun abrirCadastro() {
        startActivityForResult(Intent(this, CadastroActivity::class.java), PEDIDO_CADASTRO)
    }

    @Deprecated("Retorno da API startActivityForResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PEDIDO_CADASTRO && resultCode == RESULT_OK) {
            trocarAba(R.id.catalogo)
            carregar()
            findViewById<ScrollView>(R.id.conteudo).scrollTo(0, 0)
        }
    }

    override fun onResume() {
        super.onResume()
        carregar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("aba", aba)
        outState.putString("categoria", selecionada)
        super.onSaveInstanceState(outState)
    }

    private fun carregar() {
        livros = repositorio.listar()
        val novasCategorias = listOf("") + livros.map { it.categoria }.distinct().sorted()
        if (novasCategorias != categorias) {
            categorias = novasCategorias
            if (selecionada !in categorias) selecionada = ""
            popularFiltros()
        }
        atualizar()
    }

    private fun trocarAba(destino: Int) {
        aba = destino
        selecionada = ""
        atualizarFiltros()
        busca.text.clear()
        atualizarAbas()
        atualizar()
        findViewById<ScrollView>(R.id.conteudo).scrollTo(0, 0)
    }

    private fun popularFiltros() {
        filtros.removeAllViews()
        val margem = (7 * resources.displayMetrics.density).toInt()
        categorias.forEach { categoria ->
            val botao = Button(this, null, android.R.attr.borderlessButtonStyle).apply {
                text = categoria.ifEmpty { getString(R.string.filtro_todas) }
                textSize = 13f
                isAllCaps = false
                minHeight = 0
                minimumHeight = (44 * resources.displayMetrics.density).toInt()
                setPadding(margem * 2, 0, margem * 2, 0)
                setOnClickListener {
                    selecionada = categoria
                    atualizarFiltros()
                    atualizar()
                }
            }
            filtros.addView(botao, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = margem })
        }
        atualizarFiltros()
    }

    private fun atualizarFiltros() {
        categorias.forEachIndexed { indice, categoria ->
            filtros.getChildAt(indice).apply {
                isSelected = selecionada == categoria
                setBackgroundResource(if (isSelected) R.drawable.filtro_ativo else R.drawable.cartao_branco)
            }
        }
    }

    private fun atualizarAbas() {
        val inicio = aba == R.id.inicio
        val visibilidade = if (inicio) View.GONE else View.VISIBLE
        val visibilidadeInicio = if (inicio) View.VISIBLE else View.GONE
        findViewById<View>(R.id.boas_vindas).visibility = visibilidadeInicio
        findViewById<View>(R.id.destaques).visibility = visibilidadeInicio
        findViewById<View>(R.id.controles).visibility = visibilidade
        findViewById<TextView>(R.id.secao).setText(when (aba) {
            R.id.favoritos -> R.string.favoritos
            else -> R.string.catalogo
        })
        for (id in abas) {
            findViewById<Button>(id).apply {
                isSelected = id == aba
                setBackgroundResource(if (isSelected) R.drawable.cartao_rosa else android.R.color.transparent)
            }
        }
    }

    private fun atualizar() {
        val consulta = normalizar(busca.text.toString().trim())
        val apenasFavoritos = aba == R.id.favoritos
        val visiveis = if (aba == R.id.inicio) livros.take(4) else livros.filter {
            (!apenasFavoritos || it.favorito) &&
                (selecionada.isEmpty() || it.categoria == selecionada) &&
                normalizar("${it.titulo} ${it.autor}").contains(consulta)
        }
        adaptador.submitList(visiveis)
        val favoritos = livros.count { it.favorito }
        findViewById<TextView>(R.id.resumo).text = getString(
            R.string.resumo_biblioteca,
            resources.getQuantityString(R.plurals.quantidade, livros.size, livros.size),
            resources.getQuantityString(R.plurals.quantidade_favoritos, favoritos, favoritos)
        )
        findViewById<TextView>(R.id.quantidade).text =
            resources.getQuantityString(R.plurals.quantidade, visiveis.size, visiveis.size)
        findViewById<TextView>(R.id.sem_resultados).apply {
            visibility = if (visiveis.isEmpty()) View.VISIBLE else View.GONE
            setText(if (apenasFavoritos && consulta.isEmpty() && selecionada.isEmpty()) R.string.sem_favoritos else R.string.sem_resultados)
        }
    }

    private val abas = listOf(R.id.inicio, R.id.catalogo, R.id.favoritos)

    companion object {
        private const val PEDIDO_CADASTRO = 1
        const val EXTRA_ID = "com.example.biblioteca.ID"
    }
}
