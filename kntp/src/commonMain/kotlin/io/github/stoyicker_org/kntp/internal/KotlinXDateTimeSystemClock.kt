// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyicker_org.kntp.internal

import kotlinx.datetime.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class KotlinXDateTimeSystemClock {
  val referenceEpochTime: Duration
    get() = Clock.System.now().toEpochMilliseconds().milliseconds
}
