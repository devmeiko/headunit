package com.example.headunitlauncher

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.core.view.WindowCompat
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false) // fullscreen

        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    TileGrid(
                        tiles = listOf(
                            Tile("Navigatie", "🗺️") { openMaps() },
                            Tile("Bellen", "📞") { safeStart(Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))) },
                            Tile("Muziek", "🎵") { openMusic() },
                            Tile("Rear Cam", "📷") { toast("Rear Cam placeholder") },
                            Tile("Instellingen", "⚙️") { safeStart(Intent(Settings.ACTION_SETTINGS)) },
                            Tile("Apps", "⋯") { safeStart(Intent(Settings.ACTION_APPLICATION_SETTINGS)) }
                        )
                    )
                }
            }
        }
    }

    // --- Actions (veilig) ---
    private fun openMaps() {
        val i = packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
        if (i != null) safeStart(i)
        else safeStart(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")))
    }

    private fun openMusic() {
        val ytm = packageManager.getLaunchIntentForPackage("com.google.android.apps.youtube.music")
        val sp = packageManager.getLaunchIntentForPackage("com.spotify.music")
        when {
            ytm != null -> safeStart(ytm)
            sp != null -> safeStart(sp)
            else -> safeStart(Intent(Settings.ACTION_SOUND_SETTINGS))
        }
    }

    private fun safeStart(i: Intent) {
        try {
            startActivity(i)
        } catch (_: ActivityNotFoundException) {
            toast("Kan actie niet openen")
        } catch (t: Throwable) {
            toast("Fout: ${t.javaClass.simpleName}")
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

// --- UI ---

data class Tile(val title: String, val emoji: String, val onClick: () -> Unit)

@Composable
fun TileGrid(tiles: List<Tile>) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 260.dp), // tablet-first; schaalt mee
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        items(tiles) { t -> TileCard(t) }
    }
}

@Composable
fun TileCard(t: Tile) {
    Surface(
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier
            .height(140.dp)
            .clickable { t.onClick() }
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(t.emoji, fontSize = 36.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    t.title.uppercase(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}