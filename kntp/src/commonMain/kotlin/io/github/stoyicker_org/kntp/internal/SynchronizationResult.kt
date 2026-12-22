// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyicker_org.kntp.internal

import kotlinx.serialization.Serializable
import kotlin.time.Duration

@Serializable
internal data class SynchronizationResult(
  val synchronizedEpochTime: Duration,
  val synchronizedAtReferenceEpochTime: Duration,
)
