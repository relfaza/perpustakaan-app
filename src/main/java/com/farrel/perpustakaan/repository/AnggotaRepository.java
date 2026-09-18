package com.farrel.perpustakaan.repository;

import com.farrel.perpustakaan.model.Anggota;
import java.util.List;

public interface AnggotaRepository {
    void save(Anggota anggota);
    List<Anggota> findAll();
    Anggota findById(int id);
    void update(Anggota anggota);
    void delete(int id);
} 
