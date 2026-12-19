# أنيس — Anis (Android)

An Arabic-first Islamic companion app: prayer times and adhan, a Quran player with ambient sound mixing,
adhkar and a tasbih counter, qibla, and a quiet notification player.

- Package: `com.anis.islamic`
- Current version in this tree: **2.0** (`versionCode 8`), minSdk 24, targetSdk 36, AGP 9.1.1
- Language/UI: Kotlin, Jetpack Compose, Material 3, Media3, Room, Retrofit, WorkManager

## Design system — مِحراب

The whole app uses one token set in `app/src/main/java/com/example/ui/theme/Mihrab.kt`:

- deep emerald background, one emerald primary action, **gold only for state** (next prayer, active
  selection, hairlines)
- flat surfaces with a hairline instead of the old glass/gradient layer; the eight-point gold lattice and
  the arch are the only decorative shapes
- Kufi headings, IBM Plex Sans Arabic body, Amiri for Quran text
- one four-item bottom bar: الرئيسية، الاستماع، الصلاة، المكتبة

Shared components live in `ui/components/AnisComponents.kt` and `ui/components/MihrabComponents.kt`
(skeletons, Arabic error/empty states, primary and ghost buttons, reduced-motion aware press feedback).

`CHANGELOG.md` lists what this pass changed, what is still open, and the real-device test list.

## Build

Requirements: JDK 17 or newer and an Android SDK with platform 36.1 (API 36) and Build Tools 36.0.0.

```bash
./gradlew :app:assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/app-debug.apk`. Unit and Robolectric tests:

```bash
./gradlew :app:testDebugUnitTest
```

Release builds are minified and resource-shrunk (`app/proguard-rules.pro`); debug builds are not.

Notes:

- No signing keystore is included. Debug builds use your local debug keystore; create your own release key
  to publish.
- No `google-services.json` is included. The Google Services plugin is configured with
  `MissingGoogleServicesStrategy.WARN`, so the project builds without it. The app does not use Firebase at
  runtime.
- No GitHub Actions workflow ships in this tree. Build locally with the wrapper, or add your own CI.
- Bundled recordings and their licences are listed in `AUDIO-CREDITS.md`. Fonts: Noto Kufi Arabic, IBM Plex
  Sans Arabic, Amiri, Cairo, Tajawal, Scheherazade New — all SIL OFL.

## Not included in this archive

Signing keystores and keystore properties, `local.properties`, Gradle and build caches (`build/`, `.gradle/`,
`.kotlin/`), any APK/AAB, IDE folders, and local environment files.
