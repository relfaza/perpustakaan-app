package com.farrel.perpustakaan.model;

import java.time.LocalDate;

public class WaitingList {
    private int id;
    private Buku buku;
    private Anggota anggota;
    private LocalDate tanggalDaftarTunggu;
    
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
    public LocalDate getTanggalDaftarTunggu() {
        return tanggalDaftarTunggu;
    }
    public void setTanggalDaftarTunggu(LocalDate tanggalDaftarTunggu) {
        this.tanggalDaftarTunggu = tanggalDaftarTunggu;
    }

}
