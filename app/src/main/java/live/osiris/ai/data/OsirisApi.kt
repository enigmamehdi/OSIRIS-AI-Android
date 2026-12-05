package live.osiris.ai.data

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private const val BASE_URL = "https://osirisai.live"

data class FeedDefinition(
    val id: String,
    val title: String,
    val endpoint: String?,
    val group: String,
    val note: String = ""
)

data class FeedResult(
    val id: String,
    val ok: Boolean,
    val summary: String,
    val raw: JsonElement? = null,
    val fetchedAt: Long = System.currentTimeMillis()
)

object OsirisFeeds {
    val all = listOf(
        FeedDefinition("transit", "Live transit", "/api/transit", "MOVEMENT", "Vehicles are requested for the visible map area."),
        FeedDefinition("cctv_previews", "Public cameras", "/api/cctv", "SURVEILLANCE", "Camera locations; stream playback is a separate feature."),
        FeedDefinition("earthquakes", "Earthquakes", "/api/earthquakes", "ENVIRONMENT"),
        FeedDefinition("fires", "Wildfires", "/api/fires", "ENVIRONMENT"),
        FeedDefinition("weather", "Severe weather", "/api/weather", "ENVIRONMENT"),
        FeedDefinition("cables", "Undersea cables", null, "INFRASTRUCTURE", "No public cables endpoint is listed in the OSIRIS API catalog."),
        FeedDefinition("sdk_air", "SDK Air", null, "SDK", "Authenticated SDK ingestion; no public read endpoint is documented."),
        FeedDefinition("sdk_naval", "SDK Naval", null, "SDK", "Authenticated SDK ingestion; no public read endpoint is documented."),
        FeedDefinition("live_clouds", "Live clouds", null, "WEATHER", "Native satellite imagery overlay is not yet implemented."),
        FeedDefinition("wind", "Wind", null, "WEATHER", "A public wind-grid endpoint is not listed in the API catalog."),
        FeedDefinition("rain", "Rain", null, "WEATHER", "A public precipitation tile endpoint is not listed in the API catalog."),
        FeedDefinition("wind_controls", "Wind controls", null, "CONTROLS", "Controls for a future wind overlay."),
        FeedDefinition("rain_controls", "Rain controls", null, "CONTROLS", "Controls for a future rain overlay."),
        FeedDefinition("wind_particles", "Wind particles", null, "WEATHER", "Requires a wind-grid source and particle renderer.")
    )

    const val ORIGINAL_LAYERS_QUERY =
        "transit,cctv_previews,earthquakes,fires,weather,cables,sdk_air,sdk_naval,live_clouds,wind,rain,wind_controls,rain_controls,wind_particles"
    const val ORIGINAL_URL = "https://osirisai.live/?layers=$ORIGINAL_LAYERS_QUERY"
}

class OsirisApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun fetch(feed: FeedDefinition, bbox: String? = null): FeedResult = withContext(Dispatchers.IO) {
        val endpoint = feed.endpoint
            ?: return@withContext FeedResult(feed.id, false, feed.note.ifBlank { "No public read endpoint documented" })

        val path = if (feed.id == "transit") {
            if (bbox.isNullOrBlank()) {
                return@withContext FeedResult(feed.id, false, "Waiting for map viewport")
            }
            "$endpoint?bbox=$bbox"
        } else endpoint

        try {
            val request = Request.Builder()
                .url(BASE_URL + path)
                .header("Accept", "application/json")
                .header("User-Agent", "OSIRIS-AI-Android/0.2")
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val detail = runCatching {
                        JsonParser.parseString(body).asJsonObject.get("error")?.asString
                    }.getOrNull()
                    return@withContext FeedResult(feed.id, false, detail ?: "HTTP ${response.code}")
                }
                val json = JsonParser.parseString(body)
                val count = countFor(feed.id, json)
                val summary = if (json.isJsonObject && json.asJsonObject.has("error")) {
                    json.asJsonObject.get("error").asString
                } else "$count records"
                FeedResult(feed.id, true, summary, json)
            }
        } catch (e: Exception) {
            FeedResult(feed.id, false, e.message ?: "Network error")
        }
    }

    private fun countFor(id: String, json: JsonElement): Int {
        if (!json.isJsonObject) return if (json.isJsonArray) json.asJsonArray.size() else 0
        val key = when (id) {
            "earthquakes" -> "earthquakes"
            "fires" -> "fires"
            "weather" -> "events"
            "cctv_previews" -> "cameras"
            "transit" -> "vehicles"
            else -> "data"
        }
        return json.asJsonObject.getAsJsonArray(key)?.size() ?: 0
    }
}
