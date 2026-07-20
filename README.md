# Proyek Akhir Aplikasi Luxmeter Berbasis Android Menggunakan SQLite

### 📝 Identitas Mahasiswa
* **Nama**: Go, Vellisa Berliana Putri
* **NIM**: 24.01.53.0006
* **Program Studi**: Teknik Informatika
* **Mata Kuliah**: Pemrograman Aplikasi Mobile

---

Aplikasi Android ini dirancang khusus untuk mengukur intensitas cahaya di sekitar secara real-time. Memanfaatkan sensor cahaya bawaan perangkat (*light sensor*), aplikasi ini dilengkapi dengan sistem pencatatan data otomatis ke database lokal (SQLite) yang dapat dikontrol secara dinamis oleh pengguna.

## 🚀 Fitur Utama
* **Dashboard Real-time**: Menampilkan pengukuran intensitas cahaya (Lux) secara langsung dari sensor perangkat (`Sensor.TYPE_LIGHT`).
* **Kontrol Simpan Otomatis (Auto-Save)**: Menyediakan sakelar ON/OFF untuk mengaktifkan atau menonaktifkan perekaman data ke database secara otomatis.
* **Interval Waktu Dinamis**: Pilihan interval pengambilan data (5 detik, 10 detik, hingga 30 detik) yang terintegrasi langsung dengan fitur *auto-save*.
* **Manajemen Riwayat (History)**: Menampilkan seluruh data rekaman intensitas cahaya yang tersimpan di SQLite dalam bentuk daftar yang rapi.
* **Antarmuka Minimalis (Clutter-Free)**: Menggunakan navigasi bawah (Bottom Navigation) berbasis ikon tanpa label untuk memaksimalkan area pandang pengguna.

## 🛠️ Arsitektur & Teknologi
* **Bahasa Pemrograman**: Kotlin
* **UI Architecture**: View Binding (untuk interaksi komponen layout yang aman dan efisien)
* **Penyimpanan Data**: SQLite Database
* **Komponen Navigasi**: Jetpack Navigation Component (Single Activity Architecture)

## 📱 Panduan Penggunaan
1. **Melihat Sensor**: Buka aplikasi, nilai intensitas cahaya akan langsung bergerak di halaman Dashboard.
2. **Mengaktifkan Auto-Save**: Pilih interval waktu simpan yang diinginkan pada menu drop-down, lalu geser sakelar (Switch) ke posisi **ON**. Data akan mulai tersimpan secara berkala.
3. **Mematikan Auto-Save**: Geser sakelar ke posisi **OFF** untuk menghentikan perekaman data.
4. **Melihat Log**: Ketuk ikon Riwayat pada navigasi bawah untuk memeriksa data yang telah tersimpan.
