// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp.sample.nativeandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.stoyickerorg.kntp.NTPServer
import io.github.stoyickerorg.kntp.SNTPClient
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Instant

class MainActivity : ComponentActivity() {
  private var started by mutableStateOf(false)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent { ClockScreen(started) }
  }

  override fun onStart() {
    super.onStart()
    started = true
  }

  override fun onStop() {
    started = false
    super.onStop()
  }
}

@Composable
private fun ClockScreen(started: Boolean) {
  val client = remember {
    SNTPClient(NTPServer("time.google.com", queriesPerResolvedAddress = 1))
  }
  var sync by rememberSaveable { mutableStateOf(true) }
  var online by rememberSaveable { mutableStateOf(true) }
  var device by remember { mutableStateOf(Clock.System.now().toEpochMilliseconds()) }
  var network by remember { mutableStateOf<Long?>(null) }

  // SNTP is the sample's only network traffic. Preserve the clock while offline.
  val polling = started && sync && online
  DisposableEffect(client, polling) {
    if (polling) client.enableSynchronization()
    onDispose { client.disableSynchronization() }
  }
  LaunchedEffect(client, started) {
    while (started) {
      device = Clock.System.now().toEpochMilliseconds()
      network = client.epochTimeOrNull?.inWholeMilliseconds
      delay(100)
    }
  }

  val mint = Color(0xFF75E6BD)
  MaterialTheme(colorScheme = darkColorScheme(primary = mint, surface = Color(0xFF101A22))) {
    Surface {
      Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(
          rememberScrollState(),
        ).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        val style = MaterialTheme.typography
        val width = Modifier.widthIn(max = 360.dp).fillMaxWidth()
        Text("kntp   /   NETWORK TIME   ·   UTC", color = mint, style = style.labelLarge)
        Spacer(Modifier.height(16.dp))
        Text(
          network?.let { utc(it) } ?: "--:--:--",
          style = style.displayMedium,
          fontFamily = FontFamily.Monospace,
        )
        Text(
          when {
            !online -> "Offline · network access paused"
            !sync -> "Synchronization paused"
            network == null -> "Waiting for time.google.com"
            else -> "Synchronizing with time.google.com"
          },
          color = mint,
        )
        Spacer(Modifier.height(32.dp))
        Text("Device time   ${utc(device)} UTC", style = style.titleMedium)
        Text(network?.let { "Network minus device   ${it - device} ms" } ?: "Offset unavailable")
        Spacer(Modifier.height(32.dp))
        Button(onClick = { sync = !sync }, modifier = width) {
          Text(if (sync) "Stop synchronization" else "Start synchronization")
        }
        OutlinedButton(onClick = { online = !online }, modifier = width) {
          Text(if (online) "Block sample internet access" else "Allow sample internet access")
        }
        if ((!sync || !online) && network != null) {
          Text("Using the last clock estimate", style = style.bodySmall)
        }
      }
    }
  }
}

private fun utc(millis: Long) = Instant.fromEpochMilliseconds(millis).toString().substring(11, 19)
