// Modified by kntp contributors.
package io.github.stoyickerorg.kntp.internal

import kotlinx.coroutines.Job

internal class MutableState(
  var job: Job? = null,
)
