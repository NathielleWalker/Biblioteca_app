package com.example.biblioteca

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar
import java.util.UUID

class CadastroActivity : Activity() {
    private lateinit var repositorio: Catalogo
    private var id: String? = null
    private var capa = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)
        repositorio = Catalogo(this)
        id = intent.getStringExtra(MainActivity.EXTRA_ID)
        val existente = repositorio.listar().find { it.id == id }
        capa = savedInstanceState?.getString("capa") ?: existente?.capa.orEmpty()

        val titulo = findViewById<EditText>(R.id.titulo)
        val autor = findViewById<EditText>(R.id.autor)
        val ano = findViewById<EditText>(R.id.ano)
        val categoria = findViewById<EditText>(R.id.categoria)
        val sinopse = findViewById<EditText>(R.id.sinopse)
        findViewById<TextView>(R.id.cabecalho).setText(if (existente == null) R.string.adicionar else R.string.editar)
        if (existente != null) {
            titulo.setText(existente.titulo)
            autor.setText(existente.autor)
            ano.setText(existente.ano.toString())
            categoria.setText(existente.categoria)
            sinopse.setText(existente.sinopse)
        }

        atualizarBotaoCapa()
        findViewById<Button>(R.id.capa).setOnClickListener { escolherCapa() }
        findViewById<Button>(R.id.cancelar).setOnClickListener { finish() }
        findViewById<Button>(R.id.salvar).setOnClickListener {
            val campos = listOf(titulo, autor, categoria)
            val vazio = campos.firstOrNull { it.text.isBlank() }
            if (vazio != null) {
                vazio.error = getString(R.string.obrigatorio)
                vazio.requestFocus()
                return@setOnClickListener
            }
            val anoInformado = ano.text.toString().toIntOrNull()
            val anoAtual = Calendar.getInstance().get(Calendar.YEAR)
            if (anoInformado == null || anoInformado !in 1..anoAtual) {
                ano.error = getString(R.string.ano_invalido, anoAtual)
                ano.requestFocus()
                return@setOnClickListener
            }

            val livros = repositorio.listar()
            val categoriaInformada = categoria.text.toString().trim()
            val categoriaFinal = livros.firstOrNull {
                normalizar(it.categoria) == normalizar(categoriaInformada)
            }?.categoria ?: categoriaInformada
            val livro = livros.find { it.id == id } ?: Livro(UUID.randomUUID().toString(), "", "", anoInformado, "")
            repositorio.salvar(livro.copy(
                titulo = titulo.text.toString().trim(),
                autor = autor.text.toString().trim(),
                ano = anoInformado,
                categoria = categoriaFinal,
                sinopse = sinopse.text.toString().trim(),
                capa = capa
            ))
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun atualizarBotaoCapa() {
        findViewById<Button>(R.id.capa).setText(if (capa.isEmpty()) R.string.escolher_capa else R.string.trocar_capa)
    }

    @Suppress("DEPRECATION")
    private fun escolherCapa() {
        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }, PEDIDO_CAPA)
    }

    @Deprecated("Retorno da API startActivityForResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PEDIDO_CAPA || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            capa = uri.toString()
            atualizarBotaoCapa()
        } catch (_: SecurityException) {
            Toast.makeText(this, R.string.capa_indisponivel, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("capa", capa)
        super.onSaveInstanceState(outState)
    }

    companion object {
        private const val PEDIDO_CAPA = 1
    }
}
