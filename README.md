# MUSE MULTI MANAGER — Prototipe .apk 1 Slot Login Asli

Prototipe Android paling kecil untuk membuktikan login asli di website Muse
lewat WebView, sebelum fitur lengkap (Manager, Kantor/division, Skill List,
Skill Transfer, Broadcast, Muse Talk, proxy per akun) dipindahkan dari
Space 03 Multi Akun Manager.

## Isi prototipe

- 1 slot akun: WebView layar penuh membuka https://muse.ai
- Login dilakukan pengguna langsung di halaman resmi Muse.
  Aplikasi TIDAK menyimpan password atau kode OTP dan tidak punya
  kolom password sendiri.
- Cookie sesi disimpan (CookieManager + flush) agar tetap login
  setelah aplikasi ditutup dan dibuka lagi. Ini inti ujinya.
- Toolbar: judul, tombol Muat Ulang, tombol Reset Slot
  (hapus cookie/cache/storage slot, dengan konfirmasi), status alamat.
- JavaScript + DOM storage aktif, third-party cookie diizinkan,
  penanda "; wv" pada user-agent dihapus, unggah file, unduhan,
  pop-up login, dan tombol Back WebView ditangani.
- Izin hanya INTERNET dan ACCESS_NETWORK_STATE.
- Tanpa VPN (sudah dihapus dari rencana) dan belum ada proxy;
  proxy per akun beda negara adalah tahap berikutnya.

## Cara build

Butuh JDK 17 dan Android SDK (platform 34, build-tools 34).

Pilihan A — Android Studio:
1. Ekstrak ZIP, buka folder ini di Android Studio (Open).
2. Tunggu Gradle sync. Bila diminta, biarkan Android Studio
   membuat/memperbaiki Gradle wrapper.
3. Build > Build APK(s). Hasil debug APK ada di
   app/build/outputs/apk/debug/app-debug.apk

Pilihan B — command line (bila Gradle terpasang):
1. `gradle wrapper --gradle-version 8.7` (sekali, membuat gradlew)
2. `./gradlew assembleDebug`
3. APK: app/build/outputs/apk/debug/app-debug.apk

Catatan: ZIP ini sengaja tidak menyertakan gradle-wrapper.jar dan
gradlew; Android Studio atau perintah `gradle wrapper` di atas
membuatnya. Versi: Android Gradle Plugin 8.5.2, Gradle 8.7,
compileSdk/targetSdk 34, minSdk 26, Java 17, tanpa dependensi eksternal.

## Cara install dan uji di HP

1. Salin app-debug.apk ke HP, install (izinkan install dari sumber ini).
2. Buka MUSE MULTI MANAGER, login di halaman resmi Muse yang tampil.
3. Uji sesi: tutup aplikasi (hapus dari recent apps), buka lagi.
   Berhasil bila langsung masuk tanpa login ulang.
4. Uji Reset Slot: tekan Reset Slot > Ya, Reset.
   Berhasil bila kembali ke halaman login.
5. Laporkan hasil langkah 3 dan 4, plus tangkapan layar bila ada
   captcha/verifikasi atau halaman menolak WebView.

## Tahap berikutnya setelah login terbukti

1. Slot 2 dan 3 dengan profil WebView terpisah
   (cookie/storage sendiri per slot).
2. Proxy per akun beda negara: Akun 1 Amerika Serikat,
   Akun 2 Brazil, Akun 3 Singapura.
3. Pindahkan fitur Space: Manager, Kantor/division, Skill List,
   Skill Transfer, Broadcast, Muse Talk.
