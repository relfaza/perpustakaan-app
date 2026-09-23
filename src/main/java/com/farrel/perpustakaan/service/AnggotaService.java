package com.farrel.perpustakaan.service;

import com.farrel.perpustakaan.model.Anggota;
import com.farrel.perpustakaan.model.TipeAnggota;
import com.farrel.perpustakaan.repository.AnggotaRepository;

public class AnggotaService { 
    private AnggotaRepository anggotaRepository;

    public AnggotaService(AnggotaRepository anggotaRepository) {
        this.anggotaRepository = anggotaRepository;
    }

    public void daftarAnggota(Anggota anggota){
        anggotaRepository.save(anggota);
    }

    public void upgradeDowngradeTipe(int id, TipeAnggota tipeBaru) {
        Anggota anggota = anggotaRepository.findById(id);
        if (anggota != null) {
            anggota.setTipe(tipeBaru);
            anggotaRepository.update(anggota);
        }
    }

    public void hapusAnggota(int id) {
        anggotaRepository.delete(id);
    }
}
