// Modified for kntp from TIDAL NetworkTime.
package io.github.stoyicker_org.kntp.internal

import okio.FileSystem

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal actual class FileSystemSupplier {
  actual val system = FileSystem.SYSTEM
}
