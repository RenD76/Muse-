# MUSE MULTI MANAGER v0.3

Fitur Space **03 Multi Akun Manager** kini ada di APK, bukan hanya login WebView.

Package sama seperti v0.1/v0.2 (`com.rens.musemultimanager.proto`),
versionName 0.3, versionCode 3, jadi bisa diinstall sebagai update di atas
v0.2. **Mulai fresh/kosong**: tidak ada akun percobaan seed. Saat upgrade
dari v0.2, akun seed Akun 1/2/3 dihapus, beranda jadi kosong, dan slot
1/2/3 dibersihkan sebelum dipakai akun baru. Akun buatan sendiri yang
sudah ditambahkan di v0.2 tidak dihapus.
minSdk 28 (Android 9+) karena isolasi direktori data WebView per slot
membutuhkan API 28.

## Fitur

- **Beranda (Akun)**: header MUSE MULTI MANAGER, mulai **kosong** dengan
  keadaan "Belum ada akun". **+ Tambah Akun** (nama + email): akun pertama
  otomatis **Manager Utama**, akun berikutnya Member, semua masuk division
  Kantor. Kartu akun berisi tombol **Buka Slot** dan **Hapus** (dialog
  konfirmasi besar; Manager tidak bisa dihapus sebelum ganti Manager bila
  masih ada akun lain). Tidak ada tombol Edit di kartu. Broadcast nonaktif
  dengan pesan bila belum ada akun.
- **12 slot WebView terisolasi**: tiap slot activity dan proses terpisah
  (`:slot1` sampai `:slot12`) dengan direktori data WebView sendiri
  (`WebView.setDataDirectorySuffix`), jadi cookie/sesi login tiap akun
  benar-benar tidak tercampur. Setiap akun punya `slotIndex` unik yang
  persisten — tidak ada dua akun aktif berbagi profil. Login hanya di
  halaman resmi muse.ai; aplikasi tidak menyimpan password/OTP. Toolbar
  slot: nama akun + nomor slot, Muat Ulang, Reset Slot (konfirmasi, hapus
  cookie/storage). File chooser, download, pop-up login, dan tombol Back
  seperti v0.1.
- **Tambah Akun = login baru**: akun baru dialokasikan slot bebas terkecil
  dan slotnya langsung dibuka, sehingga yang tampil halaman login resmi
  Muse yang baru — bukan sesi akun lain. Slot bekas akun yang dihapus
  dibersihkan dulu (cookie, WebStorage, cache, history) sebelum halaman
  login dimuat. Batas **12 akun**; bila penuh, tambah akun ditolak dengan
  pesan agar menghapus akun dulu.
- **Navigasi bawah**: Akun, Monitor, Sessions, Settings.
- **Broadcast**: pilih akun tujuan, kirim pesan ke inbox lokal tiap akun,
  status terkirim per akun, Wake All.
- **Monitor / Sessions**: status lokal akun, mode jaga slot (toggle lokal).
- **Settings**: header MUSE MULTI MANAGER; slot Manager paling atas
  (nama akun + teks Manager + Ganti Manager dengan verifikasi password lokal);
  Chat Rooms: Muse Talk, # Kantor, + Tambah Division, Skill Transfer;
  Tools: Broadcast, Skill List, Members, Ecosystem/Activity Statistics
  dengan hitungan lokal; **UBAH PROXY AKUN ▼** tersembunyi default.
- **Proxy per akun**: form HTTP/SOCKS5, negara (nama negara saja di picker;
  bendera hanya di kartu beranda), host, port, username, password termasking,
  quick paste `host:port:username:password`, Simpan / Hapus proxy / Uji format.
  Proxy **tersimpan lokal saja** — routing proxy ke WebView menyusul dan
  belum aktif, jadi IP slot belum berubah. Tanpa VPN sama sekali.
- **Skill List**: skill Manager per kategori, seed 14 skill
  (Video & Konten 8, Karakter & Visual 5, Game 1) plus kategori lain;
  tambah/hapus skill.
- **Skill Transfer**: pilih member + kategori, preview, transfer semua skill
  kategori itu sekaligus tanpa duplikat, status learned per member.
- **Muse Talk & division**: chat lokal, ruang Kantor, tambah division
  (nama + anggota), edit/hapus division lewat tombol gear di ruangnya
  (division terakhir tidak bisa dihapus).
- Data persisten di SharedPreferences. UI gelap ungu-teal, compact.

## Yang masih lokal/demo

Broadcast, Muse Talk, Skill Transfer, status Monitor, mode jaga slot, dan
proxy adalah data lokal di HP ini — tidak mengirim apa pun ke akun Muse lain
dan tidak mengubah IP. Yang asli hanya login di halaman resmi Muse pada
tiap slot WebView.

## Cara uji

1. Install APK v0.3 di atas v0.2. Beranda harus **kosong fresh** (akun
   percobaan Akun 1/2/3 hilang), Settings menampilkan "Belum ada Manager —
   tambahkan akun pertama".
2. Tekan **+ Tambah Akun**, isi nama/email, tekan Tambah — akun pertama
   jadi Manager Utama dan slot barunya
   langsung terbuka dan harus menampilkan **halaman login resmi Muse yang
   baru** (toolbar menunjukkan nama akun baru + nomor slotnya, mis. Slot 1),
   bukan sesi login lama dari v0.2.
3. Login akun berbeda di slot baru itu. Kembali ke beranda, buka Slot
   Akun 1 dan slot akun baru bergantian — masing-masing tetap akunnya.
4. Tutup aplikasi sepenuhnya (hapus dari recent apps), buka lagi, periksa
   tiap slot tetap login dengan akunnya masing-masing.
5. Tambah akun kedua (Member), lalu hapus akun kedua dan tambah akun lagi:
   slot yang sama dipakai ulang
   tetapi harus tampil halaman login baru, bukan sesi akun yang dihapus.
6. Uji Reset Slot di satu slot: hanya slot itu yang logout.
7. Uji fitur lokal: Broadcast, Skill Transfer kategori Video & Konten ke
   Akun 2, ganti Manager (verifikasi password lokal), isi proxy lalu
   Uji format, chat di Muse Talk dan # Kantor.

## Build

GitHub Actions (`.github/workflows/build-apk.yml`) build `assembleDebug`
dengan JDK 17 + Gradle 8.7, menghasilkan `muse-multi-manager-0.3.apk`
+ checksum sha256, dan menerbitkan Release `v0.3`.
Tanpa dependency eksternal; UI programmatic Java.
