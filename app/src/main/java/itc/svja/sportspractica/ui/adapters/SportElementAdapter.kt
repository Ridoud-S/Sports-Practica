package itc.svja.sportspractica.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import itc.svja.sportspractica.R
import itc.svja.sportspractica.data.model.SportElement
import itc.svja.sportspractica.databinding.ItemSportElementBinding

/**
 * Adapter for [SportElement] items displayed in a [RecyclerView].
 *
 * Extends [ListAdapter] (not [RecyclerView.Adapter] directly) for
 * efficient, DiffUtil-powered updates — only changed rows are redrawn.
 *
 * @param onItemClick Lambda invoked when the user taps on a card.
 */
class SportElementAdapter(
    private val onItemClick: (SportElement) -> Unit
) : ListAdapter<SportElement, SportElementAdapter.SportElementViewHolder>(DiffCallback) {

    // ─── DiffUtil ────────────────────────────────────────────────────────────

    private object DiffCallback : DiffUtil.ItemCallback<SportElement>() {
        /** Items are the same entity when their IDs match. */
        override fun areItemsTheSame(old: SportElement, new: SportElement) =
            old.id == new.id

        /** Content is equal when every field matches (data class equals). */
        override fun areContentsTheSame(old: SportElement, new: SportElement) =
            old == new
    }

    // ─── ViewHolder ──────────────────────────────────────────────────────────

    inner class SportElementViewHolder(
        private val binding: ItemSportElementBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SportElement) {
            with(binding) {
                // Título en negritas (definido en XML; aquí sólo asignamos texto)
                tvTitulo.text = item.titulo

                // Descripción truncada a 2 líneas (maxLines en XML)
                tvDescripcion.text = item.descripcion

                // Carga la imagen de forma asíncrona con Coil
                ivImagen.load(item.imagenUrl) {
                    crossfade(true)
                    crossfade(300)
                    placeholder(R.drawable.ic_image_placeholder)
                    error(R.drawable.ic_image_error)
                    transformations(RoundedCornersTransformation(12f))
                }

                // Etiqueta del tipo (NOTICIA, EQUIPO, etc.)
                tvTipo.text = item.tipo

                // Toda la tarjeta es clickeable
                root.setOnClickListener { onItemClick(item) }
            }
        }
    }

    // ─── Adapter overrides ───────────────────────────────────────────────────

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SportElementViewHolder {
        val binding = ItemSportElementBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SportElementViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SportElementViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
