// Modified by kntp contributors.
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
    commonTest.dependencies { implementation(kotlin("test")) }
    jvmTest.dependencies { implementation(libs.kotlinx.coroutines.test) }
    commonMain.dependencies {
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.datetime)
      implementation(libs.kotlinx.serialization.json.okio)
      implementation(libs.okio)
    }
  }
}

// Keep the license with Maven artifacts when copied out of the repository.
tasks.withType<Jar>().configureEach {
  from(rootProject.files("LICENSE", "NOTICE")) { into("META-INF") }
}

tasks.withType<Zip>().matching { it.name.matches(Regex("bundle.*Aar")) }.configureEach {
  from(rootProject.files("LICENSE", "NOTICE")) { into("META-INF") }
}
