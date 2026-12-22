// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp.internal

import kotlinx.coroutines.Job

internal class MutableState(
  var job: Job? = null,
)
