package com.farrel.perpustakaan;

import com.farrel.perpustakaan.exceptions.*;
import com.farrel.perpustakaan.model.*;
import com.farrel.perpustakaan.repository.*;
import com.farrel.perpustakaan.service.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream("config.properties")) {
                props.load(fis);
            }

            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");

            try (Connection connection = DriverManager.getConnection(url, user, password)) {
                System.out.println("Koneksi ke database berhasil!\n");

                BukuRepository bukuRepository = new BukuRepositoryImpl(connection);
                AnggotaRepository anggotaRepository = new AnggotaRepositoryImpl(connection);
                PeminjamanRepository peminjamanRepository = new PeminjamanRepositoryImpl(connection);
                WaitingListRepository waitingListRepository = new WaitingListRepositoryImpl(connection);

                BukuService bukuService = new BukuService(bukuRepository);
                AnggotaService anggotaService = new AnggotaService(anggotaRepository);
                PeminjamanService peminjamanService = new PeminjamanService(
                        peminjamanRepository, bukuRepository, anggotaRepository, waitingListRepository);
                LaporanService laporanService = new LaporanService(
                        bukuRepository, anggotaRepository, peminjamanRepository);

                boolean lanjut = true;
                while (lanjut) {
                    tampilkanMenu();
                    int pilihan;
                    try {
                        pilihan = Integer.parseInt(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Input menu harus berupa angka.\n");
                        continue;
                    }

                    try {
                        switch (pilihan) {
                            case 1:
                                tambahBuku(scanner, bukuService);
                                break;
                            case 2:
                                lihatSemuaBuku(bukuService);
                                break;
                            case 3:
                                cariBuku(scanner, bukuService);
                                break;
                            case 4:
                                daftarAnggota(scanner, anggotaService);
                                break;
                            case 5:
                                pinjamBuku(scanner, peminjamanService);
                                break;
                            case 6:
                                pengembalianBuku(scanner, peminjamanService);
                                break;
                            case 7:
                                laporanService.bukuTerpopuler();
                                break;
                            case 8:
                                laporanService.anggotaDendaTerbanyak();
                                break;
                            case 9:
                                laporanService.statusStok();
                                break;
                            case 0:
                                lanjut = false;
                                System.out.println("Program selesai.");
                                break;
                            default:
                                System.out.println("Pilihan tidak valid.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Input angka tidak valid. Silakan coba lagi.");
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (RuntimeException e) {
                        System.out.println("Terjadi kesalahan sistem: " + e.getMessage());
                    }
                    System.out.println();
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca file config.properties: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }

    private static void tampilkanMenu() {
        System.out.println("=== SISTEM MANAJEMEN PERPUSTAKAAN ===");
        System.out.println("1. Tambah Buku");
        System.out.println("2. Lihat Semua Buku");
        System.out.println("3. Cari Buku");
        System.out.println("4. Daftar Anggota Baru");
        System.out.println("5. Pinjam Buku");
        System.out.println("6. Pengembalian Buku");
        System.out.println("7. Laporan: Top 3 Buku Terpopuler");
        System.out.println("8. Laporan: Ranking Denda Anggota");
        System.out.println("9. Laporan: Status Stok");
        System.out.println("0. Keluar");
        System.out.print("Pilih menu: ");
    }

    private static void tambahBuku(Scanner scanner, BukuService bukuService) {
        System.out.print("Judul: ");
        String judul = scanner.nextLine().trim();
        System.out.print("Penulis: ");
        String penulis = scanner.nextLine().trim();
        System.out.print("Kategori: ");
        String kategori = scanner.nextLine().trim();
        if (judul.isEmpty() || penulis.isEmpty() || kategori.isEmpty()) {
            throw new IllegalArgumentException("Judul, penulis, dan kategori tidak boleh kosong.");
        }

        System.out.print("Jumlah Halaman: ");
        int halaman = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Harga: ");
        BigDecimal harga = new BigDecimal(scanner.nextLine().trim());
        System.out.print("Stok: ");
        int stok = Integer.parseInt(scanner.nextLine().trim());

        if (halaman <= 0 || harga.compareTo(BigDecimal.ZERO) < 0 || stok < 0) {
            throw new IllegalArgumentException("Jumlah halaman harus > 0, harga dan stok tidak boleh negatif.");
        }

        Buku buku = new Buku();
        buku.setJudul(judul);
        buku.setPenulis(penulis);
        buku.setKategori(kategori);
        buku.setJumlahHalaman(halaman);
        buku.setHarga(harga);
        buku.setStok(stok);

        bukuService.tambahBuku(buku);
        System.out.println("Buku berhasil ditambahkan.");
    }

    private static void lihatSemuaBuku(BukuService bukuService) {
        List<Buku> daftarBuku = bukuService.tampilkanSemuaBuku();
        if (daftarBuku.isEmpty()) {
            System.out.println("Belum ada data buku.");
            return;
        }
        for (Buku buku : daftarBuku) {
            System.out.println(buku.getId() + " - " + buku.getJudul() + " (" + buku.getPenulis() + ") - Stok: " + buku.getStok());
        }
    }

    private static void cariBuku(Scanner scanner, BukuService bukuService) {
        System.out.print("Masukkan Judul/Penulis/Kategori dari buku: ");
        String keyword = scanner.nextLine().trim();
        List<Buku> hasil = bukuService.cariBuku(keyword);
        if (hasil.isEmpty()) {
            System.out.println("Buku tidak ditemukan.");
            return;
        }
        for (Buku buku : hasil) {
            System.out.println(buku.getId() + " - " + buku.getJudul() + " (" + buku.getPenulis() + ") - Stok: " + buku.getStok());
        }
    }

    private static void daftarAnggota(Scanner scanner, AnggotaService anggotaService) {
        System.out.print("Masukkan Nama: ");
        String nama = scanner.nextLine().trim();
        if (nama.isEmpty()) {
            throw new IllegalArgumentException("Nama anggota tidak boleh kosong.");
        }

        System.out.print("Tipe (REGULAR/PREMIUM): ");
        String tipeInput = scanner.nextLine().trim().toUpperCase();
        TipeAnggota tipeAnggota;
        try {
            tipeAnggota = TipeAnggota.valueOf(tipeInput);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tipe anggota tidak valid. Pilih REGULAR atau PREMIUM.");
        }

        Anggota anggota = new Anggota();
        anggota.setNama(nama);
        anggota.setTipe(tipeAnggota);
        anggota.setTotalDendaBelumBayar(BigDecimal.ZERO);

        anggotaService.daftarAnggota(anggota);
        System.out.println("Anggota berhasil didaftarkan.");
    }

    private static void pinjamBuku(Scanner scanner, PeminjamanService peminjamanService) {
        System.out.print("ID Anggota: ");
        int idAnggota = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("ID Buku: ");
        int idBuku = Integer.parseInt(scanner.nextLine().trim());

        try {
            peminjamanService.peminjamanBuku(idAnggota, idBuku);
            System.out.println("Peminjaman berhasil!");
        } catch (StokTidakTersediaException | AnggotaMemilikiDendaException | LimitPinjamTercapaiException e) {
            System.out.println("Gagal meminjam: " + e.getMessage());
        }
    }

    public static void pengembalianBuku(Scanner scanner, PeminjamanService peminjamanService) {
        System.out.print("ID Peminjaman: ");
        int idPeminjaman = Integer.parseInt(scanner.nextLine().trim());
        peminjamanService.kembalikanBuku(idPeminjaman);
        System.out.println("Pengembalian berhasil diproses.");
    }

}