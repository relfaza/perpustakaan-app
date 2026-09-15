package com.farrel.perpustakaan.repository;

import com.farrel.perpustakaan.model.Buku;

public interface BukuRepository {
    Buku save();
    <Buku> findAll(); 
}
