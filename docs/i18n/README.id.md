# CornerBell — Musik-Aman Tinju, Muay Thai & Timer Kombo MMA

**CornerBell** (`com.northfield.cornerbell`) adalah konsol interval Android Darkroom Studio yang dibangun dengan Kotlin, Jetpack Compose, Material 3, Room, DataStore, dan Glance.

## Kapasitas Utama
- **AudioFocus Ducking Aman Musik (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`)**: Mengumumkan bel round kuningan, peringatan klaper kayu 10 detik, bel tempo, dan panggilan kombo suara tanpa membisukan atau merusak pemutaran musik Spotify.
- **Kanvas Cincin Round Radial Ramah Sarung Tangan**: Dial telemetri konsentris dengan busur bel tempo tersinkronisasi pulsa, ticker teleprompter kombo pukulan rantai Markov, dan kontrol sarung tangan ketuk di mana saja.
- **Matriks Linimasa Round**: Pembuat round kustom untuk preset Tinju, Muay Thai, MMA, Heavy Bag, dan Shadowboxing.
- **Pelatih Kamp Pertarungan AI (`gemini-2.5-flash`)**: Menghasilkan timer round terstruktur dan dek kombo berbobot sikap dari catatan sparing (dengan fallback deterministik offline).
- **Catatan Kamp & Ekspor Kesiapan**: Riwayat Room offline, ekspor CSV (aman formula), cadangan/pemulihan JSON, dan laporan PDF Kesiapan siap pelatih.
- **Superpower Android Asli**: Foreground Service dengan Kontrol Notifikasi Media Layar Kunci, Ubin Pengaturan Cepat, Pintasan Aplikasi, dan Widget Beranda Glance Glance.

## Bangun Dari Sumber
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Privasi & Lisensi
- Tanpa iklan, tanpa pelacak iklan pihak ketiga, timer inti 100% offline.
- Dilisensikan di bawah Apache-2.0 — Northfield Software LTD (`support@northfieldsoftware.co.uk`).
