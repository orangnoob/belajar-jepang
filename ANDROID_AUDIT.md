# Android Conversion Audit — nihongo

Source: `Jepang.html` in the `main` branch of `orangnoob/belajar-jepang`.
Target: Android application in `android/`, preserving the existing web application as the source of truth.

## Audit result

The source is a single-page Indonesian learning application (HTML, CSS, and JavaScript; approximately 277 KB at audit time). The conversion must package the original page locally in Android WebView rather than rewrite its learning logic.

### Feature inventory

- Dashboard, learning path, progress dashboard, settings, help, notifications, profile, and global search.
- JLPT N5–N1 and JFT-Basic learning levels, lessons, categories, and lesson quizzes.
- Hiragana, Katakana, dakuten/handakuten, kana pronunciation, vocabulary dictionary, kanji, grammar, and idioms.
- Practice drills, flashcards, spaced repetition, review sessions, dictation, sentence building, listening/pronunciation, and situational practice.
- Timed mock tests, question navigation/palette, flags, scoring, answer review, retry/wrong-answer practice, and downloadable history.
- Language lab, freehand writing canvas, HanziWriter stroke animation and stroke-order quiz.
- XP, daily goal, streak, achievements, completed lessons, known cards, SRS schedule, and practice history.
- User settings, sound toggle, progress JSON export/import, reset, and undo notifications.

## Runtime and persistence dependencies

- Progress is stored in browser `localStorage` under the app's existing storage key. Android WebView must enable DOM storage and retain the same WebView data directory across app updates.
- Audio effects use Web Audio API.
- Pronunciation uses `SpeechSynthesisUtterance` with `ja-JP`.
- Kanji stroke data uses HanziWriter 3.5 from jsDelivr.
- Fonts are loaded from Google Fonts; HanziWriter and its stroke data require network access unless explicitly bundled in a later offline-packaging phase.
- Export/import uses browser Blob downloads and the HTML file input. Android must bridge downloads and file picking to native Android APIs.
- The page uses canvas, pointer/touch events, keyboard shortcuts, responsive layouts, and browser dialogs/modals.

## Android compatibility requirements

1. Keep the original `Jepang.html` logic and UI intact; package it as an app asset.
2. Enable JavaScript, DOM storage, file access for local assets, and mixed-content policy only as narrowly as required.
3. Implement WebChromeClient file selection for JSON restore.
4. Implement a safe download bridge for Blob-based JSON exports and history text downloads.
5. Handle Android back navigation, external links, app lifecycle, and status/navigation bars.
6. Do not clear WebView storage during launches or upgrades.
7. Preserve network access for the current CDN dependencies. Fully offline use is not claimed until dependencies and HanziWriter stroke data are bundled and tested.

## Verification checklist

- [ ] Release APK compiles on GitHub Actions.
- [ ] All primary navigation destinations open.
- [ ] Search, lessons, drills, flashcards, mock tests, and answer review work.
- [ ] Kana and Japanese pronunciation work on a device with Japanese TTS voice support.
- [ ] Kanji freehand canvas works; HanziWriter network/data fallback is visible when offline.
- [ ] Progress persists after force-close/relaunch and app update.
- [ ] JSON export downloads a valid backup; JSON import restores it.
- [ ] History text export works.
- [ ] Android back button and file picker work.
- [ ] Layout is checked on narrow Android screens and gesture navigation.

## Release automation

Follow the repository conventions from `orangnoob/keeplife-android`: Java 17, Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, release APK, SHA-256 output, Actions artifact, and GitHub Release attachment. For this repository, Android build triggers are scoped to `android/**` and the workflow itself; successful pushes to `main` publish a generated build tag as the latest release.
