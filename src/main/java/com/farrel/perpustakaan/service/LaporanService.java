package com.farrel.perpustakaan.service;

import com.farrel.perpustakaan.model.*;
import com.farrel.perpustakaan.repository.*;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        System.out.println("=== LAPORAN TOP 3 BUKU TERPOPULER ===");
        if (semuaBuku.isEmpty()) {
            System.out.println("Belum ada data buku.");
            return;
        }

        Map<Integer, Integer> jumlahPinjam = new HashMap<>();
        for (Buku buku : semuaBuku) {
            jumlahPinjam.put(buku.getId(), peminjamanRepository.findByBukuId(buku.getId()).size());
        }

        List<Buku> topBuku = semuaBuku.stream()
                .sorted(Comparator.comparingInt((Buku b) -> jumlahPinjam.getOrDefault(b.getId(), 0)).reversed())
                .limit(3)
                .toList();

        int rank = 1;
        for (Buku buku : topBuku) {
            int totalPinjam = jumlahPinjam.getOrDefault(buku.getId(), 0);
            System.out.println(rank++ + ". " + buku.getJudul() + " - dipinjam " + totalPinjam + " kali");
        }
    }

    public void anggotaDendaTerbanyak() {
        List<Anggota> semuaAnggota = anggotaRepository.findAll();

        System.out.println("=== LAPORAN RANKING DENDA PER ANGGOTA ===");
        if (semuaAnggota.isEmpty()) {
            System.out.println("Belum ada data anggota.");
            return;
        }

        Map<Integer, BigDecimal> totalDendaDibayar = new HashMap<>();
        for (Anggota anggota : semuaAnggota) {
            BigDecimal total = peminjamanRepository.findByAnggotaId(anggota.getId()).stream()
                    .map(Peminjaman::getDendaDibayar)
                    .filter(d -> d != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            totalDendaDibayar.put(anggota.getId(), total);
        }

        List<Anggota> rankingAnggota = semuaAnggota.stream()
                .sorted(Comparator.comparing((Anggota a) -> totalDendaDibayar.getOrDefault(a.getId(), BigDecimal.ZERO)).reversed())
                .toList();

        int rank = 1;
        for (Anggota anggota : rankingAnggota) {
            BigDecimal totalDenda = totalDendaDibayar.getOrDefault(anggota.getId(), BigDecimal.ZERO);
            System.out.println(rank++ + ". " + anggota.getNama() + " - total denda dibayar: Rp" + totalDenda);
        }
    }

    public void statusStok() {
        List<Buku> semuaBuku = bukuRepository.findAll();
        List<Peminjaman> semuaPeminjaman = peminjamanRepository.findAll();

        int totalStokTersedia = 0;
        for (Buku buku : semuaBuku) {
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
