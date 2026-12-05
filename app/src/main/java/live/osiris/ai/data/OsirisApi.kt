package live.osiris.ai.data

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private const val BASE_URL = "https://osirisai.live"

data class FeedDefinition(val id: String, val title: String, val endpoint: String?, val group: String, val note: String = "")
data class FeedResult(val id: String, val ok: Boolean, val summary: String, val raw: JsonElement? = null)

object OsirisFeeds {
    val all = listOf(
        FeedDefinition("transit", "Transit", "/api/transit", "MOVEMENT"),
        FeedDefinition("cctv_previews", "CCTV previews", "/api/cctv", "SURVEILLANCE", "Camera inventory; preview rendering needs camera-specific stream/frame handling."),
        FeedDefinition("earthquakes", "Earthquakes", "/api/earthquakes", "ENVIRONMENT"),
        FeedDefinition("fires", "Fires", "/api/fires", "ENVIRONMENT"),
        FeedDefinition("weather", "Weather events", "/api/weather", "ENVIRONMENT"),
        FeedDefinition("cables", "Undersea cables", null, "INFRASTRUCTURE", "No dedicated cables route found in the published API reference."),
        FeedDefinition("sdk_air", "SDK Air", null, "SDK", "SDK ingestion layer; public read endpoint not documented."),
        FeedDefinition("sdk_naval", "SDK Naval", null, "SDK", "SDK ingestion layer; public read endpoint not documented."),
        FeedDefinition("live_clouds", "Live clouds", null, "WEATHER", "NOAA imagery layer; native tile/source integration pending."),
        FeedDefinition("wind", "Wind", null, "WEATHER", "Native wind raster/particle source integration pending."),
        FeedDefinition("rain", "Rain", null, "WEATHER", "Native precipitation raster source integration pending."),
        FeedDefinition("wind_controls", "Wind controls", null, "CONTROLS", "Map control layer, not a standalone API feed."),
        FeedDefinition("rain_controls", "Rain controls", null, "CONTROLS", "Map control layer, not a standalone API feed."),
        FeedDefinition("wind_particles", "Wind particles", null, "WEATHER", "Particle visualization depends on the wind grid source.")
    )
    const val ORIGINAL_LAYERS_QUERY = "transit,cctv_previews,earthquakes,fires,weather,cables,sdk_air,sdk_naval,live_clouds,wind,rain,wind_controls,rain_controls,wind_particles"
    const val ORIGINAL_URL = "https://osirisai.live/?layers=$ORIGINAL_LAYERS_QUERY"
}

class OsirisApi {
    private val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(25, TimeUnit.SECONDS).callTimeout(30, TimeUnit.SECONDS).build()
    suspend fun fetch(feed: FeedDefinition): FeedResult = withContext(Dispatchers.IO) {
        val endpoint = feed.endpoint ?: return@withContext FeedResult(feed.id, false, feed.note.ifBlank { "No public endpoint configured" })
        try {
            val request = Request.Builder().url(BASE_URL + endpoint).header("Accept", "application/json").header("User-Agent", "OSIRIS-AI-Android/0.1").build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext FeedResult(feed.id, false, "HTTP ${response.code}")
                val json = JsonParser.parseString(response.body?.string().orEmpty())
                FeedResult(feed.id, true, summarize(json), json)
            }
        } catch (e: Exception) { FeedResult(feed.id, false, e.message ?: "Network error") }
    }
    private fun summarize(json: JsonElement): String {
        if (json.isJsonObject) {
            val obj = json.asJsonObject
            obj.getAsJsonArray("features")?.let { return "${it.size()} features" }
            obj.getAsJsonObject("stats")?.let { stats -> return stats.entrySet().joinToString("  ·  ") { "${it.key}: ${it.value}" } }
            return "Feed received · ${obj.size()} fields"
        }
        if (json.isJsonArray) return "${json.asJsonArray.size()} records"
        return "Feed received"
    }
}
