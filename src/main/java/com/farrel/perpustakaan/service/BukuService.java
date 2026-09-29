package com.farrel.perpustakaan.service;

import com.farrel.perpustakaan.model.Buku;
import com.farrel.perpustakaan.repository.BukuRepository;
import java.util.List;

public class BukuService {
    private BukuRepository bukuRepository;

    public BukuService(BukuRepository bukuRepository) {
        this.bukuRepository = bukuRepository;
    }

    public void tambahBuku(Buku buku) {
        bukuRepository.save(buku);
    }

    public List<Buku> tampilkanSemuaBuku() {
        return bukuRepository.findAll();
    }

    public List<Buku> cariBuku(String keyword) {
        return bukuRepository.findByJudulOrPenulisOrKategori(keyword);
    }

    public void editBuku(Buku buku) {
        bukuRepository.update(buku);
    }

    public void hapusBuku(int id) {
        bukuRepository.delete(id);
    }
    
}
