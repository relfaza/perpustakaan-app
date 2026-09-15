package com.farrel.perpustakaan.repository;

import java.util.List;

import com.farrel.perpustakaan.model.Buku;

public interface BukuRepository {
    Buku save();
    List<Buku> findAll();
}
