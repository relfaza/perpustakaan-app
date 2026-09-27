package com.farrel.perpustakaan.service;

import com.farrel.perpustakaan.model.*;
import com.farrel.perpustakaan.repository.*;
import java.util.List;

public class LaporanService {
    private BukuRepository bukuRepository;
    private AnggotaRepository anggotaRepository;
    private PeminjamanRepository peminjamanRepository;

    public LaporanService(BukuRepository bukuRepository, AnggotaRepository anggotaRepository, PeminjamanRepository peminjamanRepository) {
        this.bukuRepository = bukuRepository;
        this.anggotaRepository = anggotaRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    public void bukuTerpopuler() {
        List<Buku> semuaBuku = bukuRepository.findAll();

        System.out.println("=== LAPORAN JUMLAH PEMINJAMAN PER BUKU ===");
        for (Buku buku : semuaBuku) {
            List<Peminjaman> riwayat = peminjamanRepository.findByBukuId(buku.getId());
            System.out.println(buku.getJudul() + " - dipinjam " + riwayat.size() + " kali");
        }
    }

    public void anggtotaDendaTerbanyak() {
        List<Anggota> semuaAnggota = anggotaRepository.findAll();

        System.out.println("=== LAPORAN TOTAL DENDA PER ANGGOTA ===");
        for (Anggota anggota : semuaAnggota) {
            System.out.println(anggota.getNama() + " - total denda: Rp" + anggota.getTotalDendaBelumBayar());
        }
    }

    public void statusStok() {
        List<Buku> semuaBuku = bukuRepository.findAll();
        List<Peminjaman> semuaPeminjaman = peminjamanRepository.findAll();

        int totalStokTersedia = 0;
        for ( Buku buku : semuaBuku) {
            totalStokTersedia += buku.getStok();
        }

        int sedangDipinjam = 0;
        for (Peminjaman peminjaman : semuaPeminjaman) {
            if (peminjaman.getStatus() == StatusPeminjaman.DIPINJAM) {
                sedangDipinjam++;
            }
        }

        System.out.println("=== LAPORAN STATUS STOK ===");
        System.out.println("Total Stok Tersedia: " + totalStokTersedia);
        System.out.println("Total Sedang Dipinjam: " + sedangDipinjam);
    }
}
