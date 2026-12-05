package live.osiris.ai.data

import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import java.util.concurrent.TimeUnit

data class SdkEntity(
    val id: String,
    val name: String,
    val domain: String,
    val lat: Double,
    val lng: Double,
    val threat: String
)

class OsirisSdkStream {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
    private var eventSource: EventSource? = null

    fun connect(onEntities: (List<SdkEntity>) -> Unit, onStatus: (String) -> Unit) {
        close()
        val request = Request.Builder()
            .url("https://osirisai.live/api/sdk/stream")
            .header("Accept", "text/event-stream")
            .header("Cache-Control", "no-cache")
            .build()
        eventSource = EventSources.createFactory(client).newEventSource(request, object : EventSourceListener() {
            override fun onOpen(eventSource: EventSource, response: okhttp3.Response) {
                onStatus("SDK stream connected")
            }

            override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                try {
                    val event = JsonParser.parseString(data).asJsonObject
                    if (event.get("type")?.asString != "entity_update") return
                    val payload = event.getAsJsonArray("payload") ?: return
                    val entities = payload.mapNotNull { item ->
                        if (!item.isJsonObject) return@mapNotNull null
                        val row = item.asJsonObject
                        val position = row.getAsJsonObject("position") ?: return@mapNotNull null
                        val lat = position.get("lat")?.asDouble ?: return@mapNotNull null
                        val lng = position.get("lng")?.asDouble ?: return@mapNotNull null
                        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return@mapNotNull null
                        SdkEntity(
                            id = row.get("id")?.asString ?: return@mapNotNull null,
                            name = row.get("name")?.asString ?: "SDK entity",
                            domain = row.get("domain")?.asString ?: "OTHER",
                            lat = lat,
                            lng = lng,
                            threat = row.get("threat")?.asString ?: "NONE"
                        )
                    }
                    onEntities(entities)
                    onStatus("${entities.size} SDK entities received")
                } catch (_: Exception) {
                    onStatus("SDK event could not be parsed")
                }
            }

            override fun onClosed(eventSource: EventSource) {
                onStatus("SDK stream closed")
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: okhttp3.Response?) {
                onStatus("SDK stream unavailable")
            }
        })
    }

    fun close() {
        eventSource?.cancel()
        eventSource = null
    }
}
