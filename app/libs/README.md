# AndroidX Material Icons Extended

`anis-material-icons-extended-1.7.0.jar` preserves the unmodified icon classes used by Anis from Google's AndroidX Material Icons Extended Android 1.7.0. A local subset avoids packaging the entire icon catalog in an unshrunk debug APK. The existing separate Material Icons Core dependency is unchanged.

Upstream: https://dl.google.com/dl/android/maven2/androidx/compose/material/material-icons-extended-android/1.7.0/material-icons-extended-android-1.7.0.aar

Android Open Source Project, Apache License 2.0 (see `AndroidX-APACHE-LICENSE.txt`). The only change is removing unused entries from the upstream compiled library. To update the icon subset after adding imports, download the upstream AAR at the URL above and run `python3 scripts/subset-material-icons.py /path/to/downloaded.aar` from the project root. Review the checked-in JAR and run the debug build.
