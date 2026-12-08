package com.example.biblioteca

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.util.LruCache
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors

class LivrosAdapter(
    private val abrir: (Livro) -> Unit,
    private val alternar: (Livro) -> Unit
) : ListAdapter<Livro, LivrosAdapter.LivroViewHolder>(Diferencas) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder =
        LivroViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_livro, parent, false))

    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        val livro = getItem(position)
        holder.titulo.text = livro.titulo
        holder.autorAno.text = holder.itemView.context.getString(R.string.autor_ano, livro.autor, livro.ano)
        holder.categoria.text = livro.categoria
        val view = holder.itemView
        view.findViewById<View>(R.id.palco).fundoArredondado(livro.corFundo, 8)
        view.findViewById<TextView>(R.id.capa_titulo).apply {
            text = livro.titulo
            setTextColor(Color.parseColor(livro.corTexto))
        }
        view.findViewById<TextView>(R.id.capa_autor).apply {
            text = livro.autor
            setTextColor(Color.parseColor(livro.corTexto))
        }
        apresentarCapa(view, livro)
        holder.favorito.setText(if (livro.favorito) R.string.favorito_cheio else R.string.favorito_vazio)
        holder.favorito.contentDescription = holder.itemView.context.getString(
            if (livro.favorito) R.string.desfavoritar else R.string.favoritar
        )
        holder.itemView.setOnClickListener { abrir(livro) }
        holder.favorito.setOnClickListener { alternar(livro) }
    }

    class LivroViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.titulo)
        val autorAno: TextView = view.findViewById(R.id.autor_ano)
        val categoria: TextView = view.findViewById(R.id.categoria)
        val favorito: Button = view.findViewById(R.id.favorito)
    }

    private object Diferencas : DiffUtil.ItemCallback<Livro>() {
        override fun areItemsTheSame(oldItem: Livro, newItem: Livro) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Livro, newItem: Livro) = oldItem == newItem
    }
}

private val carregador = Executors.newFixedThreadPool(2)
private val capas = LruCache<String, Bitmap>(16)

fun apresentarCapa(view: View, livro: Livro) {
    val simbolo = view.findViewById<TextView>(R.id.simbolo)
    simbolo.text = "${livro.simbolo}\uFE0E"
    view.findViewById<View>(R.id.capa).fundoArredondado(livro.cor, 4)
    simbolo.setTextColor(Color.parseColor(livro.corTexto))

    val imagem = view.findViewById<ImageView>(R.id.foto)
    imagem.tag = livro.capa
    imagem.setImageBitmap(capas.get(livro.capa))
    if (livro.capa.isBlank() || imagem.drawable != null) return

    val resolver = view.context.contentResolver
    val uri = Uri.parse(livro.capa)
    carregador.execute {
        val bitmap = runCatching {
            val opcoes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opcoes) }
            var amostra = 1
            while (maxOf(opcoes.outWidth, opcoes.outHeight) / amostra > 640) amostra *= 2
            opcoes.inJustDecodeBounds = false
            opcoes.inSampleSize = amostra
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opcoes) }
        }.getOrNull() ?: return@execute
        capas.put(livro.capa, bitmap)
        imagem.post { if (imagem.tag == livro.capa) imagem.setImageBitmap(bitmap) }
    }
}


private fun View.fundoArredondado(cor: String, raioDp: Int) {
    background = GradientDrawable().apply {
        setColor(Color.parseColor(cor))
        cornerRadius = raioDp * resources.displayMetrics.density
    }
}
