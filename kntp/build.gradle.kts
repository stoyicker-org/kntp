// Modified for kntp from TIDAL NetworkTime.
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
  id("buildlogic.kotlin.multiplatform.library")
  alias(libs.plugins.kotlin.serialization)
}

buildlogicKotlinMultiplatformLibrary {
  pomDescription = "SNTP client for JVM, Android, native Apple and Kotlin Multiplatform hosts."
  xCFramework("KNTP")
}

kotlin {
  targets.filterIsInstance<KotlinNativeTarget>()
    .forEach {
      it.compilations.getByName("main").cinterops.create("NetworkFrameworkWorkaround")
    }
  sourceSets {
    commonMain.dependencies {
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.datetime)
      implementation(libs.kotlinx.serialization.json.okio)
      implementation(libs.okio)
    }
  }
}
