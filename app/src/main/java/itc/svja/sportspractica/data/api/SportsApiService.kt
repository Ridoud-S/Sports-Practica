package itc.svja.sportspractica.data.api

import itc.svja.sportspractica.data.model.NewsApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interfaz Retrofit para NewsAPI v2.
 *
 * Base URL: https://newsapi.org/v2/
 *
 * Documentación: https://newsapi.org/docs/endpoints/top-headlines
 *
 * IMPORTANTE — API Key:
 * Sustituye [NEWS_API_KEY] por tu clave real en [SportsRepository] o,
 * mejor aún, guárdala en local.properties y expónla vía BuildConfig:
 *
 *   // local.properties
 *   NEWS_API_KEY=tu_clave_aqui
 *
 *   // build.gradle.kts (dentro de defaultConfig)
 *   buildConfigField("String", "NEWS_API_KEY", "\"${properties["NEWS_API_KEY"]}\"")
 *
 *   // Uso aquí:
 *   getTopHeadlines(apiKey = BuildConfig.NEWS_API_KEY)
 */
interface NewsApiService {

    /**
     * Devuelve los titulares deportivos de mayor relevancia.
     *
     * @param category  Categoría de noticias. Fijado a "sports".
     * @param language  Idioma de los artículos. "es" para español, "en" para inglés.
     * @param pageSize  Número máximo de artículos por respuesta (máx. 100 en plan gratuito).
     * @param apiKey    Tu API Key de NewsAPI (nunca hardcodeada en VCS).
     */
    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("category") category: String  = "sports",
        @Query("language") language: String  = "en",
        @Query("pageSize") pageSize: Int      = 20,
        @Query("apiKey")   apiKey: String
    ): Response<NewsApiResponse>
}