package com.farrel.perpustakaan.repository;

import com.farrel.perpustakaan.model.Peminjaman;
import java.util.List;

public interface PeminjamanRepository {
    void save(Peminjaman peminjaman);
    List<Peminjaman> findAll();
    List<Peminjaman> findByAnggotaId(int id);
    List<Peminjaman> findByBukuId(int id);
    void update(Peminjaman peminjaman);
}
