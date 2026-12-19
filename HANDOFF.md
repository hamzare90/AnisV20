# HANDOFF — Anis 2.0 pass, state at this ZIP

## What is done and verified

- Phase 1 (12 items) complete: ProGuard in `app/`, debug unminified, WorkManager downloads
  (`.part` + rename, size check, 416 restart, free-space check, foreground progress with pause/cancel,
  stale `DOWNLOADING` reset), foreground ambient service with per-player wake modes, controller and radio
  reconnect with capped backoff and connectivity checks, backup rules excluding downloaded audio,
  `ic_stat_anis` in every notification, no stale prayer day and no silent scheduling skip, no re-navigation
  on recreation, tight polling only near a repeat boundary, radio URLs keep the provider scheme with a
  cleartext config scoped to mp3quran, README/ANIS-BUILD corrected.
- Phase 2 (most of it): مِحراب tokens drive the Material 3 schemes and the shared components, so every
  screen inherits the surface, hairlines, lattice background, arch and Kufi headings. The prayer hero is
  the arch with the gold countdown. Skeletons, Arabic error/empty states, reduced-motion-aware press
  feedback and 48dp targets are in `ui/components/MihrabComponents.kt`. The old full-screen animated
  ambient scene dialog is deleted; its button opens the mixer details.
- Phase 3 (most of it): one 24dp vector icon family in filled and outlined weights for the navigation;
  monochrome adaptive-icon layer; unused full-screen background webp deleted.
- Phase 4: app shortcuts (Quran, azkar, qibla), Wi-Fi-only downloads, settings export/import and the
  first-run welcome screen with a reason beside each permission. The prayer widget, bookmarks, resume,
  daily wird, calculation methods and per-prayer offsets were already present and still work.

## Verified

- `:app:compileDebugKotlin` and `:app:compileReleaseKotlin` build clean.
- `:app:testDebugUnitTest` (Robolectric, includes rendered screenshots) passes with 0 failures.
- Release APK: built in steps (`compileReleaseKotlin`, `minifyReleaseWithR8`, then `assembleRelease` with the
  lint-vital and compose-group-mapping tasks skipped, which need artifacts absent from the offline cache).
  Result: 14.0 MB signed, minified release APK that installs over 1.6 (same signing certificate).

## Last review round

Five defects found by looking at the rendered screenshots were fixed and re-checked the same way: the empty
band under the bottom bar, the English Gregorian date, the doubled city in the prayer subtitle, the clipped
qibla subtitle, and bronze tonal buttons.


## Language conversion count

| Screen | State |
| --- | --- |
| Bottom bar labels | converted |
| First-run welcome | converted (English render verified) |
| Prayer | converted |
| Home, Listening, Library, Settings, Azkar, Qibla, Downloads, Radio, Quran reader, adhan picker | converted |

Screens converted for the strings they own. Still Arabic in both locales: the shared component layer, which
holds most of the remaining text — HomeScreen 28 literals, PlayerComponents 26, AmbientPlayerComponents 21,
AyahImageShare 9, HomeMihrab 5, MihrabComponents 3 (about 90 strings) — plus a few composed format fragments
(prayer/azkar time-of-day lines, adhan "download once" size line, one reader page-header fragment). The
locale switch needs Android 13+ (no appcompat dependency).

## Not done

- Language switching is partial: bottom bar, welcome screen and prayer screen are converted; home, listening,
  library, settings, azkar, qibla, downloads, radio, the reader and the adhan picker are Arabic-only, and the
  locale switch needs Android 13+ (no appcompat dependency). Old note kept for context: the interface strings are Arabic-only, so the existing language control affects
  formatting, not text. Doing it properly means extracting every string into `values/` and `values-en/`.
- Sharing an ayah as an image (the reader shares ayah text today).
- The bespoke listening-mixer and qibla-dial mockup layouts; they use their previous drawing recoloured by
  the tokens.
- (done) Vector widget icons and a minimum resize guard, with renders at three sizes.
- Large-screen two-pane is done for the Quran tab (list + reader); the listening tab is still single-pane
  on wide screens.

## How to build

```bash
./gradlew :app:assembleDebug          # debug, unminified
./gradlew :app:minifyReleaseWithR8    # R8 only, then:
./gradlew :app:assembleRelease        # minified release APK
```

`CHANGELOG.md` has the item-by-item detail and the real-device test list.

## 2026-12-17 11:45 (round: floating bar + scene link)
- Floating nav bar `ui/components/AnisFloatingNavBar.kt`: 12dp insets, 64dp tall, r28, 40dp float, glass rgba(6,25,20,.64), cream 12% hairline, 22dp icons / 10sp labels, emerald glow (#1FA87C @ .34, 72% of 22dp) travelling 220ms, press 0.94 no ripple, reduced motion honoured (animator duration scale 0).
- Five slots: Home, Listen, Prayer, Library, Favourites. New `AnisRoute.Favourites` + `ui/screens/FavouritesScreen.kt` (fav surahs, saved ayahs, fav azkar, fav radios). Quran and Azkar stay reachable from home shortcuts and library tabs.
- Scene link: `ListeningScene` enum (rain/sea/mountains/clouds/desert/night), six `res/drawable-nodpi/scene_*.webp`, `listeningScene` preference + `updateListeningScene`, gold scene pill at the top start edge, floating picker panel above the bar (3x2 thumbnails, gold ring + check), 400ms crossfade.
- Listening cluster lifts 104dp (sheet said 92; at 92 the action labels were clipped by the bar).
- Transport glyphs swap under RTL so previous points right (brief §3). Favourite is a drawn five-point star (the icons jar has no StarBorder).
- Tests run in `ar-rSA-w393dp-h852dp-xxhdpi`; screenshots `Anis20-listening-v6.png`, `Anis20-scene-picker.png`, `Anis20-listening-sea.png`.
- Release APK: /downloads/Anis-2.0-v6.apk, 17,874,655 bytes, sha256 04b2f0b1...
- Still open: licences page entry for the six scene photos; string extraction (home 28, PlayerComponents 26, AmbientPlayerComponents 21, AyahImageShare 9, HomeMihrab 5, MihrabComponents 3).

## 2026-12-17 11:53 (round: corrections + new four-screen brief)
- Bar third label now المكتبة via new string `nav_library_bar` (bar/rail only; LibraryScreen keeps `nav_library` = مكتبتي).
- Licences page: six scene credits complete (rain NPS/Diane Renkin PD, sea Artem Nikiforov CC0, mountains GlacierNPS PD, clouds Nathan Walker CC0, desert Great Sand Dunes NP PD, night Nathan Anderson CC0); `sceneCredits()` in AdhanCreditsPage.kt, CC0 rows link the CC0 deed, cards fillMaxWidth.
- APK rebuild NOT done: gradle daemon killed twice during R8 (memory). Compile + full test suite green. Next run: build APK first.
- NEW BRIEF (11:50): build home, prayer, library, azkar to /downloads/anis-{home,prayer,library,azkar}-v9-*.png. Order home first, screenshot beside anis-home-v9.png before prayer. Assets in /downloads: mosque-edba6bed.svg, card-ornament-4a134810.svg, cover-crescent-0309688c.svg, cover-arch-9a366219.svg, cover-star-65236c70.svg, cover-ring-204f003d.svg (convert to vector drawables).
- Rules: one emerald action per screen, gold for state only, content clears the floating bar, scene veil up rather than type down, ornament frame only on large cards (84dp rows and 112dp category cards get the hairline alone).

## 2026-12-17 12:10 (home v9 first pass)
- New `ui/screens/HomeV9.kt`: HomeV9Header (greeting + name + Hijri pill, name block opens settings via testTag home_settings_button), PrayerHeroCard (testTag home_prayer_card, home_countdown, home_prayer_times_pill), ContinueCard (home_continue_card/play), CoverGlyph(star/arch/crescent), WirdCard (home_wird_card).
- HomeScreen: replaced the old header/arch hero/listen+resume cards/picks/quick tiles with the v9 block; kept services grid, khatmah, daily ayah/zikr, reciters, recent below.
- `displayName` preference added (default حمزة).
- Screenshot: Anis20-home.png (captured at the start of opensListeningScreenAndCaptureActualPixels); comparison /downloads/home-v9-compare.png.
- Open fixes: prayer card gradient + height (pill clipped), mosque scale/glow, vertical rhythm so wird clears the bar, city should come from prayer data not settings.cityName, remove the glass octagon pattern on home, decide Compose-drawn covers vs SVG vector drawables.
- Then: build APK with home, then prayer, library, azkar.

## 2026-12-17 12:24 (home v9 second pass + APK)
- Covers now real vector drawables: res/drawable/cover_{star,arch,crescent}.xml (aapt radial gradients, 9dp gold lattice, bottom glow, glyph); ic_mosque_silhouette.xml added (tintable).
- Prayer card: 272dp, gradient #1C674B→#0E4635→#08291F, mosque at 44% width bottom-end with dome glow, أوقات الصلاة pill aligned BottomEnd, city from prayer data.
- Home veil: near-opaque #04100C gradient over the glass backdrop, pattern gone; gaps 12dp, continue card 96dp, covers 104dp.
- APK: /downloads/Anis-2.0-home.apk, 17,881,599 bytes, sha256 591bca7a… (release R8 now takes ~8.5 min).
- Next: countdown block position/city spacing, wird card clearing the bar, then prayer to anis-prayer-v9.png.

## 2026-12-17 12:49 (new cover artwork + home v9 accepted layout)
- Covers replaced by the user's PNGs: res/drawable-xhdpi + drawable-xxhdpi cover_{crescent,arch,star}.png (232/348px = 116dp); the three vector drawables are deleted. No mask/scrim/overlay/shadow; drawn at 116dp home, 62dp mini player (crescent radio / arch recitation / star otherwise), 60dp in library rows when that screen is built.
- Prayer card 250dp, countdown centred via align(CenterEnd), arch card TopStart, أوقات الصلاة pill BottomEnd; continue card 88dp; gaps 12dp; wird card now ends above the bar on a 412x915 frame.
- Test qualifiers now ar-rSA-w412dp-h915dp-xxhdpi (same frame as the renders).
- APK: /downloads/Anis-2.0-covers.apk, 19,089,586 bytes (18.2 MB), sha256 dc914cc7…; release build now ~8.5 min.
- Next: prayer to anis-prayer-v9.png + comparison, then library (with 60dp covers) and azkar.
