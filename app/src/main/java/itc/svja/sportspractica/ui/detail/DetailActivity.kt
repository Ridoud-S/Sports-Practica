package itc.svja.sportspractica.ui.detail

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import itc.svja.sportspractica.R
import itc.svja.sportspractica.data.firebase.FirebaseManager
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID          = "extra_id"
        const val EXTRA_TITULO      = "extra_titulo"
        const val EXTRA_DESCRIPCION = "extra_descripcion"
        const val EXTRA_IMAGEN_URL  = "extra_imagen_url"
        const val EXTRA_TIPO        = "extra_tipo"
    }

    private var isFavorite = false

    private lateinit var id: String
    private lateinit var titulo: String
    private lateinit var imagenUrl: String
    private lateinit var tipo: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        id          = intent.getStringExtra(EXTRA_ID)          ?: ""
        titulo      = intent.getStringExtra(EXTRA_TITULO)      ?: ""
        imagenUrl   = intent.getStringExtra(EXTRA_IMAGEN_URL)  ?: ""
        tipo        = intent.getStringExtra(EXTRA_TIPO)        ?: ""
        val descripcion = intent.getStringExtra(EXTRA_DESCRIPCION) ?: ""

        val imgPortada      = findViewById<ImageView>(R.id.img_portada)
        val tvTitulo        = findViewById<TextView>(R.id.tv_titulo)
        val tvDescripcion   = findViewById<TextView>(R.id.tv_descripcion)
        val btnFavorito     = findViewById<ImageButton>(R.id.btn_favorito)

        tvTitulo.text      = titulo
        tvDescripcion.text = descripcion
        imgPortada.load(imagenUrl) {
            crossfade(true)
            placeholder(R.drawable.ic_placeholder)
            error(R.drawable.ic_placeholder)
        }

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        if (!FirebaseManager.isUserAuthenticated) {
            btnFavorito.visibility = View.GONE
            return
        }

        btnFavorito.visibility = View.VISIBLE
        
        // Cargar estado inicial del favorito
        lifecycleScope.launch {
            isFavorite = FirebaseManager.isFavorite(id)
            if (isFavorite) {
                btnFavorito.setImageResource(R.drawable.ic_star_filled)
            } else {
                btnFavorito.setImageResource(R.drawable.ic_star_outline)
            }
        }

        btnFavorito.setOnClickListener { toggleFavorito(btnFavorito, descripcion) }
    }

    private fun toggleFavorito(btnFavorito: ImageButton, descripcion: String) {
        lifecycleScope.launch {
            if (isFavorite) {
                val success = FirebaseManager.removeFavorite(id)
                if (success) {
                    isFavorite = false
                    btnFavorito.setImageResource(R.drawable.ic_star_outline)
                    Toast.makeText(
                        this@DetailActivity,
                        "Eliminado de favoritos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                val success = FirebaseManager.addFavorite(
                    idExterno   = id,
                    tipo        = tipo,
                    titulo      = titulo,
                    imagenUrl   = imagenUrl,
                    descripcion = descripcion
                )
                if (success) {
                    isFavorite = true
                    btnFavorito.setImageResource(R.drawable.ic_star_filled)
                    Toast.makeText(
                        this@DetailActivity,
                        "Agregado a favoritos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}