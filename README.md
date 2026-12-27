# Saku

[**Unduh Saku untuk Android (.apk)**](https://github.com/AnkaPrimaAkmalHidayat/Saku-Android/releases/latest/download/Saku.apk)

Aplikasi catatan pribadi berbahasa Indonesia untuk Android 8.0 ke atas. Tanpa akun, iklan, atau izin internet. Mulai dari halaman kosong, buat catatan teks atau daftar centang, lalu gunakan widget untuk menulis dari layar utama.

## Memasang di HP

1. Salin **Saku.apk** ke HP dan buka dari aplikasi File. Jika diminta, izinkan pemasangan dari aplikasi tersebut untuk memasang APK ini. Matikan kembali izin itu setelah selesai.
2. Buka Saku sekali. Ketuk **Pasang widget** atau ikon empat kotak dengan tanda tambah di pojok atas.
3. Konfirmasi penempatan di layar utama. Jika menu otomatis tidak muncul, tekan lama area kosong di layar utama, pilih **Widget**, cari **Saku**, lalu seret ke posisi yang diinginkan.
4. Ketuk pensil kuning untuk menulis, ikon daftar ungu untuk membuat daftar, atau logo Saku untuk membuka semua catatan. Perlebar widget bila teks tombol tersembunyi. Isi catatan tidak ditampilkan di widget.

## Penggunaan dan penyimpanan

- Judul boleh kosong. Saku menggunakan baris pertama sebagai judul untuk catatan teks tanpa judul.
- Tulisan disimpan otomatis setelah berhenti mengetik sejenak dan saat keluar dari editor. Ketuk tanda centang di bawah untuk langsung menyimpan dan menutup.
- Tekan Enter atau **Tambah item** untuk melanjutkan daftar. Centang tugas di editor atau dari halaman utama.
- Ketuk pin untuk menaruh catatan di atas. Pilih warna dari palet di bagian bawah editor.
- Buka ikon tempat sampah pada halaman utama untuk memulihkan atau menghapus permanen. Catatan di Sampah tetap ada sampai dihapus permanen.
- Data hanya ada di penyimpanan aplikasi pada HP. Menghapus data aplikasi atau mencopot pemasangan dapat menghilangkan catatan. Gunakan tombol bagikan untuk menyimpan salinan teks penting di tempat lain.

## Proyek Android Studio

Buka folder yang berisi `settings.gradle`. Gunakan JDK 17, Android SDK 36, dan Gradle Wrapper bawaan. Internet dibutuhkan ketika dependensi build belum ada di cache. Aplikasi memakai komponen bawaan Android, SQLite dan AppWidgetProvider.

```powershell
.\gradlew.bat :app:assembleDebug
```

APK pengembangan ada di `app/build/outputs/apk/debug/`. APK yang dibagikan ditandatangani dengan kunci lokal terpisah. Kunci privat tidak disertakan. Untuk pembaruan tanpa menghapus data, pertahankan applicationId dan kunci penandatanganan yang sama.

## Tes logika dengan JDK 17

```powershell
javac -encoding UTF-8 -d build/tests app/src/main/java/id/ankaprima/saku/Note.java tests/NoteTest.java
java -cp build/tests id.ankaprima.saku.NoteTest
```

Tes memeriksa judul otomatis, pencarian, penanganan item kosong, status centang, format penyimpanan, dan teks berbagi. Tes ini tidak memeriksa interaksi dengan peluncur Android.

## Pemeriksaan pada perangkat

- Buat catatan dari widget, kembali ke layar utama, lalu buka Saku dan periksa teksnya.
- Buat daftar dua item dari widget. Centang satu item, tutup dan buka kembali aplikasi.
- Uji pin, pencarian, pemindahan ke Sampah, dan pemulihan.
- Uji lebar widget, pembesaran font, dan rotasi layar saat mengetik.
