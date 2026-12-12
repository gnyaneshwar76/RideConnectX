# Building RideConnectX

## You need
- JDK 17 (Android Studio's bundled JBR works).
- Android SDK with platform 35 (Android Studio installs it). Gradle finds it from
  `ANDROID_HOME` or `local.properties` (`sdk.dir=...`, auto-written by Android Studio).
- An internet connection for the first Gradle sync.

## Debug build (works with no private files)
```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
Debug uses a simulated Access 125 scooter, so no hardware is needed.
Without `app/google-services.json` the build still passes and the app runs
without Firebase (no sign-in or cloud profile; BLE, navigation and local data work).

## Add your own Firebase (optional)
1. Create a project at https://console.firebase.google.com.
2. Add an Android app with package `com.gnyaneshwar.rideconnectx`.
3. Enable Authentication (Email/Password, Google) and Firestore. Deploy `firestore.rules`.
4. Download `google-services.json` into `app/`. It is git-ignored; never commit it.
5. Add your debug SHA-1 in the console if you use Google sign-in.

## Build types
| Task | Use |
|---|---|
| `assembleDebug` | Emulator or dev phone, simulated scooter, debug-signed |
| `assembleSmooth` | R8-optimised, debug-signed, for your own phone |
| `assembleRelease` | R8 + resource shrink, not debuggable, logs stripped, no debug hooks, Play Integrity App Check. Gives an UNSIGNED `RideConnectX-v<version>-unsigned.apk`; sign it with the script below |

The version is set in `app/build.gradle.kts` (`versionName`, `versionCode`). Raise
`versionCode` by 1 for every APK that must install over the previous one.

## Release signing
The release key and its password stay outside the repository. Gradle builds an unsigned APK and a script signs it.
```
powershell -ExecutionPolicy Bypass -File tools\build-release.ps1 -KeyStore your.jks -KeyAlias yourname
```
Output: `app/build/outputs/apk/release/RideConnectX-v<version>.apk` and its `.sha256` file.

Make your own key with:
```
keytool -genkeypair -v -keystore your.jks -alias yourname -keyalg RSA -keysize 2048 -validity 10000
```

**Never commit** `*.jks`, `*.keystore`, `keystore.properties` or `google-services.json`.
