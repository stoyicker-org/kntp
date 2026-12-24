// Modified by kntp contributors.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework
import javax.xml.parsers.DocumentBuilderFactory

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.library)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.vanniktech.publish)
}

group = "io.github.stoyickerorg.kntp"

kotlin {
  android {
    namespace = "io.github.stoyickerorg.kntp"
    compileSdk = 37
    minSdk = 21
    withHostTest {}
    compilerOptions.jvmTarget.set(JvmTarget.JVM_1_8)
  }
  jvm { compilerOptions.jvmTarget.set(JvmTarget.JVM_1_8) }
  linuxX64()
  linuxArm64()

  val frameworkName = if (providers.gradleProperty("swiftPackage").isPresent) "KNTPCore" else "KNTP"
  val framework = XCFramework(frameworkName)
  listOf(
    macosX64(),
    macosArm64(),
    iosX64(),
    iosArm64(),
    iosSimulatorArm64(),
    tvosSimulatorArm64(),
    tvosX64(),
    tvosArm64(),
  ).forEach { target ->
    target.compilations.getByName("main").cinterops.create("NetworkFrameworkWorkaround")
    target.binaries.framework {
      baseName = frameworkName
      isStatic = true
      binaryOption("bundleId", "io.github.stoyickerorg.kntp")
      binaryOption("bundleShortVersionString", project.version.toString())
      binaryOption("bundleVersion", project.version.toString())
      freeCompilerArgs += "-Xoverride-konan-properties=minVersion.ios=12.0;" +
        "minVersion.tvos=12.0;minVersion.macos=11.0"
      framework.add(this)
    }
  }
  sourceSets {
    all { languageSettings.optIn("kotlin.experimental.ExperimentalObjCName") }
    androidMain.get().kotlin.srcDir("src/jvmMain/kotlin")
    commonTest.dependencies { implementation(kotlin("test")) }
    commonMain.dependencies {
      api(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.serialization.json.okio)
      implementation(libs.okio)
    }
  }
}

tasks.withType<JavaCompile>().configureEach {
  sourceCompatibility = "1.8"
  targetCompatibility = "1.8"
}

mavenPublishing {
  publishToMavenCentral(automaticRelease = true)
  signAllPublications()
  pom {
    name.set(project.name)
    description.set("SNTP client for JVM, Android, Linux, Apple and Kotlin Multiplatform hosts.")
    inceptionYear.set("2023")
    url.set("https://github.com/stoyickerorg/kntp")
    developers {
      developer {
        id.set("stoyicker")
        name.set("stoyicker")
      }
    }
    licenses {
      license {
        name.set("The Apache License, Version 2.0")
        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
        distribution.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
      }
    }
    scm {
      connection.set("scm:git:git://github.com/stoyickerorg/kntp.git")
      developerConnection.set("scm:git:ssh://github.com:stoyickerorg/kntp.git")
      url.set("https://github.com/stoyickerorg/kntp/tree/main")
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

// Exercise the minimum consumer JRE independently from the JDK running Gradle.
val testJava = providers.gradleProperty("testJava")
tasks.named<Test>("jvmTest") {
  if (testJava.isPresent) {
    javaLauncher.set(
      javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(testJava.get()))
      },
    )
  }
}

val appleArtifacts = listOf(
  "macosx64",
  "macosarm64",
  "iosx64",
  "iosarm64",
  "iossimulatorarm64",
  "tvosx64",
  "tvosarm64",
  "tvossimulatorarm64",
)
val expectedSuffixes = listOf("jvm", "android", "linuxx64", "linuxarm64") +
  if (System.getProperty("os.name").startsWith("Mac")) appleArtifacts else emptyList()

tasks.register("verifyPublications") {
  val poms = tasks.withType<GenerateMavenPom>()
  dependsOn(poms)
  val expected = expectedSuffixes.map { "kntp-$it" } + "kntp"
  val pomFiles = poms.map { it.destination }
  val expectedVersion = project.version.toString()
  doLast {
    val artifacts = pomFiles.map { file ->
      val root = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder().parse(file).documentElement
      fun field(name: String) = root.getElementsByTagName(name).item(0).textContent
      check(field("groupId") == "io.github.stoyickerorg.kntp")
      check(field("version") == expectedVersion)
      field("artifactId")
    }
    check(artifacts.sorted() == expected.sorted()) {
      "Expected Maven artifacts $expected, found $artifacts"
    }
  }
}
