// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyicker_org.kntp.internal

internal class SyncDisable(private val mutableState: MutableState) : () -> Unit {
  override operator fun invoke() = with(mutableState) {
    val job = job ?: return
    if (!job.isCancelled) {
      job.cancel()
    }
    this.job = null
  }
}
