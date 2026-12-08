package com.example.biblioteca

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import java.util.UUID

class DetalhesActivity : Activity() {
    private lateinit var repositorio: Catalogo
    private lateinit var ouvir: Button
    private var voz: TextToSpeech? = null
    private var pronta = false
    private var inicializando = true
    private var leituraId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes)
        repositorio = Catalogo(this)
        ouvir = findViewById(R.id.ouvir)
        prepararAudio()
        findViewById<Button>(R.id.voltar).setOnClickListener { finish() }
        findViewById<Button>(R.id.editar).setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java)
                .putExtra(MainActivity.EXTRA_ID, intent.getStringExtra(MainActivity.EXTRA_ID)))
        }
    }

    override fun onResume() {
        super.onResume()
        mostrar()
    }

    private fun mostrar() {
        val livro = repositorio.listar().find { it.id == intent.getStringExtra(MainActivity.EXTRA_ID) }
        if (livro == null) {
            finish()
            return
        }

        findViewById<TextView>(R.id.titulo).text = livro.titulo
        findViewById<TextView>(R.id.autor_ano).text = getString(R.string.autor_ano, livro.autor, livro.ano)
        findViewById<TextView>(R.id.categoria).text = livro.categoria
        findViewById<TextView>(R.id.sinopse).text = livro.sinopse.ifBlank { getString(R.string.sem_sinopse) }
        apresentarCapa(findViewById(android.R.id.content), livro)
        ouvir.setOnClickListener { alternarAudio(livro) }
        findViewById<Button>(R.id.favorito).apply {
            setText(if (livro.favorito) R.string.desfavoritar else R.string.favoritar)
            setOnClickListener {
                repositorio.salvar(livro.copy(favorito = !livro.favorito))
                mostrar()
            }
        }
    }

    private fun prepararAudio() {
        voz = TextToSpeech(this) { status ->
            ouvir.post {
                if (isDestroyed) return@post
                inicializando = false
                val sintetizador = voz
                if (status == TextToSpeech.SUCCESS && sintetizador != null) {
                    pronta = sintetizador.setLanguage(Locale.forLanguageTag("pt-BR")) >=
                        TextToSpeech.LANG_AVAILABLE
                    sintetizador.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit
                        override fun onDone(utteranceId: String?) = finalizarAudio(utteranceId)

                        @Deprecated("Implementação exigida por UtteranceProgressListener")
                        override fun onError(utteranceId: String?) = finalizarAudio(utteranceId, erro = true)
                    })
                }
            }
        }
    }

    private fun alternarAudio(livro: Livro) {
        if (leituraId != null) {
            pararAudio()
            return
        }
        val sintetizador = voz
        if (!pronta || sintetizador == null) {
            avisarAudio(if (inicializando) R.string.audio_carregando else R.string.audio_indisponivel)
            return
        }

        val ficha = getString(R.string.narracao_livro, livro.titulo, livro.autor, livro.ano, livro.categoria)
        val texto = if (livro.sinopse.isBlank()) ficha else "$ficha ${getString(R.string.narracao_sinopse, livro.sinopse)}"
        val id = UUID.randomUUID().toString()
        leituraId = id
        ouvir.setText(R.string.parar_audio)
        if (sintetizador.speak(texto, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.ERROR) {
            finalizarAudio(id, erro = true)
        }
    }

    private fun finalizarAudio(id: String?, erro: Boolean = false) {
        runOnUiThread {
            if (id == null || id != leituraId) return@runOnUiThread
            leituraId = null
            ouvir.setText(R.string.ouvir_dados)
            if (erro) avisarAudio(R.string.audio_indisponivel)
        }
    }

    private fun avisarAudio(mensagem: Int) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
    }

    private fun pararAudio() {
        leituraId = null
        voz?.stop()
        ouvir.setText(R.string.ouvir_dados)
    }

    override fun onPause() {
        pararAudio()
        super.onPause()
    }

    override fun onDestroy() {
        voz?.shutdown()
        voz = null
        super.onDestroy()
    }
}
