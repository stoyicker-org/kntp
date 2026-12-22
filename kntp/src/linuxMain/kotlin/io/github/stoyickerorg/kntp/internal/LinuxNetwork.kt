@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package io.github.stoyickerorg.kntp.internal

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pointed
import kotlinx.cinterop.ptr
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeoutOrNull
import okio.FileSystem
import platform.posix.AF_INET
import platform.posix.AF_INET6
import platform.posix.AF_UNSPEC
import platform.posix.AI_NUMERICHOST
import platform.posix.EAGAIN
import platform.posix.EINTR
import platform.posix.MSG_DONTWAIT
import platform.posix.NI_NUMERICHOST
import platform.posix.SOCK_DGRAM
import platform.posix.addrinfo
import platform.posix.close
import platform.posix.connect
import platform.posix.errno
import platform.posix.freeaddrinfo
import platform.posix.getaddrinfo
import platform.posix.getnameinfo
import platform.posix.memset
import platform.posix.recv
import platform.posix.send
import platform.posix.socket
import kotlin.time.Duration

internal actual class FileSystemSupplier {
  actual val system = FileSystem.SYSTEM
}

private fun addresses(host: String, port: String?, visit: (addrinfo) -> Unit) = memScoped {
  val hints = alloc<addrinfo>()
  memset(hints.ptr, 0, sizeOf<addrinfo>().convert())
  hints.ai_family = AF_UNSPEC
  hints.ai_socktype = SOCK_DGRAM
  if (port != null) hints.ai_flags = AI_NUMERICHOST
  val result = alloc<CPointerVar<addrinfo>>()
  check(getaddrinfo(host, port, hints.ptr, result.ptr) == 0) { "Address resolution failed" }
  try {
    var entry = result.value
    while (entry != null) {
      visit(entry.pointed)
      entry = entry.pointed.ai_next
    }
  } finally {
    freeaddrinfo(result.value)
  }
}

internal actual class HostNameResolver {
  actual suspend operator fun invoke(
    hostName: String,
    timeout: Duration,
    includeINET: Boolean,
    includeINET6: Boolean,
  ): Iterable<String> = withTimeoutOrNull(timeout) {
    val hosts = mutableSetOf<String>()
    memScoped {
      val name = allocArray<ByteVar>(1025)
      addresses(hostName, null) { entry ->
        val allowed = when (entry.ai_family) {
          AF_INET -> includeINET
          AF_INET6 -> includeINET6
          else -> false
        }
        if (allowed &&
          getnameinfo(entry.ai_addr, entry.ai_addrlen, name, 1025u, null, 0u, NI_NUMERICHOST) == 0
        ) {
          hosts.add(name.toKString())
        }
      }
    }
    currentCoroutineContext().ensureActive()
    hosts
  } ?: emptySet()
}

internal actual class NTPUDPSocketOperations {
  private var fd = -1

  actual suspend fun prepare(address: String, portNumber: Int) {
    addresses(address, portNumber.toString()) { entry ->
      if (fd >= 0) return@addresses
      val candidate = socket(entry.ai_family, entry.ai_socktype, entry.ai_protocol)
      if (candidate >= 0) {
        if (connect(candidate, entry.ai_addr, entry.ai_addrlen) == 0) {
          fd = candidate
        } else {
          close(candidate)
        }
      }
    }
    check(fd >= 0) { "Cannot connect UDP socket" }
  }

  actual suspend fun exchange(buffer: ByteArray) {
    val sent = buffer.usePinned { send(fd, it.addressOf(0), buffer.size.convert(), MSG_DONTWAIT) }
    check(sent == buffer.size.toLong()) { "UDP send failed" }
    while (true) {
      currentCoroutineContext().ensureActive()
      val size = buffer.usePinned { recv(fd, it.addressOf(0), buffer.size.convert(), MSG_DONTWAIT) }
      if (size >= 0) {
        check(size == buffer.size.toLong()) { "Truncated NTP response" }
        return
      }
      val error = errno
      check(error == EAGAIN || error == EINTR) { "UDP receive failed" }
      delay(1)
    }
  }

  actual fun tearDown() {
    if (fd >= 0) close(fd)
    fd = -1
  }
}
