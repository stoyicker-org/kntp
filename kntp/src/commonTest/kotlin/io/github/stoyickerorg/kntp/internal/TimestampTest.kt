package io.github.stoyickerorg.kntp.internal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds

class TimestampTest {
  @Test
  fun rejectsTruncatedAndKissOfDeathResponses() {
    val decode = NTPPacketDeserializer()
    assertNull(decode(ByteArray(47)))
    assertNull(decode(ByteArray(48).apply { this[0] = 36 }))
  }

  @Test
  fun roundTripAcrossEraBoundary() {
    for (base in listOf(0L, 1_700_000_000_000L, 2_085_978_496_000L)) {
      for (ms in 0..999) {
        val epoch = EpochTimestamp((base + ms).milliseconds)
        assertEquals(epoch, epoch.asNTPTimestamp.asEpochTimestamp)
      }
    }
  }

  @Test
  fun wireBitsSurviveExtremeValues() {
    for (bits in listOf(Long.MIN_VALUE, Long.MAX_VALUE, -1L)) {
      val packet =
        NTPPacket(versionNumber = 4, mode = 4, transmitEpochTimestamp = NTPTimestamp(bits))
      val bytes = NTPPacketSerializer()(packet)
      bytes[1] = 1
      assertEquals(bits, NTPPacketDeserializer()(bytes)?.transmitEpochTimestamp?.bits)
    }
  }
}
