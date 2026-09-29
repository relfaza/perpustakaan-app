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
       Scanner scanner = new Scanner(System.in);

       try {
            Properties props = new Properties();
            props.load(new FileInputStream("config.properties"));

            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");

            Connection connection = DriverManager.getConnection(url, user, password);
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
            while(lanjut) {
                tampilkanMenu();
                int pilihan = Integer.parseInt(scanner.nextLine());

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
                        laporanService.anggtotaDendaTerbanyak();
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
                System.out.println();
            }

            connection.close();

        } catch (IOException e) {
        System.out.println("Gagal membaca file config: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }

        scanner.close();
    }

    private static void tampilkanMenu() {
        System.out.println("=== SISTEM MANAJEMEN PERPUSTAKAAN ===");
        System.out.println("1. Tambah Buku");
        System.out.println("2. Lihat Semua Buku");
        System.out.println("3. Cari Buku");
        System.out.println("4. Daftar Anggota Baru");
        System.out.println("5. Pinjam Buku");
        System.out.println("6. Pengembalian Buku");
        System.out.println("7. Laporan: Peminjaman per Buku");
        System.out.println("8. Laporan: Denda per Anggota");
        System.out.println("9. Laporan: Status Stok");
        System.out.println("0. Keluar");
        System.out.print("Pilih menu: ");
    }

    private static void tambahBuku(Scanner scanner, BukuService bukuService) {
        System.out.print("Judul: ");
        String judul = scanner.nextLine();
        System.out.print("Penulis: ");
        String penulis = scanner.nextLine();
        System.out.print("Kategori: ");
        String kategori = scanner.nextLine();
        System.out.print("Jumlah Halaman: ");
        int halaman = Integer.parseInt(scanner.nextLine());
        System.out.print("Harga: ");
        BigDecimal harga = new BigDecimal(scanner.nextLine());
        System.out.print("Stok: ");
        int stok = Integer.parseInt(scanner.nextLine());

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
        for(Buku buku : daftarBuku )  {
            System.out.println(buku.getId() + " - " + buku.getJudul() + " (" + buku.getPenulis() + ") - Stok: " + buku.getStok());
        }
    }

    private static void cariBuku(Scanner scanner, BukuService bukuService) {
        System.out.print("Masukkan Judul/Penulis/Kategori dari buku: ");
        String keyword = scanner.nextLine();
        List<Buku> hasil = bukuService.cariBuku(keyword);
        for (Buku buku : hasil) {
            System.out.println(buku.getId() + " - " + buku.getJudul() + " (" + buku.getPenulis() + ") - Stok: " + buku.getStok());
        }
    }

    private static void daftarAnggota(Scanner scanner, AnggotaService anggotaService) {
        System.out.print("Masukkan Nama: ");
        String nama = scanner.nextLine();
        System.out.print("Tipe (REGULAR/PREMIUM): ");
        String tipe = scanner.nextLine();

        Anggota anggota = new Anggota();
        anggota.setNama(nama);
        anggota.setTipe(TipeAnggota.valueOf(tipe.toUpperCase()));
        anggota.setTotalDendaBelumBayar(BigDecimal.ZERO);

        anggotaService.daftarAnggota(anggota);
        System.out.println("Anggota berhasil didaftarkan.");
    }

    private static void pinjamBuku(Scanner scanner, PeminjamanService peminjamanService) {
        System.out.println("ID Anggota: ");
        int idAnggota = Integer.parseInt(scanner.nextLine());
        System.out.println("ID Buku: ");
        int idBuku = Integer.parseInt(scanner.nextLine());

        try {
            peminjamanService.peminjamanBuku(idAnggota, idBuku);
            System.out.println("Peminjaman Berhasil!");
        } catch (StokTidakTersediaException | AnggotaMemilikiDendaException | LimitPinjamTercapaiException e) {
            System.out.println("Gagal meminjam " + e.getMessage());
        }
    }

    public static void pengembalianBuku(Scanner scanner, PeminjamanService peminjamanService) {
        System.out.println("ID Peminjaman");
        int idPeminjaman = Integer.parseInt(scanner.nextLine());
        peminjamanService.kembalikanBuku(idPeminjaman);
        System.out.println("Pengembalian berhasil diproses.");
    }

}