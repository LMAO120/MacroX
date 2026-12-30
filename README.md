# MacroX — Android project

MacroX is a starter Android automation app with a minimal UI, Accessibility-based tap execution, and OpenCV template matching.

## Implemented in this starter
- Choose an image template from the device using the system document picker.
- Persist the selected image URI.
- Enable the MacroX Accessibility service from Android Settings.
- Capture the active display (Android 11 / API 30+) and search for the selected image with OpenCV template matching.
- Tap the center of a match when confidence is at least 0.88, with a 1.2 second click cooldown.
- Start / stop controls.

## Build APK
1. Open this folder in Android Studio (Hedgehog or newer).
2. Install Android SDK Platform 35 and a compatible JDK (17).
3. Allow Gradle sync and wait for dependencies to download.
4. Choose Build → Build Bundle(s) / APK(s) → Build APK(s).
5. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## First run
1. Install the debug APK.
2. Open MacroX → Buka pengaturan Accessibility → enable MacroX.
3. Return to MacroX, choose a small, distinctive target image, then tap Start.
4. Stop automation from MacroX.

## Important limitations / safety
- Screen matching is currently full-screen, exact-template matching. For best results, use a tightly cropped target image with the same appearance and scale as on screen.
- Android 11+ is required for the screenshot-based image recognition loop. On Android 8–10, the UI opens but image scanning is unavailable.
- This starter does not yet include a visual macro timeline, recorded multi-step gestures, conditional branches, OCR, floating overlay, or multi-template profiles. Those are suitable next modules.
- Accessibility permission is powerful. Enable it only for this app build you trust, and stop automation before switching to sensitive apps. MacroX performs only the actions configured by the user.
- Some apps and games block screenshots or automated gestures. Respect each app's terms and anti-cheat rules.

## Build APK tanpa Android Studio (HP saja)

Project ini menyertakan workflow GitHub Actions di `.github/workflows/build-apk.yml`.

1. Ekstrak ZIP di HP.
2. Buat repository baru di https://github.com/new (misalnya `MacroX`).
3. Upload **isi folder project** ke repository (termasuk folder tersembunyi `.github`; pastikan workflow berada di `.github/workflows/build-apk.yml`), lalu commit ke branch `main`.
4. Buka tab **Actions** pada repository, pilih **Build MacroX APK**, lalu tekan **Run workflow** jika belum berjalan otomatis.
5. Tunggu sampai job selesai dengan tanda hijau.
6. Buka hasil run, scroll ke bagian **Artifacts**, lalu unduh `MacroX-debug-apk`. Ekstrak ZIP artifact untuk mendapatkan `app-debug.apk`.
7. Buka APK di HP dan izinkan instalasi dari sumber tersebut jika Android meminta.

Build dilakukan di runner GitHub, bukan di HP. Repository publik/private mengikuti kuota dan kebijakan GitHub Actions.
