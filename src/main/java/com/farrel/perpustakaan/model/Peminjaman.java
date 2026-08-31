package com.farrel.perpustakaan.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Peminjaman {
    private int id;
    private Buku book;
    private Anggota member;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalJatuhTempo;
    private LocalDate  tanggalKembali;
    private StatusPeminjaman status;
    private double dendaDibaayar;
    
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public Buku getBook() {
        return book;
    }
    public void setBook(Buku book) {
        this.book = book;
    }
    public Anggota getMember() {
        return member;
    }
    public void setMember(Anggota member) {
        this.member = member;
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
    public double getDendaDibaayar() {
        return dendaDibaayar;
    }
    public void setDendaDibaayar(double dendaDibaayar) {
        this.dendaDibaayar = dendaDibaayar;
    }

    public boolean isTelat() {
        return tanggalKembali.isAfter(tanggalJatuhTempo);
    }

    public double hitungDenda() {
        if (!isTelat()) {
            return 0;
        }

        long hariTerlambat = ChronoUnit.DAYS.between( 
            tanggalJatuhTempo,
            tanggalKembali
        );

        double dendaPerHari = 2000;
        double total = hariTerlambat * dendaPerHari;

        return total;
           
    }

    
}
