package com.farrel.perpustakaan.model;

public enum TipeAnggota {
    REGULAR(7, 2),
    PREMIUM(14, 5);

    private final int loanPeriod; // Durasi pinjam buku dalam hari
    private final int loanLimit;  // Maksimal buku boleh di pinjam

    TipeAnggota(int loanPeriod, int loanLimit) {
        this.loanPeriod = loanPeriod;
        this.loanLimit = loanLimit;
    }

    public int getLoanPeriod() {
        return loanPeriod;
    }

    public int getLoanLimit() {
        return loanLimit;
    }
}
