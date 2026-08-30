# Requirement — Sistem Manajemen Perpustakaan

## Deskripsi Project
Aplikasi console (tanpa frontend) untuk mengelola data buku, anggota, dan transaksi peminjaman di sebuah perpustakaan. Project ini adalah latihan backend murni yang mengcover konsep Java Dasar, OOP, dan Database (PostgreSQL).

**Catatan:** Project ini fokus pada BukuFisik saja (tidak ada EBook), untuk menyederhanakan alur logic peminjaman fisik.

---

## Modul 1: Manajemen Buku

| Fitur | Keterangan |
|---|---|
| Tambah Buku | Input judul, penulis, kategori, jumlah halaman, harga, stok |
| Lihat Semua Buku | Tampilkan seluruh daftar buku |
| Cari Buku | Berdasarkan judul, penulis, atau kategori |
| Edit Buku | Ubah data buku (termasuk update stok manual, harga, dll) |
| Hapus Buku | Hapus data buku dari sistem |

---

## Modul 2: Manajemen Anggota

| Fitur | Keterangan |
|---|---|
| Daftar Anggota Baru | Input nama, tipe anggota (REGULAR/PREMIUM) |
| Lihat Semua Anggota | Tampilkan seluruh daftar anggota |
| Lihat Detail Anggota | Termasuk riwayat peminjaman & status denda belum bayar |
| Upgrade/Downgrade Tipe | Ubah tipe anggota dari REGULAR ke PREMIUM atau sebaliknya |
| Hapus Anggota | Hapus data anggota dari sistem |

---

## Modul 3: Transaksi Peminjaman

### Aturan Bisnis per Tipe Anggota

| Tipe Anggota | Durasi Pinjam | Limit Buku Dipinjam Bersamaan |
|---|---|---|
| REGULAR | 7 hari | Maksimal 2 buku |
| PREMIUM | 14 hari | Maksimal 5 buku |

### Fitur

| Fitur | Keterangan |
|---|---|
| Pinjam Buku | Validasi: stok tersedia, anggota tidak punya denda belum lunas, belum melebihi limit pinjam. Jika stok habis, anggota masuk waiting list |
| Kembalikan Buku | Cek apakah telat dari tanggal jatuh tempo. Jika telat, hitung & bayar denda langsung saat pengembalian. Update stok buku (+1). Jika ada anggota di waiting list untuk buku itu, tampilkan notifikasi (print pesan) |
| Waiting List | Antrian anggota yang menunggu buku yang stoknya sedang habis, urutan berdasarkan siapa duluan mendaftar |
| Lihat Riwayat Peminjaman | Bisa dilihat per anggota atau per buku |

### Aturan Denda
- Dihitung otomatis berdasarkan selisih hari keterlambatan
- Dibayar langsung saat proses pengembalian buku (tidak ada fitur "bayar denda" terpisah)

---

## Modul 4: Laporan Sederhana

| Fitur | Keterangan |
|---|---|
| Buku Terpopuler | Top 3 buku paling sering dipinjam |
| Anggota Denda Terbanyak | Ranking anggota berdasarkan total denda yang pernah dibayar |
| Status Stok | Ringkasan jumlah buku tersedia vs sedang dipinjam |

---

## Teknis
- Bahasa: Java (OOP)
- Database: PostgreSQL
- Interface: Console/terminal (tidak ada frontend web)
- Tanggal: menggunakan `java.time.LocalDate`
