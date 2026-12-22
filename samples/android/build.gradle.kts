// Modified for kntp from TIDAL NetworkTime.
plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
}

android {
  compileSdk = 37
  namespace = "io.github.stoyickerorg.kntp.sample.nativeandroid"
  defaultConfig {
    minSdk = 26
    targetSdk = 37
  }
  buildFeatures.compose = true
}

dependencies {
  implementation(project(":kntp"))
  implementation(libs.androidx.material3)
  implementation(libs.androidx.activity.activity.compose)
}
