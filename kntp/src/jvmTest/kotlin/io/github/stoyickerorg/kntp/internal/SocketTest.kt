package io.github.stoyickerorg.kntp.internal

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.net.DatagramSocket
import kotlin.test.Test
import kotlin.test.assertNull

class SocketTest {
  @Test
  fun timeoutClosesBlockedReceive() = runBlocking {
    DatagramSocket(0).use { silentServer ->
      val socket = NTPUDPSocketOperations()
      socket.prepare("127.0.0.1", silentServer.localPort)
      try {
        assertNull(withTimeoutOrNull(100) { socket.exchange(ByteArray(48)) })
      } finally {
        socket.tearDown()
      }
    }
  }
}
