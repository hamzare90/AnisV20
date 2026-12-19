# Anis listening screen preview

This is the native Android project (`:app` module, `com.anis.islamic` application ID; Kotlin sources under `com.example`). The listening screen opens from the Home shortcut (`AnisRoute.Listen`) or the global mini player. The existing Material 3 theme and navigation, Room database, DataStore preferences, Media3 service, radio, and other app screens remain in place.

## Build

- Use JDK 17 or newer (the build was last verified on JDK 17.0.17) and install Android SDK Platform 36.1 (API 36) with Build Tools 36.0.0.
- Run `bash ./gradlew :app:assembleDebug`.
- Install `app/build/outputs/apk/debug/app-debug.apk` on Android 7.0 or later. If a differently signed build is already installed, do not uninstall it without backing up any data you need; use a separate test device or build with the same signing key.
- There is no GitHub Actions workflow in the project. Build locally with the Gradle wrapper, or add your own workflow if you want CI.

## Anis 1.2

- In the Prayer tab, **اختيار الأذان** shows the saved default. Preview a recording and tap **اختيار** to save it. Per-prayer choices are preserved and can return to the shared default.
- The two Makkah recordings are bundled. Aroumd (Morocco) and Patara (Turkey, dawn) are additional licensed recordings. The first preview of either downloads and verifies it, so it is playable offline before you can set it as the adhan. Their uploaders are credited, but the performers were not named by the sources.
- Every ambient slider now goes up to 150%. The five sound files were gain-balanced; the mixer scales the Quran and ambient playback together when necessary to keep shared headroom. 150% is a control setting, not a guarantee of that gain from the device speakers.

## Audio sources

The five ambient tracks are real field-recording excerpts bundled with the app, available offline. The source links and CC0 grants are listed in `AUDIO-CREDITS.md`.

The prayer screen lets you select a city or allow approximate location, toggle adhan per prayer and choose a recorded adhan or a clearly labeled shorter chime. The bundled Makkah 2013 recording is the default and the bundled 2012 recording was made at Maghrib. The downloadable Patara recording was made at dawn. The sources do not name the muezzins. In the prayer screen, allow Android notifications and exact alarms if you want playback on time with the screen off. The app schedules dated times using the provider's timezone and refreshes a rolling three-day window when it can get online. The adhan playback service reduces ambient volume while the recording plays and restores it on completion or when stopped. If exact alarms are disabled, Android may delay alerts or refuse automatic background playback; the app does not play adhan more than five minutes after the scheduled time. Check your location and calculation method against your local mosque preferences.

The existing MP3Quran integration lists reciters and streams the selected reciter's surah audio from the server URL in its catalog, or uses an already-downloaded recitation on the phone. Quran audio is not bundled in the APK. Verse text uses Al Quran Cloud; verse syncing and repeat require real timing data for the selected recitation. Streaming access does not grant blanket permission to redistribute recordings.

Media3 supplies background Quran playback and Android media controls. The shape animation is a playback-state visualizer, not measurement of the live signal. Device verification is still needed for mixed audio across screen lock, interruptions and Bluetooth, and for ambient-only playback lifecycle. This is a debug edition, not a Play Store release.
