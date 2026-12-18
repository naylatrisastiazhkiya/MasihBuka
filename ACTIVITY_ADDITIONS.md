# Penambahan Activity Masih Buka?

Project ini mempertahankan desain UI Refresh yang sudah disetujui dan menambahkan dua Activity agar totalnya menjadi empat:

1. `MainActivity`: beranda, pencarian, filter kategori, dan daftar tempat.
2. `MapActivity`: peta dengan marker lokasi pengguna dan tempat dari Firestore.
3. `PlaceDetailActivity`: detail tempat, alamat, jarak, status konfirmasi, tombol konfirmasi, dan tombol petunjuk arah yang membuka Google Maps.
4. `PanduanActivity`: panduan singkat penggunaan aplikasi.

## Akses halaman
- `PanduanActivity` dibuka melalui tombol **Panduan** di bagian header beranda.
- `PlaceDetailActivity` dibuka dengan mengetuk kartu tempat pada daftar beranda.
- Tombol **Konfirmasi masih buka** pada kartu tetap menjalankan fungsi konfirmasi seperti sebelumnya.

## Catatan
- Data tempat tetap dibaca dari koleksi Firestore `places`.
- Tidak ada perubahan skema Firestore.
- Tombol petunjuk arah menggunakan aplikasi Google Maps jika tersedia, dengan tautan Google Maps berbasis web sebagai cadangan.
- Jika ingin menguji build, buka project di Android Studio, lakukan Gradle Sync, lalu jalankan aplikasi. Build tidak dapat diverifikasi di lingkungan penyusunan ini karena Gradle Wrapper memerlukan unduhan distribusi yang tidak dapat diakses.
