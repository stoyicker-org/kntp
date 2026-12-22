// Modified for kntp from TIDAL NetworkTime.
package root

import androidx.compose.ui.window.singleWindowApplication

internal fun main() = singleWindowApplication(title = "kntp") {
  MainScreen()
}
