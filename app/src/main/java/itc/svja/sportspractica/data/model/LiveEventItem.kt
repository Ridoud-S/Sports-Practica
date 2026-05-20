package itc.svja.sportspractica.data.model

import com.google.gson.annotations.SerializedName

data class LiveEventItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("home_score")
    val homeScore: Int,

    @SerializedName("away_score")
    val awayScore: Int
){
    fun toSportElement() = SportElement(
        id          = id,
        titulo      = title,
        descripcion = "$description · $homeScore - $awayScore",
        imagenUrl   = "",
        tipo        = "EN_VIVO"
    )
}

data class LiveResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("total_results")
    val totalResults: Int,

    @SerializedName("events")
    val events: List<LiveEventItem>
)