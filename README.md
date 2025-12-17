# 🧶 Aithreey Multimedia Studio

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=android&logoColor=white)
![ExoPlayer](https://img.shields.io/badge/Media3%20ExoPlayer-FF0000?style=for-the-badge&logo=youtube&logoColor=white)

> **Aplikasi Multimedia Android dengan sentuhan aesthetic Aithreey Studio.** > Dikembangkan untuk Praktikum Mobile Programming #8 (Multimedia).

---

## 📖 Tentang Proyek

**Aithreey Multimedia Studio** adalah aplikasi Android berbasis **Jetpack Compose** yang mendemonstrasikan kemampuan pengelolaan multimedia tingkat lanjut. Aplikasi ini tidak hanya berfungsi secara teknis, tetapi juga didesain dengan antarmuka (UI) yang *clean*, *soft*, dan *cozy* menggunakan palet warna khas Aithreey Studio (Dusty Pink & Cream).

### ✨ Fitur Utama

#### 📸 1. Kamera & Galeri (Advanced)
* Mengambil foto langsung dari kamera.
* Memilih foto dari galeri perangkat.
* **Smart Gesture:** Fitur *Pinch-to-Zoom* dan *Pan* (geser) pada preview foto.
* Menyimpan hasil foto secara permanen ke Galeri HP (Scoped Storage).
* **Anti-Amnesia:** Foto tetap tersimpan meskipun layar dirotasi (*Landscape/Portrait*) menggunakan `ViewModel`.

#### 🎥 2. Video Player & Recorder
* Merekam video dan menyalinnya ke penyimpanan internal aplikasi.
* Memutar video menggunakan **ExoPlayer (Media3)**.
* **Interactive Player:** Mendukung *Zoom* dan *Geser* saat video sedang diputar.
* Custom UI Controller yang aesthetic.

#### 🎙️ 3. Audio Recorder & Player
* Merekam suara (Voice Note) dengan format `.mp4/aac`.
* Menampilkan daftar hasil rekaman dengan durasi dan ukuran file.
* **Music Player UI:** Pemutar musik dengan *seek bar*, *playlist support*, dan visualisasi album art yang menarik.
* Fitur ganti lagu otomatis dari playlist.

---

## 🎨 Tampilan Aplikasi (UI Showcase)

| Home Screen | Audio Recorder | Music Player |
|:-----------:|:--------------:|:------------:|
| <img src="screenshots/home.jpg" width="200" /> | <img src="screenshots/recorder.jpg" width="200" /> | <img src="screenshots/player.jpg" width="200" /> |

| Camera Preview | Zoom & Pan | Video Player |
|:--------------:|:----------:|:------------:|
| <img src="screenshots/camera.jpg" width="200" /> | <img src="screenshots/zoom.jpg" width="200" /> | <img src="screenshots/video.jpg" width="200" /> |

> *Catatan: Tampilan didominasi warna Soft Pink (#E5989B) dan Cream Background (#FFFDF5).*

---

## 🛠️ Teknologi yang Digunakan

* **Language:** Kotlin
* **UI Toolkit:** Jetpack Compose (Material3)
* **Architecture:** MVVM (Model-View-ViewModel)
* **Media:**
    * `androidx.media3:media3-exoplayer` (Video/Audio)
    * `MediaStore` API (File Management)
    * `Camera Intent` & `ActivityResultLauncher`
* **Image Loading:** Coil
* **Navigation:** Jetpack Navigation Compose

---

## 🧑‍💻 Author

**Aisyah Safitri** Mahasiswa Teknologi Informasi  
NIM: `230104040117`  
Project: Praktikum Mobile Programming 2025

---
*Crafted with ❤️ and 🧶 by Aithreey Studio*