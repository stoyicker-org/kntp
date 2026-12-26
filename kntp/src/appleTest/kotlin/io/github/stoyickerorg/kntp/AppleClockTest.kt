package io.github.stoyickerorg.kntp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class AppleClockTest {
  @Test
  fun convertsMillisecondsBeforePassingValuesToKotlin() {
    val server = AppleNTPServer(
      hostName = "localhost",
      queryConnectTimeoutMs = 123,
      queryReadTimeoutMs = 321,
      protocolFamilies = arrayOf(ProtocolFamily.INET),
      queriesPerResolvedAddress = 1,
      waitBetweenResolvedAddressQueriesMs = 42,
      ntpVersion = NTPVersion.FOUR,
      maxRootDelayMs = Long.MAX_VALUE,
      maxRootDispersionMs = 789,
      dnsResolutionTimeoutMs = 456,
    )
    val client = AppleSNTPClient(arrayOf(server), 64_001, null)
    assertEquals(64_001.milliseconds, client.client.synchronizationInterval)
    val configured = client.client.ntpServers.single()
    assertEquals(123.milliseconds, configured.queryConnectTimeout)
    assertEquals(321.milliseconds, configured.queryReadTimeout)
    assertEquals(42.milliseconds, configured.waitBetweenResolvedAddressQueries)
    assertEquals(Duration.INFINITE, configured.maxRootDelay)
    assertEquals(789.milliseconds, configured.maxRootDispersion)
    assertEquals(456.milliseconds, configured.dnsResolutionTimeout)
    assertNull(client.currentEpochTimeMs)
  }
}
