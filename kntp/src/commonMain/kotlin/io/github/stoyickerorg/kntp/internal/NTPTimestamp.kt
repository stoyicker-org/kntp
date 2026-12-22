// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp.internal

import kotlin.jvm.JvmInline
import kotlin.time.Duration.Companion.milliseconds

/** Raw 32.32 fixed-point bits, including the unsigned seconds field. */
@JvmInline
internal value class NTPTimestamp(val bits: Long) {
  val asEpochTimestamp: EpochTimestamp
    get() {
      val ntpTimeValue = bits
      val seconds = ntpTimeValue ushr 32 and 0xffffffff
      val fraction = ((bits and 0xffffffffL) * 1000 + 0x80000000L) ushr 32
      val mostSignificantBit = seconds and 0x80000000L
      return (
        if (mostSignificantBit == 0L) {
          NTPPacket.NTP_TIMESTAMP_BASE_WITH_EPOCH_MSB_0_MILLISECONDS
        } else {
          NTPPacket.NTP_TIMESTAMP_BASE_WITH_EPOCH_MSB_1_MILLISECONDS
        } + seconds * 1000 + fraction
        ).milliseconds.let { EpochTimestamp(it) }
    }
}
