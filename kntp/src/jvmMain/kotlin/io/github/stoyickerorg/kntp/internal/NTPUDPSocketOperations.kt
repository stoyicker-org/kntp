// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp.internal

import kotlinx.coroutines.suspendCancellableCoroutine
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING", "BlockingMethodInNonBlockingContext")
internal actual class NTPUDPSocketOperations {
  private var datagramSocket: DatagramSocket? = null

  actual suspend fun prepare(address: String, portNumber: Int) {
    datagramSocket = DatagramSocket()
    datagramSocket!!.connect(InetAddress.getByName(address), portNumber)
  }

  actual suspend fun exchange(buffer: ByteArray) {
    val socket = checkNotNull(datagramSocket)
    suspendCancellableCoroutine<Unit> { continuation ->
      // A coroutine timeout alone cannot interrupt DatagramSocket.receive.
      continuation.invokeOnCancellation { socket.close() }
      try {
        val packet = DatagramPacket(buffer, buffer.size)
        socket.send(packet)
        socket.receive(packet)
        check(packet.length == buffer.size) { "Truncated NTP response" }
        continuation.resume(Unit)
      } catch (e: Exception) {
        continuation.resumeWithException(e)
      }
    }
  }

  actual fun tearDown() {
    datagramSocket?.close()
  }
}
