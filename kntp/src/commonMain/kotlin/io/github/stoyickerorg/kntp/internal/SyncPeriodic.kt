// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp.internal

import io.github.stoyickerorg.kntp.NTPServer
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.time.Duration

internal class SyncPeriodic(
  private val ntpServers: Iterable<NTPServer>,
  private val syncInterval: Duration,
  private val referenceClock: KotlinXDateTimeSystemClock,
  private val synchronizationResultProcessor: SynchronizationResultProcessor,
  private val ntpExchangeCoordinator: NTPExchangeCoordinator = NTPExchangeCoordinator(
    referenceClock,
    NTPPacketSerializer(),
    NTPPacketDeserializer(),
  ),
) {
  suspend operator fun invoke() {
    while (true) {
      currentCoroutineContext().ensureActive()
      SyncSingular(
        ntpServers,
        ntpExchangeCoordinator,
        synchronizationResultProcessor,
      )()
      delay(syncInterval)
    }
  }
}
