# Nihongo — Android

Aplikasi Android untuk website pembelajaran bahasa Jepang **nihongo**, dibangun dengan Kotlin dan Android WebView.

## Prinsip konversi

- Website asli tetap menjadi sumber fitur dan logika pembelajaran.
- Salinan website dikemas sebagai `app/src/main/assets/index.html`; tidak ada materi atau alur latihan yang sengaja dihapus.
- WebView mengaktifkan JavaScript dan DOM storage agar aplikasi mempertahankan progres pada `localStorage`.
- File picker Android digunakan untuk impor backup JSON.
- Unduhan Blob dari browser (ekspor progres dan riwayat) diteruskan ke folder Downloads/Nihongo.
- Ikon aplikasi dan splash screen menggunakan identitas visual Nihongo.
- UI Android ditingkatkan khusus layar ponsel: bottom navigation, floating action button, dan bottom drawer sheet. Layout desktop website tetap dipertahankan.

## Fitur website yang dibawa

Dashboard dan progres; jalur belajar JLPT N5–N1 dan JFT-Basic; Hiragana/Katakana; kosakata dan kanji; tata bahasa dan idiom; latihan, flashcard, spaced repetition, dikte, susun kalimat, listening; mock test berwaktu; hasil dan riwayat; lab menulis; pengaturan; ekspor/impor/reset progres.

## Dependensi jaringan

Materi utama berjalan dari aset lokal. Website saat ini mengambil Google Fonts dan HanziWriter dari CDN. Karena itu, tampilan dan fitur HanziWriter tertentu memerlukan internet. Aplikasi belum diklaim sepenuhnya offline. Audio pelafalan bergantung pada dukungan Japanese Text-to-Speech di perangkat Android.

## Build lokal

Persyaratan: JDK 17 dan Android SDK 35.

```bash
cd android
gradle --no-daemon assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

Workflow `.github/workflows/android.yml` mengikuti pola proyek `orangnoob/keeplife-android`:

- Java 17, Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21.
- Build release APK pada PR dan push ke `main`.
- Trigger push dibatasi ke perubahan `android/**` atau workflow Android.
- APK disimpan sebagai Actions Artifact.
- Setiap build sukses pada `main` membuat GitHub Release baru dan mengatur release tersebut sebagai **Latest**; APK dilampirkan langsung.
- Nama file APK: `Nihongo-0.2.0-build-N.apk`; tag: `nihongo-v0.2.0-build.N`.

APK CI saat ini ditandatangani dengan debug keystore untuk instalasi dan pengujian sideload, bukan distribusi Play Store. Gunakan keystore privat dan GitHub Actions Secrets sebelum rilis produksi.
