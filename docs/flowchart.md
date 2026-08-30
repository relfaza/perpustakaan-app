# Flowchart — Sistem Manajemen Perpustakaan

## Alur Proses: Pinjam Buku

```mermaid
flowchart TD
    A[Mulai: Anggota ingin pinjam Buku] --> B{Stok Buku tersedia?}
    B -- Tidak --> C[Masukkan ke Waiting List]
    C --> Z1[Selesai - Anggota masuk antrian]
    B -- Ya --> D{Anggota punya denda belum bayar?}
    D -- Ya --> E[Lempar AnggotaMemilikiDendaException]
    E --> Z2[Selesai - Peminjaman ditolak]
    D -- Tidak --> F{Sudah capai limit pinjam sesuai Tipe Anggota?}
    F -- Ya --> G[Lempar LimitPinjamTercapaiException]
    G --> Z3[Selesai - Peminjaman ditolak]
    F -- Tidak --> H[Hitung tanggalJatuhTempo berdasarkan Tipe Anggota]
    H --> I[Buat record Peminjaman baru, status = DIPINJAM]
    I --> J[Kurangi stok Buku -1]
    J --> Z4[Selesai - Peminjaman berhasil]
```

### Penjelasan Langkah

1. **Cek Stok** — jika buku habis, anggota otomatis masuk `waiting_list`, proses berhenti di sini
2. **Cek Denda** — jika anggota masih punya `total_denda_belum_bayar > 0`, tolak peminjaman (lempar `AnggotaMemilikiDendaException`)
3. **Cek Limit Pinjam** — hitung berapa buku yang sedang dipinjam anggota ini (status = DIPINJAM), bandingkan dengan limit sesuai `TipeAnggota` (REGULAR=2, PREMIUM=5)
4. **Hitung Jatuh Tempo** — `tanggalPinjam.plusDays(durasiPinjam)`, durasi sesuai tipe anggota (REGULAR=7 hari, PREMIUM=14 hari)
5. **Simpan & Update Stok** — buat record baru di tabel `peminjaman`, kurangi `stok` di tabel `buku`

---

## Alur Proses: Kembalikan Buku

```mermaid
flowchart TD
    A[Mulai: Anggota kembalikan Buku] --> B[Ambil data Peminjaman berdasarkan id]
    B --> C{Tanggal kembali melewati tanggalJatuhTempo?}
    C -- Ya --> D[Hitung selisih hari telat]
    D --> E[Hitung denda = selisih hari x tarif per hari]
    E --> F[Tambahkan denda ke totalDendaBelumBayar Anggota]
    F --> G[Update status Peminjaman jadi SELESAI]
    C -- Tidak --> G
    G --> H[Tambah stok Buku +1]
    H --> I{Ada Anggota lain di Waiting List untuk Buku ini?}
    I -- Ya --> J[Tampilkan notifikasi: Buku tersedia untuk Anggota di antrian]
    I -- Tidak --> K[Selesai]
    J --> K[Selesai]
```

### Penjelasan Langkah

1. **Ambil Data Peminjaman** — cari record berdasarkan `id` peminjaman
2. **Cek Telat** — bandingkan `LocalDate.now()` dengan `tanggalJatuhTempo` (pakai `isAfter()`)
3. **Hitung & Catat Denda** — jika telat, hitung selisih hari, kalikan tarif denda per hari, tambahkan ke `totalDendaBelumBayar` milik Anggota (sesuai keputusan: denda dibayar saat pengembalian)
4. **Update Status** — ubah `status` peminjaman jadi `SELESAI`, isi `tanggalKembali`
5. **Update Stok** — tambah `stok` buku +1
6. **Cek Waiting List** — jika ada anggota menunggu buku ini, tampilkan notifikasi (cukup print pesan ke console)

---

## Catatan Implementasi
- Kedua alur ini akan diimplementasikan di `PeminjamanService`
- Setiap langkah validasi yang gagal akan melempar Custom Exception yang sesuai (Checked Exception, wajib di-try-catch saat dipanggil dari `Main`)
