package com.farrel.perpustakaan.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Peminjaman {
    private int id;
    private Buku buku;
    private Anggota anggota;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalJatuhTempo;
    private LocalDate  tanggalKembali;
    private StatusPeminjaman status;
    private BigDecimal dendaDibayar;
    
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public Buku getBuku() {
        return buku;
    }
    public void setBuku(Buku buku) {
        this.buku = buku;
    }
    public Anggota getAnggota() {
        return anggota;
    }
    public void setAnggota(Anggota anggota) {
        this.anggota = anggota;
    }
    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }
    public void setTanggalPinjam(LocalDate tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }
    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }
    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }
    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }
    public void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }
    public StatusPeminjaman getStatus() {
        return status;
    }
    public void setStatus(StatusPeminjaman status) {
        this.status = status;
    }
    public BigDecimal getDendaDibayar() {
        return dendaDibayar;
    }
    public void setDendaDibayar(BigDecimal dendaDibayar) {
        this.dendaDibayar = dendaDibayar;
    }

    public boolean isTelat() {
        if (tanggalKembali == null || tanggalJatuhTempo == null) {
            return false;
        }

        return tanggalKembali.isAfter(tanggalJatuhTempo);
    }

    public BigDecimal hitungDenda() {
        if (!isTelat()) {
            return BigDecimal.ZERO;
        }

        long hariTerlambat = ChronoUnit.DAYS.between(tanggalJatuhTempo, tanggalKembali);

        BigDecimal dendaPerHari = BigDecimal.valueOf(2000);
        BigDecimal total = BigDecimal.valueOf(hariTerlambat).multiply(dendaPerHari);

        return total;
           
    }

    
}
