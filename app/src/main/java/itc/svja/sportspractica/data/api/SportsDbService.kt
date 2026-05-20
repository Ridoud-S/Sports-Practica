package itc.svja.sportspractica.data.api

import itc.svja.sportspractica.data.model.SportsDbTeamResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interfaz Retrofit para TheSportsDB Free Tier (v1/json/3/).
 *
 * Base URL: https://www.thesportsdb.com/api/v1/json/3/
 *
 * Documentación: https://www.thesportsdb.com/api.php
 *
 * El tier gratuito (key "3") no requiere autenticación pero tiene
 * limitaciones: sin imágenes en alta resolución, sin datos en tiempo real.
 */
interface SportsDbService {

    /**
     * Busca todos los equipos de una liga específica.
     *
     * Ejemplo de URL generada:
     * https://www.thesportsdb.com/api/v1/json/3/search_all_teams.php?l=English%20Premier%20League
     *
     * @param league Nombre exacto de la liga (sensible a mayúsculas).
     *               Valores comunes:
     *                 - "English Premier League"
     *                 - "Spanish La Liga"
     *                 - "German Bundesliga"
     *                 - "Italian Serie A"
     */
    @GET("search_all_teams.php")
    suspend fun searchAllTeams(
        @Query("l") league: String = "English Premier League"
    ): Response<SportsDbTeamResponse>
}
