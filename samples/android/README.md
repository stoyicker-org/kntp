# KNTP for Android

Run the `:samples:android` configuration from Android Studio on API 26 or newer,
or use `./gradlew :samples:android:installDebug` with a connected device.
This Jetpack Compose app depends directly on `:kntp`.

Compare the network and device clocks in UTC. Blocking sample internet access
stops SNTP polling, the only network traffic this sample initiates. The clock
keeps using its last estimate. Allowing access resumes polling only if
synchronization is enabled.
