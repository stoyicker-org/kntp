// Modified by kntp contributors.
package io.github.stoyickerorg.kntp.internal

import kotlinx.coroutines.Job
import kotlin.concurrent.Volatile

internal class MutableState(
  var job: Job? = null,
  @Volatile
  var synchronizationResult: SynchronizationResult? = null,
)
