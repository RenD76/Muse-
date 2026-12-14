# MUSE MULTI MANAGER v0.2

Fitur Space **03 Multi Akun Manager** kini ada di APK, bukan hanya login WebView.

Package sama seperti v0.1 (`com.rens.musemultimanager.proto`), versionName 0.2,
versionCode 2, jadi bisa diinstall sebagai update di atas v0.1.
minSdk 28 (Android 9+) karena isolasi direktori data WebView per slot
membutuhkan API 28.

## Fitur

- **Beranda (Akun)**: header MUSE MULTI MANAGER, kartu Akun 1 (Manager Utama,
  Proxy Amerika Serikat 🇺🇸), Akun 2 (Member, Brazil 🇧🇷), Akun 3 (Member,
  Singapura 🇸🇬), label PERCOBAAN. Tombol **Buka Slot** dan **Hapus**
  (dialog konfirmasi besar; Manager tidak bisa dihapus sebelum ganti Manager).
  Tidak ada tombol Edit di kartu. **Tambah Akun** (nama + email) jadi Member
  di division Kantor.
- **3 slot WebView terisolasi**: tiap slot activity dan proses terpisah
  (`:slot1`, `:slot2`, `:slot3`) dengan direktori data WebView sendiri,
  jadi cookie/sesi login tiap akun tidak tercampur. Login hanya di halaman
  resmi muse.ai; aplikasi tidak menyimpan password/OTP. Toolbar slot:
  nama akun, Muat Ulang, Reset Slot (konfirmasi, hapus cookie/storage).
  File chooser, download, pop-up login, dan tombol Back seperti v0.1.
  Akun tambahan di luar 3 akun awal memakai bergiliran salah satu dari
  3 profil slot yang ada.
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

1. Install APK v0.2 di atas v0.1.
2. Buka Slot Akun 1, login akun Muse pertama di halaman resmi.
3. Kembali, buka Slot Akun 2, login akun berbeda — pastikan tidak ikut
   login sebagai akun pertama.
4. Tutup aplikasi sepenuhnya (hapus dari recent apps), buka lagi, periksa
   tiap slot tetap login dengan akunnya masing-masing.
5. Uji Reset Slot di satu slot: hanya slot itu yang logout.
6. Uji fitur lokal: Broadcast ke Akun 2/3, Skill Transfer kategori
   Video & Konten ke Akun 2, ganti Manager (verifikasi password lokal),
   isi proxy lalu Uji format, chat di Muse Talk dan # Kantor.

## Build

GitHub Actions (`.github/workflows/build-apk.yml`) build `assembleDebug`
dengan JDK 17 + Gradle 8.7, menghasilkan `muse-multi-manager-0.2.apk`
+ checksum sha256, dan menerbitkan Release `v0.2`.
Tanpa dependency eksternal; UI programmatic Java.
