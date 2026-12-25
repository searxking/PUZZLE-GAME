============================================================
SEARX PUZZLE GAME — DELIVERABLES OVERVIEW
============================================================

Package Name: com.aistudio.searxpuzzle.qzvrkt
Launcher Label: Searx Puzzle
Version: 1.0.0 (versionCode = 1)
Offline Photo Library: 18 bundled WebP photos (9 Animals + 9 Humans)
Android Permissions: ZERO android.permission.* permissions

INCLUDED IN THIS FOLDER (VERIFIED):
------------------------------------------------------------
Play_Store_Assets/
  - App_Icon_512x512.png          (512x512 RGBA PNG, exact Play Console spec)
  - Feature_Graphic_1024x500.png  (1024x500 RGB PNG, exact Play Console spec)
  - Collection_Showcase_8x.png    (Real montage of 8 bundled puzzle photos)
  - Phone_Screenshots/            (Add 2-8 screenshots captured from device/emulator)
  - Tablet_Screenshots/           (Optional tablet screenshots, 7-inch & 10-inch)

Privacy_Policy/
  - privacy-policy.html           (Ready to host on HTTPS for Play Console URL)

Documentation/
  - README.txt                    (This file)
  - STORE_LISTING.txt             (Title, Short/Full Desc, IARC, Data Safety answers)
  - RELEASE_NOTES.txt             (en-US release notes <= 500 chars)
  - BUILD_INSTRUCTIONS.txt        (How to open, run, and build in Android Studio)
  - SIGNING_GUIDE.txt             (How to generate a real .jks & build signed AAB/APK)
  - TESTING_REPORT.txt            (Honest log of tests & manifest verification run)
  - PRE_LAUNCH_CHECKLIST.txt      (Remaining manual steps required for Play Console)

Debug_APK/
  - SearxPuzzle-debug.apk         (Real installable debug APK built from this project)

Release_APK/
  - SearxPuzzle-release.apk       (15 MB, V2-signed release APK, verified via apksigner)

Release_AAB/
  - SearxPuzzle-release.aab       (15 MB, signed Android App Bundle for Play Console)

Signing_Keystore/
  - searx-puzzle-upload.jks       (2048-bit RSA upload keystore, alias: upload, valid until 2054)
    NOTE: Passwords are NOT stored in any project file for security. Save the
    password provided in chat inside a private password manager and back up
    the .jks file offline in two safe locations.

NOTE ON PROJECT SOURCE:
The complete Android Studio Kotlin + Jetpack Compose project lives at the root
of this workspace (app/, gradle/, build.gradle.kts, settings.gradle.kts).
Use AI Studio's "Export ZIP" or "GitHub" option to download the full source.
