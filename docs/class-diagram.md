# Class Diagram — Sistem Manajemen Perpustakaan

## Pendekatan Arsitektur: Layered Architecture

Project ini dipisah menjadi 3 lapisan agar terstruktur rapi, mirip pola yang umum dipakai di backend nyata:

1. **Model** — representasi data (Buku, Anggota, Peminjaman, WaitingList)
2. **Repository** (Interface + Implementation) — lapisan akses database (simpan, ambil, hapus data)
3. **Service** — lapisan logic bisnis (validasi, hitung denda, dll), memanggil Repository

Repository sengaja didesain pakai Interface, supaya jika suatu saat pindah database, Service tidak perlu diubah — cukup ganti implementasi Repository-nya.

---

## Model Classes

### `TipeAnggota` (Enum)
```
REGULAR (durasiPinjam = 7 hari, limitPinjam = 2 buku)
PREMIUM (durasiPinjam = 14 hari, limitPinjam = 5 buku)
```

### `StatusPeminjaman` (Enum)
```
DIPINJAM
SELESAI
```

### `Buku`
```
Fields:
- id (int)
- judul (String)
- penulis (String)
- kategori (String)
- jumlahHalaman (int)
- harga (double)
- stok (int)

Methods:
- getter/setter untuk semua field (encapsulation)
```

### `Anggota`
```
Fields:
- id (int)
- nama (String)
- tipe (TipeAnggota)
- totalDendaBelumBayar (double)

Methods:
- getter/setter untuk semua field
```

### `Peminjaman`
```
Fields:
- id (int)
- buku (Buku)
- anggota (Anggota)
- tanggalPinjam (LocalDate)
- tanggalJatuhTempo (LocalDate)
- tanggalKembali (LocalDate, nullable)
- status (StatusPeminjaman)
- dendaDibayar (double)

Methods:
- getter/setter untuk semua field
- isTelat() -> boolean
- hitungDenda() -> double
```

### `WaitingList`
```
Fields:
- id (int)
- buku (Buku)
- anggota (Anggota)
- tanggalDaftarTunggu (LocalDate)

Methods:
- getter/setter untuk semua field
```

---

## Custom Exceptions (Checked Exception)

```
StokTidakTersediaException extends Exception
AnggotaMemilikiDendaException extends Exception
LimitPinjamTercapaiException extends Exception
```

---

## Repository Layer

### `BukuRepository` (interface)
```
- save(Buku)
- findAll() -> List<Buku>
- findById(int) -> Buku
- findByJudulOrPenulisOrKategori(String keyword) -> List<Buku>
- update(Buku)
- delete(int)
```
Implementasi: `BukuRepositoryImpl implements BukuRepository` (pakai JDBC ke PostgreSQL)

### `AnggotaRepository` (interface)
```
- save(Anggota)
- findAll() -> List<Anggota>
- findById(int) -> Anggota
- update(Anggota)
- delete(int)
```
Implementasi: `AnggotaRepositoryImpl implements AnggotaRepository`

### `PeminjamanRepository` (interface)
```
- save(Peminjaman)
- findByAnggotaId(int) -> List<Peminjaman>
- findByBukuId(int) -> List<Peminjaman>
- update(Peminjaman)
- findAll() -> List<Peminjaman>
```
Implementasi: `PeminjamanRepositoryImpl implements PeminjamanRepository`

### `WaitingListRepository` (interface)
```
- save(WaitingList)
- findByBukuId(int) -> List<WaitingList>
- delete(int)
```
Implementasi: `WaitingListRepositoryImpl implements WaitingListRepository`

---

## Service Layer (Logic Bisnis)

### `BukuService`
```
- tambahBuku(...)
- cariBuku(String keyword)
- editBuku(...)
- hapusBuku(int id)
```

### `AnggotaService`
```
- daftarAnggota(...)
- upgradeDowngradeTipe(int id, TipeAnggota tipeBaru)
- hapusAnggota(int id)
```

### `PeminjamanService`
```
- pinjamBuku(int idAnggota, int idBuku)
    throws StokTidakTersediaException, AnggotaMemilikiDendaException, LimitPinjamTercapaiException
- kembalikanBuku(int idPeminjaman)
- lihatRiwayat(int idAnggota)
```

### `LaporanService`
```
- bukuTerpopuler()
- anggotaDendaTerbanyak()
- statusStok()
```

---

## Main Class

```
Main
- method main() -> menu console, memanggil Service-Service di atas
```

---

## Relasi Antar Class (Ringkas)

- `Peminjaman` memiliki 1 `Buku` dan 1 `Anggota` (asosiasi)
- `Anggota` memiliki 1 `TipeAnggota` (enum)
- `Peminjaman` memiliki 1 `StatusPeminjaman` (enum)
- `XxxRepositoryImpl` implements `XxxRepository`
- `XxxService` menggunakan (depends on) `XxxRepository` untuk akses data
