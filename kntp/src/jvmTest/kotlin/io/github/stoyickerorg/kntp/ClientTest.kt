package io.github.stoyickerorg.kntp

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class ClientTest {
  @Test
  fun unavailableClockCanBeCancelled() = runBlocking {
    val client = SNTPClient()
    assertNull(client.epochTimeOrNull)
    assertNull(withTimeoutOrNull(50) { client.epochTime() })
  }

  @Test
  fun factoryForwardsConfiguration() = runBlocking {
    val client = SNTPClient.synchronizedClient(synchronizationInterval = 10.seconds)
    client.disableSynchronization().join()
    assertEquals(10.seconds, client.synchronizationInterval)
  }
}
