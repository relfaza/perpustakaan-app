-- ============================================================
-- SCRIPT PEMBUATAN DATABASE PERPUSTAKAAN
-- ============================================================

-- 1. Hapus tabel jika sudah ada (agar script bisa di-run ulang tanpa error)
-- CASCADE digunakan untuk menghapus relasi Foreign Key yang terhubung
DROP TABLE IF EXISTS waiting_list CASCADE;
DROP TABLE IF EXISTS peminjaman CASCADE;
DROP TABLE IF EXISTS anggota CASCADE;
DROP TABLE IF EXISTS buku CASCADE;

-- 2. Buat Tabel Buku
CREATE TABLE buku (
    id SERIAL PRIMARY KEY,
    judul VARCHAR(255) NOT NULL,
    penulis VARCHAR(255) NOT NULL,
    kategori VARCHAR(100) NOT NULL,
    jumlah_halaman INT NOT NULL,
    harga DECIMAL(12,2) NOT NULL,
    stok INT NOT NULL
);

-- 3. Buat Tabel Anggota
CREATE TABLE anggota (
    id SERIAL PRIMARY KEY,
    nama VARCHAR(255) NOT NULL,
    tipe VARCHAR(20) NOT NULL, -- "REGULAR" atau "PREMIUM"
    total_denda_belum_bayar DECIMAL(12,2) DEFAULT 0.00
);

-- 4. Buat Tabel Peminjaman (Junction Table)
CREATE TABLE peminjaman (
    id SERIAL PRIMARY KEY,
    id_buku INT REFERENCES buku(id),
    id_anggota INT REFERENCES anggota(id),
    tanggal_pinjam DATE NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    tanggal_kembali DATE, -- Nilai NULL artinya buku belum dikembalikan
    status VARCHAR(20) NOT NULL, -- "DIPINJAM" atau "SELESAI"
    denda_dibayar DECIMAL(12,2) DEFAULT 0.00
);

-- 5. Buat Tabel Waiting List
CREATE TABLE waiting_list (
    id SERIAL PRIMARY KEY,
    id_buku INT REFERENCES buku(id),
    id_anggota INT REFERENCES anggota(id),
    tanggal_daftar_tunggu DATE NOT NULL
);