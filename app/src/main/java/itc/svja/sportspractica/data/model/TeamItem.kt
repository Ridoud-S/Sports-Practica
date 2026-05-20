package itc.svja.sportspractica.data.model

import com.google.gson.annotations.SerializedName

// ═══════════════════════════════════════════════════════════════════════════
//  TheSportsDB  —  https://www.thesportsdb.com/api/v1/json/3/
//
//  JSON real (search_all_teams.php):
//  {
//    "teams": [
//      {
//        "idTeam": "133604",
//        "strTeam": "Arsenal",
//        "strDescriptionEN": "Arsenal Football Club ...",
//        "strTeamBadge": "https://www.thesportsdb.com/images/media/team/badge/..."
//      }
//    ]
//  }
// ═══════════════════════════════════════════════════════════════════════════

/**
 * DTO raíz devuelto por TheSportsDB para búsquedas de equipos.
 *
 * El array puede ser `null` cuando no hay resultados (la API devuelve
 * `{"teams": null}` en lugar de `{"teams": []}`), por eso es nullable.
 */
data class SportsDbTeamResponse(
    @SerializedName("teams")
    val teams: List<TeamDto>?
)

/**
 * DTO de un equipo individual de TheSportsDB.
 *
 * Todos los campos son nullable: la API puede omitirlos en respuestas
 * parciales (equipos sin descripción, sin escudo, etc.).
 */
data class TeamDto(
    @SerializedName("idTeam")
    val idTeam: String?,

    @SerializedName("strTeam")
    val strTeam: String?,

    @SerializedName("strDescriptionEN")
    val strDescriptionEN: String?,

    @SerializedName("strTeamBadge")
    val strTeamBadge: String?
) {
    /**
     * Convierte este DTO al modelo genérico de UI [SportElement].
     *
     * - `id`        → idTeam del equipo; fallback al nombre.
     * - `titulo`    → nombre del equipo.
     * - `descripcion` → descripción en inglés, truncada conceptualmente en XML.
     * - `imagenUrl` → URL del escudo (Coil lo carga directamente).
     */
    fun toSportElement() = SportElement(
        id          = idTeam ?: strTeam.orEmpty(),
        titulo      = strTeam ?: "Equipo desconocido",
        descripcion = strDescriptionEN ?: "Sin descripción disponible.",
        imagenUrl   = strTeamBadge ?: "",
        tipo        = "EQUIPO"
    )
}