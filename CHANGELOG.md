# أنيس 2.0 — changelog

This pass covers four phases requested by the owner: bug fixes, the مِحراب design across the app, icon
work, and the feature set. Everything below was compiled and unit-tested in this tree; the release
(minified) build and real-device checks are listed under Verification with their exact status.

## Phase 1 — bug fixes

1. **ProGuard / R8.** `proguard-rules.pro` now lives in `app/` (the root copy was never read by the
   build, and the stray root `build-apk.yml` is gone). It keeps Moshi, Retrofit, OkHttp, Room,
   kotlinx.serialization, Media3 and the app's own model classes. Release: `isMinifyEnabled = true`,
   `isShrinkResources = true`. Debug: both `false`, so debug builds are not obfuscated and stack traces
   stay readable. There is a single `debug { }` block.
2. **`RecitationDownloadManager.fetchRemoteFileSize`** now runs on `Dispatchers.IO` instead of the caller's
   thread.
3. **Downloads rebuilt on WorkManager.** `RecitationDownloadWorker` is a `CoroutineWorker` with a
   process-wide 2-slot semaphore, writes to `<file>.part` and renames on success, verifies the downloaded
   size against the remote size, restarts once on HTTP 416, checks free space before starting, and shows a
   foreground progress notification with pause and cancel (`DownloadControlReceiver`). A stale `DOWNLOADING`
   row is reset at app start (`resetStaleDownloads()`), and the old `finally { activeJobs.remove(...) }` race
   is gone because the manager now only enqueues unique work (`ExistingWorkPolicy.KEEP/REPLACE`, tag
   `anis_download`).
4. **Ambient sounds in a foreground service**, with `setWakeMode(C.WAKE_MODE_NETWORK)` for the Quran player
   and `C.WAKE_MODE_LOCAL` for ambient playback, so the CPU keeps running for local files and the network
   stays awake only when streaming.
5. **`AnisAudioManager` recovery.** `MediaController.Listener.onDisconnected` schedules a bounded reconnect
   (5 attempts, capped backoff). Radio reconnection uses exponential backoff (`2s << attempt`, capped at
   60 s), `MAX_RADIO_RECONNECTS = 6`, and a connectivity check before every attempt; counters reset on a
   successful play.
6. **Backup rules.** `backup_rules.xml` and `data_extraction_rules.xml` include shared preferences and the
   Room database, and exclude `recitations/`, `adhan_tones/`, `ambient_sounds/` and `custom_adhan/`, so the
   downloaded audio is never uploaded to a cloud backup.
7. **Notification icon.** Every notification (media, prayer alarm ×2, adhan playback, download progress) uses
   `ic_stat_anis`, a monochrome 24dp vector, instead of the launcher foreground.
8. **Prayer times.** A cached `prayer_latest` is only accepted when its `dateKey` is today; otherwise the UI
   gets an explicit Arabic message that the data is from a previous day instead of showing yesterday's times
   as today's. `scheduleDailyPrayers` returns a result and requests a refresh on a calculation-method/city
   mismatch instead of returning silently, and it is called off the main thread
   (`Dispatchers.Default` in `MainViewModel`).
9. **MainActivity** only honours `anis_nav_target` on a fresh launch (`savedInstanceState == null`), so
   recreation no longer re-navigates.
10. **Position polling.** The progress loop polls every 300 ms and tightens to 40 ms only while a repeat or
    hifz boundary is within 1.5 s, so the next ayah never leaks and the idle wake-up rate stays low.
11. **Radio URLs** keep the provider's scheme. The app tries the original URL and no longer rewrites `http`
    to `https`; `network_security_config.xml` allows cleartext only for the mp3quran hosts.
12. **Cleanup.** Root `build-apk.yml` deleted, `.gitignore` extended (`*.jks`, `*.keystore`, `*.apk`,
    `*.aab`, build dirs, `.env.*`), README and `ANIS-BUILD.md` now state one JDK requirement (17 or newer)
    and no longer claim a CI workflow that does not exist.

## Phase 2 — مِحراب

- **Theme.** `ui/theme/Theme.kt` now builds its Material 3 colour schemes from the مِحراب tokens: deep
  emerald background, one emerald primary, gold reserved for state (next prayer, active selection), flat
  surfaces with a hairline instead of the old glass/gradient layer, مِحراب radii and the Kufi/Plex/Amiri type
  scale. The accent setting still exists and now only shifts the emerald hue; light, dark and auto all come
  from the same tokens.
- **Shared components** (`ui/components/AnisComponents.kt`, new `ui/components/MihrabComponents.kt`):
  the background is the flat مِحراب surface with one emerald glow and the eight-point gold lattice; cards are
  flat with a hairline; section headers carry a gold rule; the top bar uses the Kufi title style; the empty
  state is a gold octagon. New: `MihrabSkeleton`/`MihrabLoadingState`, `MihrabErrorState` with an Arabic
  retry action, `MihrabPrimaryButton` (the single emerald action) and `MihrabGhostButton`.
- **Reduced motion and touch targets.** `mihrabReduceMotion()` reads the system animator/transition scale and
  disables press-scale and skeleton pulsing when it is zero. Pressable surfaces use
  `minimumInteractiveComponentSize()` (48dp).
- **Screens.** Every screen sits on the shared background and uses the shared card/top-bar/section
  components, so they inherit the tokens. The prayer tab's hero was rebuilt as the مِحراب arch: next prayer
  and its countdown in gold, Hijri and Gregorian dates beneath it. The four-item bottom bar
  (الرئيسية، الاستماع، الصلاة، المكتبة) stays as the only navigation, with Quran and azkar reachable from home.

The qibla dial now carries the مِحراب octagon behind the compass, gold hairline ring and ticks, and a
Kaaba emblem with a gold outline.

Also in Phase 2: the reader already sets Amiri for the basmala and the chosen Quran font for the page text
with gold rules between pages, so it inherits the tokens as it stands. The old full-screen animated ambient
scene dialog (`ImmersiveAmbientSceneDialog`, 800 lines of canvas weather effects) is deleted; its entry
button now opens the ambient mixer details for the playing sound instead.

**Large screens.** From 600dp the shell uses the navigation rail, and the Quran tab is now a real two-pane
screen: the surah list on one side and the reader beside it, so choosing a surah no longer replaces the list.
A Robolectric test renders it at 1280×800 to keep it covered.

**Not finished in Phase 2:** the bespoke listening-mixer layout from the mockups still uses its previous
internal drawing, recoloured by the tokens, and the listening tab stays single-pane on wide screens.

## Phase 3 — icons

- Adaptive icon now declares a `<monochrome>` layer next to foreground and background, so Android 13+
  themed icons work.
- `ic_stat_anis` is a vector and is used by every notification.
- The two unused full-screen background webp assets (`img_anis_mosque_bg…`, `img_anis_daylight_bg…`) were
  deleted with the old glass backdrop.

The navigation icon set is now one 24dp vector family in filled and outlined weights (home, listen, prayer,
library, azkar, quran), drawn as single-colour glyphs so the bar's tint actually reads; the old illustrated
PNGs turned into blobs at 24dp, which is why the Library tab looked like a shapeless pentagon.

The prayer widget now uses the same vector family: a mosque beside the أنيس wordmark and quran/azkar icons
inside the two action pills. `minResizeWidth`/`minResizeHeight` (250×110dp) stop the launcher from shrinking it
into a size where the next-prayer block gets pushed out; small, medium and large renders are covered by a
Robolectric test.

## Phase 4 — features

Already in the tree before this pass and kept working: the three-size prayer widget
(`widget_anis_prayer.xml`, resizable, with the countdown), bookmarks, resume reading/listening, the daily
wird, multiple calculation methods and per-prayer minute offsets.

Added in this pass: **app shortcuts** for القرآن الكريم، الأذكار and القبلة (`res/xml/shortcuts.xml`,
`android.app.shortcuts` metadata, `launchMode="singleTop"` and a new `qibla` nav target in `MainActivity`).

Added after the first pass: **sharing an ayah as an image** (the ayah menu renders a مِحراب card with the
Amiri text, surah and ayah label and an أنيس footer to a PNG in the cache, hands it out through a
FileProvider and opens the system share sheet), **settings export/import** (a small JSON file written and read through the
system file picker, holding preferences only: appearance, fonts, city, calculation method, adhan tone,
Wi-Fi-only mode) and **Wi-Fi-only downloads** (a preference, a metered-network check in the download
worker that postpones instead of spending data, and a switch in settings) and the **first-run welcome screen**
with a reason next to each of the three permissions and a skip path.

**Language switching.** The language setting drives the app locale through `LocaleManager` (Android 13+), the
theme takes its layout direction from the active locale so Arabic stays RTL and English lays out LTR, and
there is a `values-en/` resource set. Converted to resources: the bottom bar, the first-run welcome screen (verified in an
English render), and the strings each screen owns in prayer, qibla, downloads, azkar, library, listening,
settings, the Quran reader and the adhan picker. Still Arabic in both locales: the shared component layer,
which is where most of the remaining text lives (HomeScreen 28 literals, PlayerComponents 26,
AmbientPlayerComponents 21, AyahImageShare 9, HomeMihrab 5, MihrabComponents 3), plus a few composed format
fragments (prayer/azkar time-of-day lines, the adhan "download once" size line, one reader page-header
fragment). Roughly 90 strings remain. On Android 12 and older the stored language is not applied,
because the app has no appcompat dependency.

## Fixes from the rendered review

- The bottom bar carried an empty `Box(height = LocalAnisBottomOverlayPadding)`, which is what produced the
  dead black band under the bar on every screen. Removed.
- The prayer hero printed the server's English Gregorian string ("Dec 2026 15"); it now formats today's date
  with the Arabic locale and Arabic-Indic digits, like the countdown and the adhan time.
- The prayer subtitle printed the city twice ("مكة المكرمة • أم القرى - مكة المكرمة"); the calculation method
  is now only appended when its name does not already contain the city.
- Top-bar subtitles may wrap to two lines instead of being clipped, and the qibla distance is only shown
  when it is more than 5 km (it read "المسافة إلى مكة ٠ كم" when the city already was Makkah).
- Tonal buttons were bronze (`secondaryContainer`); they are now an emerald-tinted surface so gold stays
  reserved for state.
- The share-card test rendered the basmala above a mid-surah ayah; the app path only renders the ayah text it
  is given, and the reader prints the basmala only at a surah opening, so the test data was corrected.

## Verification

- `:app:compileDebugKotlin` — BUILD SUCCESSFUL.
- `:app:testDebugUnitTest` — Robolectric suite, see the test list below.
- `:app:minifyReleaseWithR8` — BUILD SUCCESSFUL on its own (about 4.5 minutes on this 1-core box), which is
  the real check that the ProGuard/R8 rules resolve the whole dependency graph.
- `:app:assembleRelease` cannot run in a single invocation on a 2 GB machine (Kotlin compilation plus R8 in
  one JVM kills the Gradle daemon), so it was run in steps: `:app:compileReleaseKotlin`,
  `:app:minifyReleaseWithR8`, then `:app:assembleRelease` with `-x :app:lintVitalAnalyzeRelease
  -x :app:lintVitalReportRelease -x :app:lintVitalRelease -x :app:produceReleaseComposeMapping`. The last two
  need artifacts that are not in the offline Gradle cache; skipping them changes nothing at runtime. That
  produced a signed, minified release APK of 14.0 MB (6.3 MB of it dex). It was signed with the debug key so
  it installs over 1.6; the project still contains no upload keystore.

### Real-device test list

1. Install over an existing 1.6 build; confirm data survives (settings, bookmarks, downloads).
2. Quran player: play, lock the screen, let it run past one ayah; repeat-ayah and hifz loops must not skip.
3. Start a recitation download, pause it from the notification, cancel it, then re-download; check the `.part`
   file is renamed only at the end and no `DOWNLOADING` row survives a force-stop.
4. Ambient sounds: play a mix, background the app for several minutes, confirm playback continues.
5. Radio: play a station, toggle airplane mode on and off, confirm it reconnects without endless retries.
6. Prayer tab: check the next-prayer countdown, then clear app data offline and confirm the previous-day
   notice appears instead of stale times.
7. Notification shade: adhan alarm, download progress and media notification icons are all `ic_stat_anis`.
8. Long-press the launcher icon: the three shortcuts open Quran, azkar and qibla.
9. System font scale at 1.3 and 2.0, TalkBack on: labels readable, 48dp targets, bottom bar reachable.
10. Light/dark/auto plus "reduce motion" in developer options: no press-scale or skeleton pulsing.
