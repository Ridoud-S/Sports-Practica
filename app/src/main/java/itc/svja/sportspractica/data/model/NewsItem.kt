package itc.svja.sportspractica.data.model

import com.google.gson.annotations.SerializedName

// ═══════════════════════════════════════════════════════════════════════════
//  NewsAPI  —  https://newsapi.org/v2/top-headlines
//
//  JSON real:
//  {
//    "status": "ok",
//    "totalResults": 38,
//    "articles": [
//      {
//        "source": { "id": null, "name": "BBC Sport" },
//        "title": "...",
//        "description": "...",
//        "url": "https://...",
//        "urlToImage": "https://..."
//      }
//    ]
//  }
// ═══════════════════════════════════════════════════════════════════════════

/**
 * DTO raíz devuelto por NewsAPI.
 *
 * @property status       "ok" si la petición fue exitosa.
 * @property totalResults Número total de artículos disponibles.
 * @property articles     Lista de artículos deportivos.
 */
data class NewsApiResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("totalResults")
    val totalResults: Int,

    @SerializedName("articles")
    val articles: List<ArticleDto>
)

/**
 * DTO de un artículo individual de NewsAPI.
 *
 * Los campos son nullable porque la API puede devolver `null` para
 * artículos eliminados o sin imagen.
 */
data class ArticleDto(
    @SerializedName("title")
    val title: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("urlToImage")
    val urlToImage: String?,

    @SerializedName("url")
    val url: String?
) {
    /**
     * Convierte este DTO al modelo genérico de UI [SportElement].
     *
     * Estrategia ante nulls:
     * - `id`        → la URL del artículo (única por artículo); si es null, UUID basado en título.
     * - `titulo`    → título o texto por defecto.
     * - `descripcion` → descripción o cadena vacía.
     * - `imagenUrl`   → urlToImage o cadena vacía (Coil mostrará el placeholder).
     */
    fun toSportElement() = SportElement(
        id          = url ?: title.orEmpty(),
        titulo      = title ?: "Sin título",
        descripcion = description ?: "",
        imagenUrl   = urlToImage ?: "",
        tipo        = "NOTICIA"
    )
}