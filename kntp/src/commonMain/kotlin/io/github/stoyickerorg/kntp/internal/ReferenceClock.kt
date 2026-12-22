// Modified for kntp from TIDAL NetworkTime.
@file:OptIn(kotlin.time.ExperimentalTime::class)

package io.github.stoyickerorg.kntp.internal

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class ReferenceClock {
  val referenceEpochTime: Duration
    get() = Clock.System.now().toEpochMilliseconds().milliseconds
}
