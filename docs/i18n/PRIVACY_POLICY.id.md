# Kebijakan Privasi — CornerBell

**Tanggal Efektif:** 28 Desember 2026  
**Penerbit:** Northfield Software LTD (Maani Singh)  
**Kontak:** `support@northfieldsoftware.co.uk`  
**Alamat:** 89 Queens Head Road, Birmingham, United Kingdom

## 1. Arsitektur Offline-First
CornerBell menjalankan timer round, sintesis bel kuningan, peredupan AudioFocus, panggilan kombo Markov, dan catatan kamp Room **100% secara lokal di perangkat Anda** tanpa pendaftaran akun wajib dan tanpa pelacak iklan pihak ketiga.

## 2. Sinkronisasi Cloud Opsional & Pelatih AI
- **Google Sign-In & Cloud Firestore (Opsional):** Jika Anda memilih untuk masuk melalui Pengaturan, preset round kustom, dek kombo, dan catatan kamp Anda disimpan di bawah catatan pengguna terisolasi penyewa Anda (`/users/{uid}/...`) di Firebase Firestore (`fleet-04-maani`, database `corner-bell`) semata-mata untuk menyinkronkan data Anda di perangkat Anda sendiri.
- **Firebase AI Logic (Opsional):** Saat Anda mengetuk "Buat Rencana Pelatih", prompt pelatihan Anda dikirim ke Gemini 2.5 Flash untuk menghasilkan rencana latihan terstruktur. Prompt tidak dijual atau digunakan untuk periklanan.

## 3. Izin yang Digunakan
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: Menjaga bel round dan panggilan suara tetap andal saat layar mati.
- `POST_NOTIFICATIONS`: Menampilkan kontrol round layar kunci (Jeda, Lewati, Berhenti).

## 4. Penghapusan Data
 Anda dapat menghapus catatan kamp lokal, preset kustom, atau dek kombo di dalam aplikasi kapan saja, atau keluar dan meminta penghapusan data akun lengkap dengan mengirim email ke `support@northfieldsoftware.co.uk`.
