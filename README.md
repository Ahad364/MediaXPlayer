# MediaX Player

**Application ID:** `com.mediax.player`  
**Platform:** Android Native (Java)  
**Architecture:** MVVM + Repository Pattern  
**UI System:** Material Design 3 (Dark-first, Midnight Purple default)  
**Minimum SDK:** Android 7.0 (API 24)  
**Target / Compile SDK:** Android 16 (API 36)

## Phase Progress
- **Phase 0 — Architecture & Planning:** Completed
- **Phase 1 — Android Foundation:** Completed
- **Phase 2 — Premium UI/UX:** Pending Approval

## Phase 1 Highlights
- Gradle `9.6.0` + Android Gradle Plugin `9.5.2` + JDK `17` project setup
- `MediaXApplication` with global exception handling & theme initialization
- Room `2.8.5` database (`MediaXDatabase`, 10 entities, 9 DAOs, schema export enabled)
- MVVM + Repository foundation (`MainViewModel`, `MediaFoundationRepository`, `PreferencesRepository`)
- Single-Activity 6-tab Navigation (`Home`, `Videos`, `Music`, `Folders`, `Tools`, `Settings`)
- Scoped Storage `PermissionManager` (API 24–36 compliant, zero `MANAGE_EXTERNAL_STORAGE`)
- GitHub Actions CI workflow (`.github/workflows/android-ci.yml`)

## Local Build Instructions
1. Open in Android Studio (Otter / AGP 9.5+ compatible) or Termux/CLI with JDK 17 + Android SDK 36.
2. If `gradle/wrapper/gradle-wrapper.jar` is not present yet, generate it once with:
   `gradle wrapper --gradle-version 9.6.0`
3. Run unit tests & debug APK build:
   `./gradlew testDebugUnitTest lintDebug assembleDebug`
