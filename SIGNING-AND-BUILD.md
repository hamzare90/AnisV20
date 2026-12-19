# Anis 2.0: build and signing

This document is the build recipe for this source tree. No keystore and no credentials ship with
the code: signing is configured from the environment, so a clean checkout builds without any key
and anyone can supply their own.

## Toolchain

- JDK 21 for the Android build.
- Android SDK with Platform 36.1 and Build Tools 36.0.0.
- `ANDROID_HOME` must point at the SDK. There is no `local.properties` in this project on purpose,
  so the SDK path comes from the environment.
- Gradle comes from the wrapper (`gradle/wrapper`), Gradle 9.3.1.

## Release APK

```
export JAVA_HOME=<jdk21>
export ANDROID_HOME=<android-sdk>
export PATH="$JAVA_HOME/bin:$PATH"
# Signing: point these at your own key (see "Signing" below). Omit them for an unsigned build.
export KEYSTORE_PATH=<path to your .jks>
export STORE_PASSWORD=<store password>
export KEY_PASSWORD=<key password>

bash gradlew :app:assembleRelease \
  -x :app:lintVitalAnalyzeRelease -x :app:lintVitalReportRelease \
  -x :app:lintVitalRelease -x :app:produceReleaseComposeMapping \
  -x :app:mergeReleaseComposeMapping \
  -Dorg.gradle.jvmargs='-Xmx1200m -XX:MaxMetaspaceSize=400m -Dfile.encoding=UTF-8' \
  --no-configuration-cache --console=plain
```

- Output: `app/build/outputs/apk/release/app-release.apk`, applicationId `com.anis.islamic`,
  versionCode 8, versionName 2.0, minSdk 24, targetSdk 36.
- The `-x` flags skip lint-vital and the Compose group mapping. On a machine with network access
  drop them; the build then also runs lint.
- `-x :app:mergeReleaseComposeMapping` is needed when the Kotlin compile comes from the Gradle build
  cache: the cached compile does not write `compose-mapping.txt`, and the merge task then fails on a
  missing input.
- On a small machine (about 2 GB of RAM) use `-Xmx1050m -XX:MaxMetaspaceSize=380m --max-workers=1`.
  R8 is the memory-hungry step and the Gradle daemon gets killed if the heap is set too high for the
  box. Do not add `-XX:TieredStopAtLevel=1` or `-XX:+UseSerialGC` when the Kotlin compile is not
  already cached: with those flags the Kotlin compiler fails with
  `NoSuchMethodException: java.lang.invoke.MethodHandle.linkToStatic`.
- The release build takes about 5 minutes with a warm compile and about 8 from cold.

## Tests

```
bash gradlew :app:testDebugUnitTest -Danis.screenshot.dir=./screenshots \
  -Dorg.gradle.jvmargs='-Xmx800m -XX:MaxMetaspaceSize=360m -Dfile.encoding=UTF-8' \
  --no-configuration-cache --max-workers=1 --console=plain
```

- 36 tests, including Robolectric renders of every screen.
- The screenshot tests write PNGs into the directory given by `anis.screenshot.dir`. The property
  must reach the forked test JVM; if it does not, add it with an init script instead:
  `allprojects { tasks.withType(Test).configureEach { systemProperty "anis.screenshot.dir", "<dir>" } }`
- On a small machine cap the test worker heap (`maxHeapSize = "380m"` in the same init script) or the
  Gradle daemon gets killed.

## Signing

- This tree contains no keystore. `app/build.gradle.kts` reads `KEYSTORE_PATH`, `STORE_PASSWORD` and
  `KEY_PASSWORD` from the environment; the fallback path `${rootDir}/my-upload-key.jks` is a
  placeholder that does not exist in a clean checkout.
- With no key supplied, `:app:assembleRelease` builds everything up to signing and then fails at
  signing, which is expected. `:app:assembleDebug` produces an unsigned debug APK; the debug signing
  config only applies when a `debug.keystore` exists at the project root.
- To build an installable release with your own key:

```
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
export KEYSTORE_PATH=$PWD/my-upload-key.jks STORE_PASSWORD=<yours> KEY_PASSWORD=<yours>
```

- Android only installs an update over an existing app when the signing certificate matches. The
  builds installed on the test device so far were signed with a project test key that is
  deliberately kept out of this archive, so a build signed with a new key needs the old app
  uninstalled first, which wipes app data. Keep one key for the life of a test install.
- `*.jks` and `*.keystore` are in `.gitignore`. Never commit a keystore, and never commit the
  passwords.
- This is not a Play Store setup. A Play release needs its own upload key, kept outside the
  repository, plus Play App Signing.
