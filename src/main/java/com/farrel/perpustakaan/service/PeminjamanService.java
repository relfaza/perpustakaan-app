package com.farrel.perpustakaan.service;

import com.farrel.perpustakaan.exceptions.*;
import com.farrel.perpustakaan.repository.*;
import com.farrel.perpustakaan.model.*;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PeminjamanService {
    private PeminjamanRepository peminjamanRepository;
    private BukuRepository bukuRepository;
    private AnggotaRepository anggotaRepository;
    private WaitingListRepository waitingListRepository;

    public PeminjamanService(
        PeminjamanRepository peminjamanRepository, BukuRepository bukuRepository, 
        AnggotaRepository anggotaRepository, WaitingListRepository waitingListRepository) {
        this.peminjamanRepository = peminjamanRepository;
        this.bukuRepository = bukuRepository;
        this.anggotaRepository = anggotaRepository;
        this.waitingListRepository = waitingListRepository;
    }

    public void peminjamanBuku(int idAnggota, int idBuku) throws StokTidakTersediaException, AnggotaMemilikiDendaException, LimitPinjamTercapaiException {

        Buku buku = bukuRepository.findById(idBuku);
        if (buku == null) {
            throw new IllegalArgumentException("Buku dengan ID " + idBuku + " tidak ditemukan.");
        }

        Anggota anggota = anggotaRepository.findById(idAnggota);
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota dengan ID " + idAnggota + " tidak ditemukan.");
        }

        if (buku.getStok() <= 0) {
            List<WaitingList> antrianSaatIni = waitingListRepository.findByBukuId(idBuku);
            boolean sudahAntri = antrianSaatIni.stream()
                    .anyMatch(w -> w.getAnggota() != null && w.getAnggota().getId() == idAnggota);
            if (!sudahAntri) {
                WaitingList waitingList = new WaitingList();
                waitingList.setBuku(buku);
                waitingList.setAnggota(anggota);
                waitingList.setTanggalDaftarTunggu(LocalDate.now());
                waitingListRepository.save(waitingList);
            }
            throw new StokTidakTersediaException("Stok '" + buku.getJudul() + "' habis, anggota masuk waiting list.");
        }

        BigDecimal dendaBelumBayar = anggota.getTotalDendaBelumBayar() != null
                ? anggota.getTotalDendaBelumBayar()
                : BigDecimal.ZERO;
        if (dendaBelumBayar.compareTo(BigDecimal.ZERO) > 0) {
            throw new AnggotaMemilikiDendaException("Masih ada denda belum dibayar: Rp" + dendaBelumBayar);
        }

        if (anggota.getTipe() == null) {
            throw new IllegalStateException("Tipe anggota tidak valid untuk ID " + idAnggota + ".");
        }

        List<Peminjaman> riwayat = peminjamanRepository.findByAnggotaId(idAnggota);
        long sedangDipinjam = riwayat.stream().filter(p -> p.getStatus() == StatusPeminjaman.DIPINJAM).count();
        if (sedangDipinjam >= anggota.getTipe().getLimitPinjam()) {
            throw new LimitPinjamTercapaiException("Limit pinjam (" + anggota.getTipe().getLimitPinjam() + ") sudah tercapai.");
        }

        Peminjaman peminjaman = new Peminjaman();
        peminjaman.setBuku(buku);
        peminjaman.setAnggota(anggota);
        peminjaman.setTanggalPinjam(LocalDate.now());
        peminjaman.setTanggalJatuhTempo(LocalDate.now().plusDays(anggota.getTipe().getDurasiPinjam()));
        peminjaman.setStatus(StatusPeminjaman.DIPINJAM);
        peminjaman.setDendaDibayar(BigDecimal.ZERO);
        peminjamanRepository.save(peminjaman);

        buku.setStok(buku.getStok() - 1);
        bukuRepository.update(buku);
    }

    public void kembalikanBuku(int idPeminjaman) {
        Peminjaman peminjaman = peminjamanRepository.findById(idPeminjaman);
        if (peminjaman == null) {
            throw new IllegalArgumentException("Data peminjaman dengan ID " + idPeminjaman + " tidak ditemukan.");
        }

        if (peminjaman.getStatus() == StatusPeminjaman.SELESAI) {
            throw new IllegalStateException("Peminjaman dengan ID " + idPeminjaman + " sudah dikembalikan sebelumnya.");
        }

        peminjaman.setTanggalKembali(LocalDate.now());

        if (peminjaman.isTelat()) {
            BigDecimal denda = peminjaman.hitungDenda();
            peminjaman.setDendaDibayar(denda);
            System.out.println("Pengembalian terlambat. Denda yang dibayar langsung: Rp" + denda);
        } else {
            peminjaman.setDendaDibayar(BigDecimal.ZERO);
        }

        peminjaman.setStatus(StatusPeminjaman.SELESAI);
        peminjamanRepository.update(peminjaman);

        Buku buku = bukuRepository.findById(peminjaman.getBuku().getId());
        if (buku != null) {
            buku.setStok(buku.getStok() + 1);
            bukuRepository.update(buku);

            List<WaitingList> penunggu = waitingListRepository.findByBukuId(buku.getId());
            if (!penunggu.isEmpty()) {
                WaitingList antrianPertama = penunggu.get(0);
                int idPenunggu = antrianPertama.getAnggota().getId();
                Anggota anggotaPenunggu = anggotaRepository.findById(idPenunggu);
                String namaPenunggu = anggotaPenunggu != null ? anggotaPenunggu.getNama() : "Anggota #" + idPenunggu;

                System.out.println("Notifikasi Waiting List: Buku '" + buku.getJudul()
                        + "' sekarang tersedia untuk " + namaPenunggu + " (ID: " + idPenunggu + ").");
                waitingListRepository.delete(antrianPertama.getId());
            }
        }
    }
}
