# Masih Buka? - UI Refresh

## Arah desain
Penyegaran UI menggunakan gaya minimalist functional dengan aksen hijau tua, latar putih hangat, garis pembatas tipis, dan komponen yang lebih sederhana.

## Perubahan utama
- Beranda: header lebih ringkas, panel lokasi, pencarian, chip kategori seragam, dan preview peta yang lebih bersih.
- Kategori: menambahkan chip Semua dan mempertahankan Apotek, Makanan, Pom Bensin, Fotokopi, serta Bengkel.
- Kartu tempat: menghilangkan emoji, merapikan informasi kategori/jarak/status/waktu konfirmasi, dan membuat tombol konfirmasi lebih sederhana.
- Peta: toolbar sederhana dengan tombol kembali dan zoom awal dinaikkan dari 14.0 menjadi 15.5.
- Warna dan tema: palet hijau tua, putih hangat, abu-abu kehijauan, serta warna status buka/belum terkonfirmasi.

## Fungsi yang dipertahankan
- Pembacaan data dari Firestore.
- Pencarian berdasarkan nama dan kategori.
- Filter kategori.
- Konfirmasi tempat masih buka.
- Marker tempat dari Firestore pada OpenStreetMap.

## File utama yang diperbarui
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/layout/item_place.xml`
- `app/src/main/res/layout/activity_map.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/main/res/values-night/themes.xml`
- `app/src/main/res/drawable/` (background komponen)
- `app/src/main/java/com/example/masibuka/MainActivity.kt`
- `app/src/main/java/com/example/masibuka/PlaceAdapter.kt`
- `app/src/main/java/com/example/masibuka/MapActivity.kt`

## Cara membuka
1. Ekstrak ZIP.
2. Buka folder `MasiBuka` melalui Android Studio.
3. Pastikan `google-services.json` tetap berada di `app/`.
4. Tunggu Gradle Sync selesai, lalu jalankan aplikasi.

Catatan: XML sudah diperiksa secara sintaksis. Build Android belum dapat diverifikasi di lingkungan ini karena Gradle Wrapper perlu mengunduh Gradle 9.4.1 dan unduhan tidak tersedia. Jalankan Gradle Sync/Build di Android Studio untuk pemeriksaan akhir.


## Empat Activity berorientasi GIS
- MainActivity: pencarian, filter kategori, dan daftar tempat terdekat.
- MapActivity: visualisasi titik lokasi pengguna dan tempat pada peta.
- PlaceDetailActivity: atribut tempat, koordinat, jarak, dan status konfirmasi.
- NavigationActivity: menyiapkan titik asal/tujuan dan meneruskan rute ke Google Maps.

Catatan: NavigationActivity adalah layar internal aplikasi. Perhitungan rute jalan dan panduan belokan dilakukan Google Maps. Koordinat asal pada project ini masih menggunakan titik default yang sudah ada di MainActivity, bukan pembacaan GPS perangkat secara langsung.
