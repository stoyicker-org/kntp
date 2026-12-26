package io.github.stoyickerorg.kntp

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class ClientTest {
  @Test
  fun unavailableClockCanBeCancelled() = runTest {
    val client = SNTPClient()
    assertNull(client.currentEpochTime)
    val waiter = launch(start = CoroutineStart.UNDISPATCHED) { client.epochTime() }
    assertTrue(waiter.isActive)
    waiter.cancelAndJoin()
    assertTrue(waiter.isCancelled)
  }

  @Test
  fun factoryForwardsConfiguration() = runTest {
    val client = SNTPClient.synchronizedClient(synchronizationInterval = 10.seconds)
    client.disableSynchronization().join()
    assertEquals(10.seconds, client.synchronizationInterval)
  }
}
