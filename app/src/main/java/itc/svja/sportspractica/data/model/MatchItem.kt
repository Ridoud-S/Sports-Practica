package itc.svja.sportspractica.data.model

import com.google.gson.annotations.SerializedName

data class MatchItem(
    @SerializedName("id")
    val id: String,

    @SerializedName("home_team")
    val homeTeam: String,

    @SerializedName("away_team")
    val awayTeam: String,

    @SerializedName("date")
    val date: String,

    @SerializedName("time")
    val time: String,

    @SerializedName("status")
    val status: String
)
{
    fun toSportElement() = SportElement(
        id          = id,
        titulo      = "$homeTeam vs $awayTeam",
        descripcion = "Fecha: $date $time · Estado: $status",
        imagenUrl   = "",
        tipo        = "PARTIDO"
    )
}


data class MatchResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("total_results")
    val totalResults: Int,

    @SerializedName("matches")
    val matches: List<MatchItem>
)