# Database Design — Sistem Manajemen Perpustakaan

Database: **PostgreSQL**

---

## Tabel: `buku`

| Kolom | Tipe | Keterangan |
|---|---|---|
| id | INT (Primary Key, auto-increment) | ID unik buku |
| judul | VARCHAR | |
| penulis | VARCHAR | |
| kategori | VARCHAR | |
| jumlah_halaman | INT | |
| harga | DECIMAL | |
| stok | INT | Jumlah eksemplar tersedia saat ini |

---

## Tabel: `anggota`

| Kolom | Tipe | Keterangan |
|---|---|---|
| id | INT (Primary Key, auto-increment) | ID unik anggota |
| nama | VARCHAR | |
| tipe | VARCHAR | Nilai: "REGULAR" atau "PREMIUM" |
| total_denda_belum_bayar | DECIMAL | Default 0 |

---

## Tabel: `peminjaman`

Tabel penghubung (junction table) antara `buku` dan `anggota` — relasi Many-to-Many.

| Kolom | Tipe | Keterangan |
|---|---|---|
| id | INT (Primary Key, auto-increment) | ID unik transaksi peminjaman |
| id_buku | INT (Foreign Key → buku.id) | Buku yang dipinjam |
| id_anggota | INT (Foreign Key → anggota.id) | Anggota yang meminjam |
| tanggal_pinjam | DATE | |
| tanggal_jatuh_tempo | DATE | Dihitung otomatis: tanggal_pinjam + durasi (7 atau 14 hari sesuai tipe anggota) |
| tanggal_kembali | DATE (nullable) | NULL jika belum dikembalikan |
| status | VARCHAR | Nilai: "DIPINJAM" atau "SELESAI" |
| denda_dibayar | DECIMAL | 0 jika tidak telat |

---

## Tabel: `waiting_list`

| Kolom | Tipe | Keterangan |
|---|---|---|
| id | INT (Primary Key, auto-increment) | ID unik antrian |
| id_buku | INT (Foreign Key → buku.id) | Buku yang ditunggu |
| id_anggota | INT (Foreign Key → anggota.id) | Anggota yang menunggu |
| tanggal_daftar_tunggu | DATE | Menentukan urutan antrian (first-come-first-served) |

---

## Relasi Antar Tabel

- **anggota → peminjaman**: One-to-Many (1 anggota bisa punya banyak riwayat peminjaman)
- **buku → peminjaman**: One-to-Many (1 buku bisa dipinjam berkali-kali di waktu berbeda)
- **buku ↔ anggota** (lewat tabel `peminjaman`): Many-to-Many
- **anggota → waiting_list**: One-to-Many
- **buku → waiting_list**: One-to-Many

---

## Catatan Best Practice yang Diterapkan
- Semua tabel punya Primary Key `id` auto-increment
- Kolom uang (`harga`, `total_denda_belum_bayar`, `denda_dibayar`) menggunakan `DECIMAL`, bukan `FLOAT`/`DOUBLE`, untuk menghindari masalah presisi floating point
- Penamaan kolom menggunakan `snake_case` sesuai konvensi database
- Foreign Key digunakan untuk menghubungkan tabel transaksi (`peminjaman`, `waiting_list`) ke data induk (`buku`, `anggota`)
