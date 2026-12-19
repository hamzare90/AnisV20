# Anis update for your repository (overlay)

Apply: unzip this archive at the root of your Aniis repository, overwriting when asked.
Nothing here is a full project replacement: every file in the archive is either a file your
repository does not have yet, or a file this update changes. Files not in the archive are
untouched, including all of your binary assets.

versionCode: 9 (was 1). versionName: 1.0, exactly as your repository has it.
Nothing else in the build config was changed beyond what the update needs.

## Your binary assets are not in this archive

The archive deliberately does not carry, and will not overwrite:
- app/src/main/res/font/amiri.ttf, cairo.ttf, ibm_plex_sans_arabic.ttf, scheherazade_new.ttf, tajawal.ttf
- app/src/main/res/mipmap-*/ic_launcher.png and ic_launcher_round.png (all 5 densities)
- app/src/main/res/drawable/anis_launcher_icon_1797324979176.jpg
- app/src/main/res/drawable/img_ambient_{birds,fire,ocean,rain,waterfall}_*.jpg
- app/src/main/res/drawable/img_anis_hero_pattern.jpg
- app/src/main/res/drawable/img_anis_logo_1797429141420.jpg
- gradle/wrapper/gradle-wrapper.jar

Your copies of those stay exactly as they are. The update's code refers to them by resource
name, so it works with your files.

## Resource-name collisions (resolved in your favour)

The newer tree carries some of the same artwork converted to .webp. Shipping both would be a
duplicate-resource build error, so those .webp files were dropped and your .jpg files kept:
anis_launcher_icon_1797324979176, img_ambient_birds_1797427689927, img_ambient_fire_1797427688244,
img_ambient_ocean_1797427687935, img_ambient_rain_1797427686036, img_ambient_waterfall_1797427688036,
img_anis_hero_pattern, img_anis_logo_1797429141420.
Effect: those eight images are your existing artwork, not the converted copies. If the newer
artwork matters to you, rename the .webp files before adding them.

## Your own edits

Your repository is at versionCode 1 / versionName 1.0. The update comes from a tree that reached
versionCode 8 / versionName 2.0, so the two are 17 versions apart and the update rewrites most of
the app's source files. Any edit you made inside a file this archive overwrites is superseded by
the archive. The 94 modified files are listed in FILES-CHANGED.txt so you can check the ones you
worked on today. Where your file had something the newer tree does not, it is called out below.

## Files in your repository that this archive does not carry

- .github/workflows/blank.yml, .github/workflows/build-apk.yml: your CI, left as is.
- app/src/main/java/com/example/ui/components/ImmersiveAmbientSceneDialog.kt: the newer tree
  replaced this dialog with the ambient player's own scene handling. Delete this file after
  It still compiles next to the update (verified), so keep it or delete it; nothing in the
  update calls it.
- debug.keystore and local.properties: machine-specific, never shipped.

## What the update contains

Full Arabic/English string extraction, English prayer names, hijri line and city name, the
library, Quran tab, reciters, reader and ambient player screens translated, settings chips,
adhan picker and credits pages, weekday labels following the app language, the listening mixer
entry point and route, the reader title fix, the shortcut and favourite-star fixes, and the
مِحراب design work.
