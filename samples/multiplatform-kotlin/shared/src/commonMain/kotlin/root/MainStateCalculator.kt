// Modified by kntp contributors.
package root

import io.github.stoyickerorg.kntp.SNTPClient
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.milliseconds

internal class MainStateCalculator(
  private val sntpClient: SNTPClient,
  private val localClock: Clock = Clock.System,
) {
  operator fun invoke(synchronizationEnabled: Boolean): MainState = MainState(
    localEpoch = localClock.now().toEpochMilliseconds().milliseconds,
    synchronizedEpoch = sntpClient.currentEpochTime,
    synchronizationEnabled,
  )
}
