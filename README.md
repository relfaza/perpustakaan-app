# Sistem Manajemen Perpustakaan (`PerpustakaanApp`)

Aplikasi console (CLI) berbasis **Java** dan **PostgreSQL** untuk mengelola koleksi buku fisik, data anggota, transaksi peminjaman/pengembalian, antrian waiting list, dan laporan perpustakaan. Project ini dirancang menggunakan **Layered Architecture** (Model, Repository, Service) tanpa framework sebagai latihan backend murni.

---

## Fitur Utama

- **Manajemen Buku**
  - Tambah buku baru (judul, penulis, kategori, jumlah halaman, harga, stok).
  - Lihat seluruh daftar buku.
  - Cari buku berdasarkan judul, penulis, atau kategori (*case-insensitive*).
  - Dukungan update & hapus buku pada layer service/repository.
- **Manajemen Anggota**
  - Pendaftaran anggota baru dengan tipe `REGULAR` atau `PREMIUM`.
  - Dukungan upgrade/downgrade tipe anggota dan hapus anggota pada layer service/repository.
- **Transaksi Peminjaman & Pengembalian**
  - Validasi stok buku, tunggakan denda, dan limit peminjaman aktif per tipe anggota.
  - Otomatis masuk ke **Waiting List** (FIFO) apabila stok buku habis, serta notifikasi otomatis saat buku dikembalikan.
  - Perhitungan jatuh tempo dan denda keterlambatan otomatis menggunakan `java.time.LocalDate` dan `BigDecimal`.
- **Laporan**
  - Top 3 buku terpopuler berdasarkan jumlah peminjaman.
  - Ranking anggota berdasarkan total denda yang pernah dibayar.
  - Ringkasan status stok (total stok tersedia vs buku yang sedang dipinjam).

---

## Aturan Bisnis

| Tipe Anggota | Durasi Pinjam | Limit Buku Aktif |
|---|---|---|
| `REGULAR` | 7 hari | Maksimal 2 buku |
| `PREMIUM` | 14 hari | Maksimal 5 buku |

- **Denda keterlambatan**: **Rp2.000 / hari** setelah tanggal jatuh tempo, dibayarkan langsung pada saat pengembalian buku.
- **Waiting List**: jika stok buku `0`, anggota otomatis didaftarkan ke antrian berdasarkan urutan pendaftaran terawal (*first-come-first-served*). Saat buku dikembalikan, anggota teratas di antrian akan mendapat notifikasi dan dihapus dari antrian.

---

## Tech Stack & Prasyarat

- **Java**: JDK 25 (sesuai konfigurasi `pom.xml`)
- **Build Tool**: Apache Maven 3.9+
- **Database**: PostgreSQL
- **Library Utama**:
  - `org.postgresql:postgresql:42.7.12` (JDBC Driver)
  - `junit:junit:4.13.2` (Unit Testing)

---

## Struktur Proyek

```text
perpustakaan-app/
├── docs/
│   ├── class-diagram.md        # Rancangan class & layered architecture
│   ├── database-design.md      # Rancangan tabel & relasi PostgreSQL
│   ├── flowchart.md            # Alur proses pinjam & kembali buku
│   └── requirement.md          # Spesifikasi kebutuhan aplikasi
├── sql/
│   └── schema.sql              # Script DDL pembuatan tabel PostgreSQL
├── src/
│   ├── main/java/com/farrel/perpustakaan/
│   │   ├── App.java            # Utilitas uji koneksi database
│   │   ├── Main.java           # Entry point menu CLI utama
│   │   ├── exceptions/         # Checked custom exceptions
│   │   ├── model/              # Entity & enum (Buku, Anggota, Peminjaman, WaitingList)
│   │   ├── repository/         # Interface & implementasi JDBC PostgreSQL
│   │   └── service/            # Logika bisnis & laporan
│   └── test/java/com/farrel/perpustakaan/
│       ├── AppTest.java
│       └── PeminjamanServiceTest.java
├── config.properties.example   # Template konfigurasi koneksi database
└── pom.xml                     # Konfigurasi Maven
```

---

## Cara Menjalankan

### 1. Siapkan Database PostgreSQL
Buat database baru di PostgreSQL (misalnya `perpustakaan`), lalu jalankan script skema:

```bash
createdb perpustakaan
psql -U postgres -d perpustakaan -f sql/schema.sql
```

### 2. Konfigurasi Koneksi Database
Salin `config.properties.example` menjadi `config.properties` di root project (file `config.properties` sudah di-ignore oleh Git):

```bash
cp config.properties.example config.properties
```

Isi sesuai kredensial PostgreSQL Anda:

```properties
db.url=jdbc:postgresql://localhost:5432/perpustakaan
db.user=postgres
db.password=your_password
```

### 3. Compile & Jalankan Aplikasi

Compile proyek dan jalankan unit test:

```bash
mvn test
```

Build classpath & jalankan menu utama (`Main`):

```bash
mvn compile dependency:copy-dependencies
java -cp "target/classes:target/dependency/*" com.farrel.perpustakaan.Main
```

> **Catatan (Windows PowerShell/CMD):** gunakan pemisah `;` alih-alih `:` pada `-cp`, misalnya:
> `java -cp "target/classes;target/dependency/*" com.farrel.perpustakaan.Main`

Untuk sekadar mengetes koneksi database saja:

```bash
java -cp "target/classes:target/dependency/*" com.farrel.perpustakaan.App
```

---

## Dokumentasi Desain

Detail perencanaan sistem dapat dibaca di folder `docs/`:
- [Requirement](docs/requirement.md)
- [Class Diagram](docs/class-diagram.md)
- [Database Design](docs/database-design.md)
- [Flowchart](docs/flowchart.md)
