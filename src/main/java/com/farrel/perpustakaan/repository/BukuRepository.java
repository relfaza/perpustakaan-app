package com.farrel.perpustakaan.repository;

import java.util.List;

import com.farrel.perpustakaan.model.Buku;

public interface BukuRepository {
    void save(Buku buku);
    List<Buku> findAll();
    Buku findById(int id);
    List<Buku> findByJudulOrPenulisOrKategori(String keyword);
    void update(Buku buku);
    void delete(int id);
}
