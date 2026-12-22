// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyickerorg.kntp.internal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.okio.decodeFromBufferedSource
import kotlinx.serialization.json.okio.encodeToBufferedSink
import okio.FileSystem
import okio.Path

@OptIn(ExperimentalSerializationApi::class)
internal class SynchronizationResultProcessor(
  private val backupFilePath: Path?,
  private val fileSystem: FileSystem = FileSystemSupplier().system,
) {
  private val result = MutableStateFlow<SynchronizationResult?>(null)

  suspend fun awaitResult() = result.filterNotNull().first()

  var synchronizationResult: SynchronizationResult?
    get() {
      if (result.value == null && backupFilePath != null) {
        try {
          val backup = fileSystem.read(backupFilePath) {
            Json.decodeFromBufferedSource<SynchronizationResult?>(this)
          }
          // A network response arriving during the read takes precedence.
          result.compareAndSet(null, backup)
        } catch (_: Exception) {
          // A missing or unreadable backup is optional.
        }
      }
      return result.value
    }
    set(value) {
      result.value = value
      if (backupFilePath != null && value != null) {
        try {
          fileSystem.write(backupFilePath) {
            Json.encodeToBufferedSink(value, this)
          }
        } catch (_: Exception) {
        }
      }
    }
}
