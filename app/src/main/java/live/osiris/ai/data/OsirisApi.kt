package live.osiris.ai.data

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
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
        FeedDefinition("cables", "Undersea cables", "/data/submarine-cables.json", "INFRASTRUCTURE", "Public submarine-cable GeoJSON dataset."),
        FeedDefinition("sdk_air", "SDK Air", null, "SDK", "Live entities arrive over the SDK event stream when external publishers ingest them."),
        FeedDefinition("sdk_naval", "SDK Naval", null, "SDK", "Live entities arrive over the SDK event stream when external publishers ingest them."),
        FeedDefinition("live_clouds", "Live clouds", null, "WEATHER", "NOAA/NESDIS global geostationary satellite mosaic."),
        FeedDefinition("wind", "Wind", "/api/wind", "WEATHER", "NOAA GFS global 10 m wind field."),
        FeedDefinition("rain", "Rain radar", "/api/rain", "WEATHER", "RainViewer radar mosaic; newest frame is shown."),
        FeedDefinition("wind_controls", "Wind controls", null, "CONTROLS", "Timeline controls are planned; the current wind field is a live snapshot."),
        FeedDefinition("rain_controls", "Rain controls", null, "CONTROLS", "Timeline controls are planned; the current radar frame is shown."),
        FeedDefinition("wind_particles", "Wind particles", null, "WEATHER", "Animated particles are planned; the current wind grid is rendered as sampled points.")
    )

    const val ORIGINAL_LAYERS_QUERY =
        "transit,cctv_previews,earthquakes,fires,weather,cables,sdk_air,sdk_naval,live_clouds,wind,rain,wind_controls,rain_controls,wind_particles"
    const val ORIGINAL_URL = "https://osirisai.live/?layers=$ORIGINAL_LAYERS_QUERY"
}

class OsirisApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .build()

    suspend fun fetch(feed: FeedDefinition, bbox: String? = null): FeedResult = withContext(Dispatchers.IO) {
        val endpoint = feed.endpoint
            ?: return@withContext FeedResult(feed.id, false, feed.note.ifBlank { "No public read endpoint documented" })

        try {
            if (feed.id == "wind") return@withContext fetchWind()
            val path = when (feed.id) {
                "transit" -> {
                    if (bbox.isNullOrBlank()) return@withContext FeedResult(feed.id, false, "Waiting for map viewport")
                    "$endpoint?bbox=$bbox"
                }
                else -> endpoint
            }
            val json = getJson(BASE_URL + path)
            val count = countFor(feed.id, json)
            val summary = if (feed.id == "cables") {
                "$count cable features"
            } else if (feed.id == "rain") {
                val frames = json.asJsonObject.getAsJsonArray("frames")?.size() ?: 0
                "$frames radar frames available"
            } else {
                "$count records"
            }
            FeedResult(feed.id, true, summary, json)
        } catch (e: Exception) {
            FeedResult(feed.id, false, e.message ?: "Network error")
        }
    }

    private fun fetchWind(): FeedResult {
        val metadata = getJson("$BASE_URL/api/wind")
        val run = metadata.asJsonObject.get("run")?.asString
            ?: return FeedResult("wind", false, "Wind run metadata missing")
        val times = metadata.asJsonObject.getAsJsonArray("times")
            ?: return FeedResult("wind", false, "Wind forecast times missing")
        val now = System.currentTimeMillis()
        val selectedTime = times.mapNotNull { runCatching { it.asString }.getOrNull() }
            .minByOrNull { kotlin.math.abs(java.time.Instant.parse(it).toEpochMilli() - now) }
            ?: return FeedResult("wind", false, "No wind forecast frames")
        val url = "$BASE_URL/api/wind?run=${URLEncoder.encode(run, "UTF-8")}&t=${URLEncoder.encode(selectedTime, "UTF-8")}"
        val field = getJson(url)
        val ni = field.asJsonObject.get("ni")?.asInt ?: 0
        val nj = field.asJsonObject.get("nj")?.asInt ?: 0
        FeedResult("wind", true, "NOAA GFS · ${ni} × ${nj} grid · ${selectedTime}", field)
    }

    private fun getJson(url: String): JsonElement {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "OSIRIS-AI-Android/0.3")
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val detail = runCatching {
                    JsonParser.parseString(body).asJsonObject.get("error")?.asString
                }.getOrNull()
                throw IllegalStateException(detail ?: "HTTP ${response.code}")
            }
            return JsonParser.parseString(body)
        }
    }

    private fun countFor(id: String, json: JsonElement): Int {
        if (id == "cables" && json.isJsonObject) {
            return json.asJsonObject.getAsJsonArray("features")?.size() ?: 0
        }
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
