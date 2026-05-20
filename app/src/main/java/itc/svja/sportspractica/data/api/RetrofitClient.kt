package itc.svja.sportspractica.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Fábrica centralizada de instancias Retrofit.
 *
 * Problema: NewsAPI y TheSportsDB tienen Base URLs distintas.
 * Solución elegida: **dos interfaces separadas**, cada una con su propia
 * instancia de Retrofit construida a través de [buildRetrofit].
 * Esto evita el hack de `@Url` (que pierde tipado) y mantiene cada
 * servicio perfectamente aislado y testeable.
 *
 * Ambas instancias comparten el mismo [OkHttpClient] (y su pool de
 * conexiones + interceptor de logging) para maximizar la reutilización.
 */
object RetrofitClient {

    // ── Base URLs ────────────────────────────────────────────────────────────

    /** NewsAPI v2 base URL. Siempre debe terminar en '/'. */
    private const val NEWS_API_BASE_URL      = "https://newsapi.org/v2/"

    /** TheSportsDB Free-tier base URL. Siempre debe terminar en '/'. */
    private const val SPORTS_DB_BASE_URL     = "https://www.thesportsdb.com/api/v1/json/3/"

    private const val TIMEOUT_SECONDS = 30L

    // ── OkHttpClient compartido ──────────────────────────────────────────────

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            // En release, considera cambiar a NONE para no exponer la API key
            // en los logs de producción.
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    /** Cliente HTTP único compartido entre todas las instancias Retrofit. */
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    // ── Factory privado ──────────────────────────────────────────────────────

    /** Construye una instancia de Retrofit para la [baseUrl] dada. */
    private fun buildRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // ── Servicios públicos ───────────────────────────────────────────────────

    /**
     * Servicio para NewsAPI.
     * Inyecta la API Key mediante el parámetro `@Query` definido en
     * [NewsApiService]. Nunca expone la instancia de Retrofit directamente.
     */
    val newsApiService: NewsApiService by lazy {
        buildRetrofit(NEWS_API_BASE_URL).create(NewsApiService::class.java)
    }

    /**
     * Servicio para TheSportsDB (tier gratuito, sin autenticación).
     */
    val sportsDbService: SportsDbService by lazy {
        buildRetrofit(SPORTS_DB_BASE_URL).create(SportsDbService::class.java)
    }
}