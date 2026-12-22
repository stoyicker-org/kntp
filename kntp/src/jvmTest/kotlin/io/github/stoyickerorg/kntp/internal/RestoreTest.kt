package io.github.stoyickerorg.kntp.internal

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okio.Path.Companion.toPath
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class RestoreTest {
  @Test
  fun readsLegacyIsoDurationBackup() {
    val file = File.createTempFile("legacy", ".json")
    try {
      file.writeText(
        """{"synchronizedEpochTime":"PT2M3S","synchronizedAtReferenceEpochTime":"PT2M"}""",
      )
      val restored = SynchronizationResultProcessor(file.path.toPath()).synchronizationResult
      assertEquals(SynchronizationResult(123.seconds, 120.seconds), restored)
    } finally {
      file.delete()
    }
  }

  @Test
  fun restoreReleasesAllWaitingReaders() = runBlocking {
    val file = File.createTempFile("kntp", ".json")
    try {
      val path = file.path.toPath()
      val processor = SynchronizationResultProcessor(path)
      val readers = List(3) {
        async(start = CoroutineStart.UNDISPATCHED) { processor.awaitResult() }
      }
      val saved = SynchronizationResult(123.seconds, 120.seconds)
      SynchronizationResultProcessor(path).synchronizationResult = saved
      assertEquals(saved, processor.synchronizationResult)
      withTimeout(1_000) {
        readers.forEach { assertEquals(saved, it.await()) }
      }
    } finally {
      file.delete()
    }
  }
}
