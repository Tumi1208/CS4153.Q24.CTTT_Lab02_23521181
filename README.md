# Lab 02 Android Projects

This folder now contains the three Android native projects that match the corrected assignment breakdown:

- `01-flappy-duc-phu-ai-site`
  - Flappy Đức Phú app
  - Uses `ducphu_profile.png` as the bird sprite
  - AI auto-play is enabled by default
  - Includes an in-app profile site screen with:
    - Huỳnh Lê Đức Phú
    - MSSV 23521181
    - I'm currently a UIT student

- `02-speech-translator`
  - Native Android speech-to-text translator
  - Uses microphone permission handling
  - Uses Android SpeechRecognizer for live transcript
  - Uses Retrofit to call LibreTranslate with MyMemory fallback

- `03-vietnamese-sentiment`
  - Native Android Vietnamese sentiment app
  - Uses Retrofit with a PhoBERT-compatible Hugging Face API flow
  - Falls back to a local heuristic when no token is provided so the emulator flow remains testable

## Tech stack

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Retrofit
- Coil
- Navigation Compose
- Basic MVVM

## Build APK

From each project folder:

```bash
./gradlew assembleDebug
```

APK outputs:

- `01-flappy-duc-phu-ai-site/app/build/outputs/apk/debug/app-debug.apk`
- `02-speech-translator/app/build/outputs/apk/debug/app-debug.apk`
- `03-vietnamese-sentiment/app/build/outputs/apk/debug/app-debug.apk`

## Install on emulator

Start an Android emulator from Android Studio first, then run inside each project:

```bash
./gradlew installDebug
```

At verification time, `adb devices` returned no connected emulator, so APKs were built successfully but not installed automatically.
