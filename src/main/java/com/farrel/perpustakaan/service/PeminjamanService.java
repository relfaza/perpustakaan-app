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
        Anggota anggota = anggotaRepository.findById(idAnggota);

        if (buku.getStok() <= 0) {
            WaitingList waitingList = new WaitingList();
            waitingList.setBuku(buku);
            waitingList.setAnggota(anggota);
            waitingList.setTanggalDaftarTunggu(LocalDate.now());
            waitingListRepository.save(waitingList);
            throw new StokTidakTersediaException("Stok '" + buku.getJudul() + "' habis, masuk waiting list.");
        }

        if (anggota.getTotalDendaBelumBayar().compareTo(BigDecimal.ZERO) > 0) {
            throw new AnggotaMemilikiDendaException("Masih ada denda belum dibayar: " + anggota.getTotalDendaBelumBayar());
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
        if (peminjaman == null) return; 

        peminjaman.setTanggalKembali(LocalDate.now());

        if (peminjaman.isTelat()) {
            BigDecimal denda = peminjaman.hitungDenda();
            peminjaman.setDendaDibayar(denda);

            Anggota anggotaLengkap = anggotaRepository.findById(peminjaman.getAnggota().getId());
            anggotaLengkap.setTotalDendaBelumBayar(anggotaLengkap.getTotalDendaBelumBayar().add(denda));

            anggotaRepository.update(anggotaLengkap); 
        }

        peminjaman.setStatus(StatusPeminjaman.SELESAI);
        peminjamanRepository.update(peminjaman);

        Buku buku = bukuRepository.findById(peminjaman.getBuku().getId());
        buku.setStok(buku.getStok() + 1);
        bukuRepository.update(buku);

        List<WaitingList> penunggu = waitingListRepository.findByBukuId(buku.getId());
        if (!penunggu.isEmpty()) {
            System.out.println("Buku '" + buku.getJudul() + "' tersedia untuk " + penunggu.get(0).getAnggota().getId());
        }

    }
}
