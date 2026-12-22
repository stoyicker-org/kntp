// Modified for kntp from TIDAL NetworkTime.
package buildlogic

import com.android.build.api.dsl.LibraryExtension
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinMultiplatform
import com.vanniktech.maven.publish.MavenPublishBaseExtension
import com.vanniktech.maven.publish.SonatypeHost
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal class KotlinMultiplatformLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    val customExtension = extensions.create(
      "buildlogicKotlinMultiplatformLibrary",
      KotlinMultiplatformLibraryPluginExtension::class.java,
    )
    val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
    pluginManager.apply(
      libs.findPlugin("android-library")
        .get()
        .get()
        .pluginId,
    )
    pluginManager.apply(
      libs.findPlugin("kotlin-multiplatform")
        .get()
        .get()
        .pluginId,
    )
    pluginManager.apply(
      libs.findPlugin("vanniktech-publish")
        .get()
        .get()
        .pluginId,
    )
    group = "io.github.stoyickerorg.kntp"
    configure<KotlinMultiplatformExtension> {
      applyDefaultHierarchyTemplate()
      androidTarget {
        compilerOptions {
          jvmTarget.set(JvmTarget.JVM_1_8)
        }
        publishLibraryVariants("release")
      }
      jvm { compilerOptions.jvmTarget.set(JvmTarget.JVM_1_8) }
      sourceSets.androidMain.get().kotlin.srcDir("src/jvmMain/kotlin")
    }
    configure<KotlinProjectExtension> {
      sourceSets.all {
        languageSettings.optIn("kotlin.experimental.ExperimentalObjCName")
      }
    }
    tasks.withType(org.gradle.api.tasks.compile.JavaCompile::class.java).configureEach {
      sourceCompatibility = "1.8"
      targetCompatibility = "1.8"
    }
    configure<LibraryExtension> {
      compileSdk = 34
      defaultConfig.minSdk = 21
      val suffix = customExtension.androidNamespaceSuffix.getOrElse("")
      namespace = "io.github.stoyickerorg.kntp$suffix"
    }
    configure<MavenPublishBaseExtension> {
      pom {
        name.set(project.name)
        afterEvaluate {
          this@pom.description.set(customExtension.pomDescription.get())
        }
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
      configure(KotlinMultiplatform(JavadocJar.Empty(), true))
      signAllPublications()
      publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL, true)
    }
  }
}
