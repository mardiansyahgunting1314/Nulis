<p align="center"><img src="docs/icon.png" width="112" alt="Ikon Nulis"></p>

<h1 align="center">Nulis</h1>

<p align="center">Aplikasi catatan Android yang sederhana, rapi, dan ramah.</p>

<p align="center">
  <img src="docs/list.png" width="230" alt="Daftar catatan">
  <img src="docs/editor.png" width="230" alt="Menulis catatan">
  <img src="docs/dark.png" width="230" alt="Mode gelap">
</p>

<p align="center"><img src="docs/tablet.png" width="560" alt="Nulis di tablet"></p>

## Fitur

- **Tersimpan otomatis**: cukup tulis lalu kembali, tanpa tombol simpan
- **Pencarian** di judul dan isi catatan
- **Sematkan** catatan penting di urutan teratas
- **Enam pilihan warna** untuk membedakan catatan
- **Hapus dengan aman**: ada tombol *Urungkan*
- **Bagikan** catatan ke aplikasi lain
- **Mode gelap** mengikuti pengaturan ponsel
- **Ponsel dan tablet**: satu aplikasi, tata letak menyesuaikan lebar layar
- **Bahasa Indonesia dan Inggris**: mengikuti ponsel, atau pilih sendiri di intro dan halaman Tentang
- **Offline**: tanpa akun, tanpa login, dan tanpa izin internet. Jika backup Android di ponselmu aktif, Android dapat menyimpan salinan catatanmu ke akun Google-mu

## Pasang

Unduh APK dari [halaman Releases](https://github.com/mardiansyahgunting1314/Nulis/releases/latest), lalu buka di ponsel Android 5.0 atau lebih baru. Izinkan pemasangan dari sumber tidak dikenal bila diminta. Catatan dari v1.0.0 tetap ada setelah pembaruan.

## Untuk pengembang

Kotlin 1.9, Material 3, View Binding, dan SQLite. Butuh JDK 17 dan Android SDK 34.

```bash
./gradlew assembleDebug              # build untuk pengembangan
./gradlew testDebugUnitTest          # unit test
./gradlew connectedDebugAndroidTest  # test database, butuh perangkat atau emulator
./gradlew assembleRelease            # app/build/outputs/apk/release/app-release.apk
```

```
app/src/main/java/com/arboy/nulis/
├── MainActivity.kt   # Daftar dan pencarian catatan
├── data/             # Model, database, dan repository
└── ui/               # Intro, editor, halaman Tentang, pilihan bahasa, dan adapter daftar
```

### Tanda tangan rilis

Tanpa konfigurasi tambahan, build rilis ditandatangani dengan kunci debug lokal: cukup untuk pemakaian pribadi, tetapi tidak diterima Play Store. Untuk memakai kunci sendiri, buat `keystore.properties` di folder utama (berkas ini diabaikan git):

```properties
storeFile=nulis-release.jks
storePassword=...
keyAlias=nulis
keyPassword=...
```

## Pembuat dan lisensi

Dibuat oleh Mardiansyah Gunting, [github.com/mardiansyahgunting1314](https://github.com/mardiansyahgunting1314).

Open source, [lisensi MIT](LICENSE).
