// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp.internal

internal class SyncDisable(private val mutableState: MutableState) : () -> Unit {
  override operator fun invoke(): Unit = with(mutableState) {
    val job = job ?: return
    if (!job.isCancelled) {
      job.cancel()
    }
    this.job = null
  }
}
