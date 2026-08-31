package com.farrel.perpustakaan.model;

public enum TipeAnggota {
    REGULAR(7, 2),
    PREMIUM(14, 5);

    private final int durasiPinjam;
    private final int limitPinjam;

    TipeAnggota(int durasiPinjam, int limitPinjam) {
        this.durasiPinjam = durasiPinjam;
        this.limitPinjam = limitPinjam;
    }

    public int getDurasiPinjam() { return durasiPinjam; }
    public int getLimitPinjam() { return limitPinjam; }
}
