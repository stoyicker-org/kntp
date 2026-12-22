// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyicker_org.kntp.internal

import kotlinx.coroutines.Job
import kotlin.concurrent.Volatile

internal class MutableState(
  var job: Job? = null,
  @Volatile
  var synchronizationResult: SynchronizationResult? = null,
)
