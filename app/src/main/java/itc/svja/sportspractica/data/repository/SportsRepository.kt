package itc.svja.sportspractica.data.repository

import itc.svja.sportspractica.BuildConfig
import itc.svja.sportspractica.data.api.NewsApiService
import itc.svja.sportspractica.data.api.RetrofitClient
import itc.svja.sportspractica.data.api.SportsDbService
import itc.svja.sportspractica.data.model.SportElement

/**
 * Única fuente de verdad para datos deportivos.
 *
 * Orquesta llamadas a dos APIs externas distintas:
 *  - **NewsAPI**      → [NewsApiService]     (noticias deportivas)
 *  - **TheSportsDB**  → [SportsDbService]    (equipos por liga)
 *
 * Expone [Result]-wrapped [List<SportElement>] para que la capa de UI
 * nunca necesite conocer detalles de Retrofit ni de los DTOs de red.
 *
 * Inyección de dependencias por constructor → facilita unit-testing con
 * servicios mockeados sin tocar [RetrofitClient].
 *
 * ──────────────────────────────────────────────────────────────────────
 * CONFIGURACIÓN REQUERIDA
 * ──────────────────────────────────────────────────────────────────────
 * Agrega en local.properties (nunca en VCS):
 *
 *   NEWS_API_KEY=tu_clave_de_newsapi_aqui
 *
 * Agrega en app/build.gradle.kts dentro de defaultConfig:
 *
 *   val localProps = java.util.Properties()
 *   localProps.load(rootProject.file("local.properties").inputStream())
 *   buildConfigField("String", "NEWS_API_KEY",
 *       "\"${localProps.getProperty("NEWS_API_KEY", "")}\"")
 * ──────────────────────────────────────────────────────────────────────
 */
class SportsRepository(
    private val newsApiService: NewsApiService   = RetrofitClient.newsApiService,
    private val sportsDbService: SportsDbService = RetrofitClient.sportsDbService
) {

    // ── NewsAPI ──────────────────────────────────────────────────────────────

    /**
     * Obtiene los titulares deportivos de NewsAPI y los mapea a [SportElement].
     *
     * Manejo de nulls:
     * - La API puede devolver artículos con campos null → [ArticleDto.toSportElement]
     *   usa valores por defecto seguros.
     * - Filtra artículos cuyo título sea "[Removed]" (NewsAPI marca así los
     *   artículos retirados por DMCA).
     *
     * @return [Result.success] con la lista de noticias, o
     *         [Result.failure] con una [Exception] descriptiva.
     */
    suspend fun getNews(): Result<List<SportElement>> = runCatching {
        val response = newsApiService.getTopHeadlines(
            apiKey = BuildConfig.NEWS_API_KEY
        )

        if (!response.isSuccessful) {
            error("NewsAPI — HTTP ${response.code()}: ${response.message()}")
        }

        val body = response.body()
            ?: error("NewsAPI — La respuesta no contiene datos (body es null).")

        body.articles
            .filter { it.title != "[Removed]" }   // filtra artículos DMCA
            .map    { it.toSportElement() }
    }

    // ── TheSportsDB ──────────────────────────────────────────────────────────

    /**
     * Obtiene todos los equipos de la liga indicada y los mapea a [SportElement].
     *
     * NOTA: TheSportsDB devuelve `{"teams": null}` (no un array vacío) cuando
     * no existen resultados — por eso [SportsDbTeamResponse.teams] es nullable
     * y aquí usamos el operador Elvis para devolver una lista vacía de forma segura.
     *
     * @param league Nombre de la liga. Por defecto: "English Premier League".
     * @return [Result.success] con la lista de equipos (puede estar vacía), o
     *         [Result.failure] con una [Exception] descriptiva.
     */
    suspend fun getTeams(
        league: String = "English Premier League"
    ): Result<List<SportElement>> = runCatching {
        val response = sportsDbService.searchAllTeams(league = league)

        if (!response.isSuccessful) {
            error("TheSportsDB — HTTP ${response.code()}: ${response.message()}")
        }

        val body = response.body()
            ?: error("TheSportsDB — La respuesta no contiene datos (body es null).")

        // teams puede ser null si la liga no tiene equipos en la BD
        (body.teams ?: emptyList()).map { it.toSportElement() }
    }

    // ── Mock Matches & Live ──────────────────────────────────────────────────

    suspend fun getMatches(): Result<List<SportElement>> = Result.success(
        listOf(
            SportElement(
                id = "match_1",
                titulo = "México vs Estados Unidos",
                descripcion = "Mundial 2026 - Estadio Azteca. Fase de grupos, Grupo A.\nFecha: 11 de Junio, 18:00 hrs.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/g0j8q31610471249.jpg",
                tipo = "PARTIDO"
            ),
            SportElement(
                id = "match_2",
                titulo = "Argentina vs Francia",
                descripcion = "Mundial 2026 - MetLife Stadium. Fase de grupos, Grupo C.\nFecha: 12 de Junio, 20:00 hrs.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/yws14v1605389650.jpg",
                tipo = "PARTIDO"
            ),
            SportElement(
                id = "match_3",
                titulo = "España vs Alemania",
                descripcion = "Mundial 2026 - SoFi Stadium. Fase de grupos, Grupo E.\nFecha: 13 de Junio, 17:00 hrs.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/yq1st91605391216.jpg",
                tipo = "PARTIDO"
            ),
            SportElement(
                id = "match_4",
                titulo = "Brasil vs Italia",
                descripcion = "Mundial 2026 - Mercedes-Benz Stadium. Fase de grupos, Grupo F.\nFecha: 14 de Junio, 19:30 hrs.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/v1269u1605390772.jpg",
                tipo = "PARTIDO"
            ),
            SportElement(
                id = "match_5",
                titulo = "Inglaterra vs Japón",
                descripcion = "Mundial 2026 - Hard Rock Stadium. Fase de grupos, Grupo D.\nFecha: 15 de Junio, 16:00 hrs.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/76r83u1605390312.jpg",
                tipo = "PARTIDO"
            )
        )
    )

    suspend fun getLiveEvents(): Result<List<SportElement>> = Result.success(
        listOf(
            SportElement(
                id = "live_1",
                titulo = "España 2 - 1 Alemania",
                descripcion = "En vivo · Mundial 2026 - Minuto 78. Goles de Dani Olmo y Álvaro Morata; descontó Jamal Musiala.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/yq1st91605391216.jpg",
                tipo = "EN_VIVO"
            ),
            SportElement(
                id = "live_2",
                titulo = "Argentina 1 - 1 Francia",
                descripcion = "En vivo · Mundial 2026 - Minuto 62. Goles de Julián Álvarez y Kylian Mbappé en un partido muy reñido.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/yws14v1605389650.jpg",
                tipo = "EN_VIVO"
            ),
            SportElement(
                id = "live_3",
                titulo = "México 0 - 0 Estados Unidos",
                descripcion = "En vivo · Mundial 2026 - Medio tiempo. Gran ambiente en el Estadio Azteca. Tarjeta amarilla para Edson Álvarez.",
                imagenUrl = "https://www.thesportsdb.com/images/media/event/thumb/g0j8q31610471249.jpg",
                tipo = "EN_VIVO"
            )
        )
    )
}
