package live.osiris.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import live.osiris.ai.data.OsirisApi
import live.osiris.ai.data.OsirisFeeds
import live.osiris.ai.data.FeedResult

private val Night = Color(0xFF070B10)
private val Panel = Color(0xFF111A22)
private val Neon = Color(0xFF49F5A5)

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

    fun refresh() {
        scope.launch {
            loading = true
            OsirisFeeds.all.filter { it.id in selected }.forEach { feed ->
                results = results + (feed.id to api.fetch(feed))
            }
            loading = false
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
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Text("LIVE DATA SOURCES", color = Neon, style = MaterialTheme.typography.labelLarge)
                    Text("Select feeds to query the documented OSIRIS endpoints.", color = Color.Gray, fontSize = 12.sp)
                }
                items(OsirisFeeds.all) { feed ->
                    val enabled = feed.id in selected
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Panel)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = enabled,
                                onCheckedChange = { checked ->
                                    selected = if (checked) selected + feed.id else selected - feed.id
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Neon)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(feed.title, color = Color.White)
                                Text(feed.group, color = Neon, fontSize = 9.sp)
                                val result = results[feed.id]
                                Text(
                                    result?.summary ?: feed.note.ifBlank { "Ready to query" },
                                    color = if (result?.ok == true) Neon else Color.Gray,
                                    fontSize = 11.sp
                                )
                            }
                            if (results[feed.id] != null) {
                                Text(if (results[feed.id]?.ok == true) "ONLINE" else "PENDING",
                                    color = if (results[feed.id]?.ok == true) Neon else Color(0xFFFFC266),
                                    fontSize = 9.sp)
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = { refresh() },
                        enabled = !loading && selected.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Night)
                    ) {
                        if (loading) CircularProgressIndicator(Modifier.size(18.dp), color = Night, strokeWidth = 2.dp)
                        else Text("REFRESH SELECTED FEEDS")
                    }
                    Text("Native Android foundation · Map rendering and additional layer adapters are under development.",
                        color = Color.Gray, fontSize = 10.sp)
                }
            }
        }
    }
}
