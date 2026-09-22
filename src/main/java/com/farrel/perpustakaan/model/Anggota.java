package com.farrel.perpustakaan.model;

import java.math.BigDecimal;

public class Anggota {
    private int id;
    private String nama;
    private TipeAnggota tipe;
    private BigDecimal totalDendaBelumBayar;
    
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNama() {
        return nama;
    }
    public void setNama(String nama) {
        this.nama = nama;
    }
    public TipeAnggota getTipe() {
        return tipe;
    }
    public void setTipe(TipeAnggota tipe) {
        this.tipe = tipe;
    }
    public BigDecimal getTotalDendaBelumBayar() {
        return totalDendaBelumBayar;
    }
    public void setTotalDendaBelumBayar(BigDecimal totalDendaBelumBayar) {
        this.totalDendaBelumBayar = totalDendaBelumBayar;
    }
}
