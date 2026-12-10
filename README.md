# Hacker News

A better interface for Hacker News (https://news.ycombinator.com/) for Android.

## Features

- Clean, modern UI built with native Android Views
- Load Hacker News front-page stories and search via the Algolia HN API
- Progressive loading across all pages with ListAdapter + DiffUtil
- Filter by minimum points and sort by newest or points
- Persistent search query and user preferences via SharedPreferences
- Crash logging with a crash log viewer in Settings for debugging
- Offline crash log inspection without ADB

## Tech Stack

- Language: Kotlin
- Build: Gradle with the Android Gradle Plugin
- Minimum SDK: 26
- Target SDK: 37
- Dependencies: androidx.recyclerview, org.json (tests)
- Testing: JUnit 4, Robolectric-free unit tests

## Getting Started

### Prerequisites

- JDK 21
- Android SDK with `android-37` platform and build-tools `36.0.0`
- `local.properties` pointing `sdk.dir` at your Android SDK installation

### Build

```bash
./gradlew :app:assembleDebug
```

### Run tests

```bash
./gradlew :app:testDebugUnitTest
```

### Build a signed release APK

A release keystore and signing secrets are required:

```bash
RELEASE_KEYSTORE_PASSWORD=<password> \
RELEASE_KEY_ALIAS=<alias> \
RELEASE_KEY_PASSWORD=<key-password> \
./gradlew :app:assembleRelease
```

The signed APK is output to `app/build/outputs/apk/release/`.

## Releases

Releases are created from Git tags. Push a tag (e.g. `v1.0.0`) to trigger the release workflow, which builds, signs, and publishes a GitHub Release with the APK attached.
