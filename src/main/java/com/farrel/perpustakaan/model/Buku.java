package com.farrel.perpustakaan.model;

import java.math.BigDecimal;

public class Buku {
    private int id;
    private String judul;
    private String penulis;
    private String kategori;
    private int jumlahHalaman;
    private BigDecimal harga;
    private int stok;

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }
    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenulis() {
        return penulis;
    }
    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    public String getKategori() {
        return kategori;
    }
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getJumlahHalaman() {
        return jumlahHalaman;
    }
    public void setJumlahHalaman(int jumlahHalaman) {
        this.jumlahHalaman = jumlahHalaman;
    }

    public BigDecimal getHarga() {
        return harga;
    }
    public void setHarga(BigDecimal harga) {
        this.harga = harga;
    }
    
    public int getStok() {
        return stok;
    }
    public void setStok(int stok) {
        this.stok = stok;
    }
}
