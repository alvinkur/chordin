# PRD ChordIn — Revisi MVP (tanpa Laravel)

Status: revisi dari `PRD - CHORDIN.pdf` (4 hlm). Tanggal: 30 November 2026.
Fase: MVP terimplementasi (Fase 0–5); QA di perangkat fisik menyusul.

## 1. Keputusan arsitektur

| Area | PRD awal | Keputusan revisi |
|---|---|---|
| Backend | Laravel 11 + Sanctum JWT + MySQL | **Tanpa backend sendiri.** Identitas memakai Firebase Auth. |
| Data lagu & chord | API Laravel | **Statis di aplikasi** (`SampleData`) untuk MVP. Firestore opsional nanti. |
| Sesi | JWT di EncryptedSharedPreferences | Sesi Firebase Auth (persisten otomatis). |
| Jaringan | Retrofit/OkHttp, base URL IP lokal | **Tidak ada layer jaringan** di MVP. |
| Database lokal | Room (opsional) | **Tidak dipakai.** Preferensi memakai DataStore. |
| Premium | Mock mengubah `is_premium` di DB Laravel | **Demo lokal** (DataStore per email). Checkout demo dengan metode fiktif dan harga contoh, tanpa transaksi nyata. Pembayaran sungguhan ditunda. |
| Camera + AI | CameraX + MediaPipe HandLandmarker | **Tetap** (fitur inti, tidak berubah). |
| Chord barre | Tidak disebut | **Dilewati** saat latihan kamera untuk MVP. |
| applicationId | Tidak disebut | Final **`com.chordin.app`**. Namespace kode tetap `com.example.chordin` (internal, tidak terlihat pengguna). |
| Rilis Android | Tidak disebut | APK release ditandatangani keystore lokal di luar repo; ikon adaptive + legacy; Play Store belum ditargetkan. |

Alasan: aplikasi sudah berjalan dengan Firebase Auth, tidak ada kebutuhan server untuk MVP, dan seluruh fitur PRD dapat dipenuhi tanpa backend. Perubahan ini tidak mengubah tujuan produk.

## 2. Acceptance criteria revisi

### F1 — Autentikasi
- Daftar dan masuk memakai email + password melalui Firebase Auth.
- Nama pengguna disimpan sebagai `displayName`; jika kosong, tampilkan bagian sebelum `@` dari email.
- Sesi aktif otomatis masuk ke Home saat aplikasi dibuka (auto-login).
- Logout menghapus sesi Firebase dan kembali ke layar Login.
- Pesan error jaringan/kredensial ditampilkan dalam bahasa Indonesia.

### F2 — Homepage
- Menampilkan salam pengguna, kartu "Lanjut latihan", chord populer, dan daftar lagu.
- Label jelas antara lagu Free dan Premium.
- Lagu Free → langsung mulai latihan.
- Lagu Premium + user Free → halaman Subscribe.
- Lagu Premium + user Premium → detail lagu.
- Untuk MVP, daftar lagu bersumber dari data statis (bukan "Top 100 dari API").

### F3 — Chord Library
- Katalog grid chord Basic dan Intermediate.
- Filter level dan legenda warna jari.
- Diagram chord statis tanpa kamera; halaman detail menampilkan diagram besar dan deskripsi.

### F4 — Belajar chord (kamera + AI)
- Meminta izin kamera runtime; jika ditolak, tampilkan panduan ke Pengaturan.
- Preview kamera depan aktif sebagai latar.
- MediaPipe HandLandmarker mendeteksi 21 landmark dan menampilkannya sebagai overlay.
- Hasil kalibrasi 4 sudut fretboard dipakai memetakan koordinat landmark ke fretboard.
- Posisi jari dievaluasi terhadap target chord; tampilkan status per jari.
- Chord dianggap "pas" setelah stabil beberapa frame; tampilkan indikator Perfect.
- Chord barre dilewati (status Barre) pada MVP.
- Pemrosesan tidak memblokir main thread.

### F5 — Subscribe (paywall)
- Hanya muncul untuk user Free (tab Plus disembunyikan untuk Premium).
- Menampilkan benefit Plus.
- Tombol berlangganan membuka **checkout demo**: ringkasan harga, pilihan metode fiktif (GoPay/OVO/Transfer Bank), dan banner "Mode demo". Tidak ada transaksi nyata.
- Setelah menekan "Bayar (Demo)", status premium lokal diaktifkan (persist antar-restart) dan halaman sukses ditampilkan.
- User Premium tidak dapat membuka tab Plus.

### F6 — Profile & Settings
- Menampilkan nama, email, dan status Free/Premium.
- Ubah password melalui Firebase Auth (`updatePassword`, fallback reset email).
- Logout dengan dialog konfirmasi.
- Toggle tema Terang/Gelap/Ikut sistem yang reaktif dan tersimpan.

## 3. Non-functional requirements revisi

1. Pemrosesan kamera/AI berjalan di background thread (coroutines); UI tetap ≥30 FPS bila memungkinkan.
2. Tidak ada gambar kamera yang dikirim ke mana pun; semua pemrosesan lokal.
3. Aplikasi tetap dapat dibuka offline; operasi auth memerlukan internet.
4. Data pengguna di Firebase hanya sebatas nama, email, dan status premium demo.
5. Tidak ada data sensitif (password, token) yang disimpan sendiri oleh aplikasi.

## 4. Di luar scope MVP

- Laravel, MySQL, Sanctum, JWT, Retrofit, Room, EncryptedSharedPreferences.
- Endpoint "Top 100 Songs" dan sinkronisasi lintas perangkat.
- Pembayaran nyata (Play Billing) dan verifikasi server.
- Mode piano (PRD awal menyebut Gitar/Piano; MVP hanya gitar).
- Penilaian chord barre oleh kamera.

## 5. Keputusan yang masih terbuka

- Sumber data lagu jangka panjang: tetap statis atau Firestore.
- Kapan Play Billing diimplementasikan.
- Apakah "Top 100 Songs" tetap menjadi target setelah MVP.

## 6. Status implementasi (30 November 2026)

| Area | Status |
|---|---|
| F1 Autentikasi | Selesai |
| F2 Homepage & gating Free/Premium | Selesai |
| F3 Chord Library | Selesai |
| F4 Belajar kamera + AI | Selesai secara kode; akurasi ambang menunggu uji perangkat fisik |
| F5 Subscribe | Selesai (checkout demo, tanpa pembayaran nyata) |
| F6 Profil, password, tema | Selesai |
| Identitas rilis | Selesai: `com.chordin.app`, APK release bertanda tangan, ikon baru |
| QA perangkat fisik | Belum dilakukan (sejauh ini hanya emulator) |
| Play Store | Belum ditargetkan |

Verifikasi terakhir: 38 unit test lulus, `assembleDebug`, `assembleRelease`, dan `lintDebug` tanpa error. Batasan yang diketahui: chord barre belum dinilai otomatis, premium hanya tersimpan lokal, dan login memerlukan internet.
