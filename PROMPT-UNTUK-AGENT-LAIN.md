# Prompt untuk agent yang membantu build .apk

Salin teks di bawah ini saat memberikan ZIP ini ke agent lain:

---

Tolong build file .apk debug dari source code Android di ZIP ini
(MUSE MULTI MANAGER, prototipe 1 slot login WebView).

Ketentuan:
- Baca README.md di dalam ZIP dulu.
- Jangan mengubah perilaku aplikasi: 1 slot WebView membuka
  https://muse.ai, login di halaman resmi, tanpa menyimpan
  password/OTP, tanpa VPN, belum ada proxy.
- Bila Gradle wrapper belum ada, buat dengan
  `gradle wrapper --gradle-version 8.7` atau lewat Android Studio.
- Build dengan `./gradlew assembleDebug` (JDK 17, Android SDK 34).
- Perbaiki hanya error build bila ada, dan jelaskan perbaikannya.
- Kembalikan file app-debug.apk hasil build beserta ukuran dan
  sha256-nya, dan pastikan tanda tangannya valid
  (apksigner verify).
- Jangan meminta password, kode OTP, atau kredensial apa pun.
