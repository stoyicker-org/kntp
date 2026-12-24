package io.github.stoyickerorg.kntp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class AppleClockTest {
  @Test
  fun convertsMillisecondsBeforePassingValuesToKotlin() {
    val server = AppleServer("localhost", queryReadTimeoutMs = 321)
    val client = AppleClient(arrayOf(server), 64_001, null)
    assertEquals(64_001.milliseconds, client.client.synchronizationInterval)
    assertEquals(321.milliseconds, client.client.ntpServers.single().queryReadTimeout)
    assertEquals(Duration.INFINITE, server.server().maxRootDelay)
    assertNull(client.epochTimeOrNullMs)
  }
}
