package live.osiris.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.gson.JsonElement
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import live.osiris.ai.data.FeedDefinition
import live.osiris.ai.data.FeedResult
import live.osiris.ai.data.OsirisApi
import live.osiris.ai.data.OsirisFeeds
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleOpacity
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

private val Night = Color(0xFF070B10)
private val Panel = Color(0xFF111A22)
private val Neon = Color(0xFF49F5A5)
private const val MAP_STYLE = "https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OsirisApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OsirisApp() {
    val scope = rememberCoroutineScope()
    val api = remember { OsirisApi() }
    var results by remember { mutableStateOf<Map<String, FeedResult>>(emptyMap()) }
    var loading by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(OsirisFeeds.all.map { it.id }.toSet()) }
    var viewport by remember { mutableStateOf<String?>(null) }
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var lastUpdated by remember { mutableStateOf("Waiting for data") }
    var initialLoadDone by remember { mutableStateOf(false) }
    var lastTransitFetchAt by remember { mutableLongStateOf(0L) }

    fun refresh() {
        val bbox = viewport
        scope.launch {
            loading = true
            val selectedFeeds = OsirisFeeds.all.filter { it.id in selected }
            val fetched = selectedFeeds.map { feed -> async { feed.id to api.fetch(feed, bbox) } }.awaitAll()
            results = results + fetched.toMap()
            lastUpdated = java.text.SimpleDateFormat("HH:mm:ss 'UTC'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }.format(java.util.Date())
            loading = false
        }
    }

    LaunchedEffect(viewport) {
        val box = viewport ?: return@LaunchedEffect
        if (!initialLoadDone) {
            initialLoadDone = true
            val initialFeeds = OsirisFeeds.all.filter { it.id in selected }
            val fetched = initialFeeds.map { feed -> async { feed.id to api.fetch(feed, box) } }.awaitAll()
            results = results + fetched.toMap()
            lastUpdated = "Initial data loaded"
            lastTransitFetchAt = System.currentTimeMillis()
        } else if ("transit" in selected && System.currentTimeMillis() - lastTransitFetchAt >= 20_000L) {
            delay(700)
            val result = api.fetch(OsirisFeeds.all.first { it.id == "transit" }, box)
            results = results + ("transit" to result)
            lastTransitFetchAt = System.currentTimeMillis()
        }
    }

    LaunchedEffect(selected, map) {
        val style = map?.style ?: return@LaunchedEffect
        OsirisFeeds.all.forEach { feed ->
            style.getLayer("layer-" + feed.id)?.setProperties(
                visibility(if (feed.id in selected) Property.VISIBLE else Property.NONE)
            )
        }
    }

    LaunchedEffect(results, map) {
        val currentMap = map ?: return@LaunchedEffect
        val style = currentMap.style ?: return@LaunchedEffect
        OsirisFeeds.all.forEach { feed ->
            val source = style.getSource("source-${feed.id}") as? GeoJsonSource ?: return@forEach
            source.setGeoJson(featureCollection(feed, results[feed.id]?.raw))
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Neon,
        onBackground = Color(0xFFE7F0F5), onSurface = Color(0xFFE7F0F5)
    )) {
        Scaffold(
            containerColor = Night,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("OSIRIS AI", color = Neon, letterSpacing = 3.sp)
                            Text("GLOBAL INTELLIGENCE MONITOR", fontSize = 9.sp, color = Color.LightGray)
                        }
                    },
                    actions = {
                        IconButton(onClick = { refresh() }, enabled = !loading) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh feeds", tint = Neon)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Night)
                )
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Box(Modifier.fillMaxWidth().weight(1.05f)) {
                    OsirisMap(
                        modifier = Modifier.fillMaxSize(),
                        onMapReady = { map = it },
                        onViewport = { viewport = it }
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                        color = Color(0xDD071018),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Text("LIVE INTELLIGENCE MAP", color = Neon, fontSize = 10.sp)
                            Text(lastUpdated, color = Color.LightGray, fontSize = 9.sp)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("DATA LAYERS", color = Neon, style = MaterialTheme.typography.labelLarge)
                    Text("${results.values.count { it.ok }} / ${selected.size} feeds active", color = Color.LightGray, fontSize = 10.sp)
                }
                LazyColumn(
                    modifier = Modifier.weight(0.9f).fillMaxWidth().padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 10.dp)
                ) {
                    items(OsirisFeeds.all, key = { it.id }) { feed ->
                        LayerRow(
                            feed = feed,
                            checked = feed.id in selected,
                            result = results[feed.id],
                            onChecked = { checked ->
                                selected = if (checked) selected + feed.id else selected - feed.id
                            }
                        )
                    }
                }
                Button(
                    onClick = { refresh() },
                    enabled = !loading && selected.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Night)
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(18.dp), color = Night, strokeWidth = 2.dp)
                    else Text("REFRESH SELECTED LAYERS")
                }
                Text(
                    "Map tiles © CARTO · Map engine MapLibre · Data © respective providers",
                    color = Color.Gray, fontSize = 9.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun LayerRow(
    feed: FeedDefinition,
    checked: Boolean,
    result: FeedResult?,
    onChecked: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(9.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onChecked,
                colors = CheckboxDefaults.colors(checkedColor = Neon)
            )
            Column(Modifier.weight(1f)) {
                Text(feed.title, color = Color.White, fontSize = 13.sp)
                Text(
                    result?.summary ?: feed.note.ifBlank { "Ready · tap refresh" },
                    color = when {
                        result?.ok == true -> Neon
                        result != null -> Color(0xFFFFC266)
                        else -> Color.Gray
                    },
                    fontSize = 10.sp,
                    maxLines = 2
                )
            }
            Text(
                when {
                    result?.ok == true -> "LIVE"
                    result != null -> "ERROR"
                    feed.endpoint == null -> "PENDING"
                    else -> "READY"
                },
                color = when {
                    result?.ok == true -> Neon
                    result != null -> Color(0xFFFFC266)
                    else -> Color.Gray
                },
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun OsirisMap(
    modifier: Modifier,
    onMapReady: (MapLibreMap) -> Unit,
    onViewport: (String) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var mapView by remember { mutableStateOf<MapView?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            MapLibre.getInstance(context)
            MapView(context).also { view ->
                mapView = view
                view.onCreate(Bundle())
                view.getMapAsync { map ->
                    map.setStyle(Style.Builder().fromUri(MAP_STYLE)) { style ->
                        OsirisFeeds.all.forEach { feed ->
                            val sourceId = "source-${feed.id}"
                            val layerId = "layer-${feed.id}"
                            style.addSource(GeoJsonSource(sourceId, FeatureCollection.fromFeatures(emptyArray())))
                            val color = when (feed.id) {
                                "earthquakes" -> "#FFB347"
                                "fires" -> "#FF5B45"
                                "weather" -> "#42C8FF"
                                "cctv_previews" -> "#C084FC"
                                "transit" -> "#49F5A5"
                                else -> "#8B9AA8"
                            }
                            style.addLayer(
                                CircleLayer(layerId, sourceId).withProperties(
                                    circleColor(color),
                                    circleRadius(5.0f),
                                    circleOpacity(0.9f),
                                    circleStrokeColor("#071018"),
                                    circleStrokeWidth(1.0f)
                                )
                            )
                        }
                        map.cameraPosition = CameraPosition.Builder()
                            .target(LatLng(25.0, 5.0))
                            .zoom(1.8)
                            .build()
                        map.addOnCameraIdleListener {
                            val bounds = map.projection.visibleRegion.latLngBounds
                            onViewport(
                                "${bounds.longitudeWest},${bounds.latitudeSouth},${bounds.longitudeEast},${bounds.latitudeNorth}"
                            )
                        }
                        onMapReady(map)
                        val bounds = map.projection.visibleRegion.latLngBounds
                        onViewport(
                            "${bounds.longitudeWest},${bounds.latitudeSouth},${bounds.longitudeEast},${bounds.latitudeNorth}"
                        )
                    }
                }
            }
        }
    )

    DisposableEffect(lifecycleOwner, mapView) {
        val view = mapView
        if (view == null) return@DisposableEffect onDispose { }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> view.onStart()
                Lifecycle.Event.ON_RESUME -> view.onResume()
                Lifecycle.Event.ON_PAUSE -> view.onPause()
                Lifecycle.Event.ON_STOP -> view.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            view.onDestroy()
            mapView = null
        }
    }
}

private fun featureCollection(feed: FeedDefinition, raw: JsonElement?): FeatureCollection {
    val objectValue = raw?.takeIf { it.isJsonObject }?.asJsonObject
    val arrayName = when (feed.id) {
        "earthquakes" -> "earthquakes"
        "fires" -> "fires"
        "weather" -> "events"
        "cctv_previews" -> "cameras"
        "transit" -> "vehicles"
        else -> null
    }
    val rows = if (arrayName != null) objectValue?.getAsJsonArray(arrayName) else null
    val features = rows?.mapNotNull { item ->
        if (!item.isJsonObject) return@mapNotNull null
        val row = item.asJsonObject
        val lat = row.number("lat") ?: row.number("latitude")
        val lng = row.number("lng") ?: row.number("lon") ?: row.number("longitude")
        if (lat == null || lng == null || lat !in -90.0..90.0 || lng !in -180.0..180.0) return@mapNotNull null
        val feature = Feature.fromGeometry(Point.fromLngLat(lng, lat))
        feature.addStringProperty("title", row.string("title") ?: row.string("place") ?: row.string("name") ?: feed.title)
        row.number("magnitude")?.let { feature.addNumberProperty("magnitude", it) }
        feature
    }?.toTypedArray() ?: emptyArray()
    return FeatureCollection.fromFeatures(features)
}

private fun com.google.gson.JsonObject.number(key: String): Double? =
    get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asDouble

private fun com.google.gson.JsonObject.string(key: String): String? =
    get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString
