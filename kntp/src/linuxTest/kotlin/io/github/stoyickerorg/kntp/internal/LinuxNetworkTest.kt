@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.stoyickerorg.kntp.internal

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import platform.posix.AF_INET
import platform.posix.MSG_DONTWAIT
import platform.posix.SOCK_DGRAM
import platform.posix.bind
import platform.posix.close
import platform.posix.getsockname
import platform.posix.htonl
import platform.posix.ntohs
import platform.posix.recvfrom
import platform.posix.sendto
import platform.posix.sockaddr_in
import platform.posix.socket
import platform.posix.socklen_tVar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class LinuxNetworkTest {
  @Test
  fun filtersByAddressFamily() = runBlocking {
    val resolve = HostNameResolver()
    assertEquals(listOf("127.0.0.1"), resolve("127.0.0.1", 1.seconds, true, false).toList())
    assertTrue(resolve("127.0.0.1", 1.seconds, false, true).none())
    assertEquals(listOf("::1"), resolve("::1", 1.seconds, false, true).toList())
  }

  @Test
  fun exchangesDatagramsAndCancelsSilentReads() = runBlocking {
    memScoped {
      val server = socket(AF_INET, SOCK_DGRAM, 0)
      check(server >= 0)
      val client = NTPUDPSocketOperations()
      try {
        val addr = alloc<sockaddr_in>()
        addr.sin_family = AF_INET.toUShort()
        addr.sin_addr.s_addr = htonl(0x7f000001u)
        addr.sin_port = 0u
        val len = alloc<socklen_tVar>()
        len.value = sizeOf<sockaddr_in>().toUInt()
        check(bind(server, addr.ptr.reinterpret(), len.value) == 0)
        check(getsockname(server, addr.ptr.reinterpret(), len.ptr) == 0)
        client.prepare("127.0.0.1", ntohs(addr.sin_port).toInt())
        val request = ByteArray(48) { 1 }
        val exchange = async(start = CoroutineStart.UNDISPATCHED) { client.exchange(request) }
        val reply = ByteArray(48)
        val peer = addr.ptr.reinterpret<platform.posix.sockaddr>()
        reply.usePinned {
          assertEquals(48L, recvfrom(server, it.addressOf(0), 48uL, MSG_DONTWAIT, peer, len.ptr))
          assertEquals(1.toByte(), reply[0])
          reply[0] = 2
          assertEquals(48L, sendto(server, it.addressOf(0), 48uL, 0, peer, len.value))
        }
        withTimeout(1.seconds) { exchange.await() }
        assertEquals(2.toByte(), request[0])
        assertNull(withTimeoutOrNull(50) { client.exchange(request) })
      } finally {
        client.tearDown()
        close(server)
      }
    }
  }
}
