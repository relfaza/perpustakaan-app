package com.farrel.perpustakaan;

import com.farrel.perpustakaan.exceptions.AnggotaMemilikiDendaException;
import com.farrel.perpustakaan.exceptions.LimitPinjamTercapaiException;
import com.farrel.perpustakaan.exceptions.StokTidakTersediaException;
import com.farrel.perpustakaan.model.*;
import com.farrel.perpustakaan.repository.*;
import com.farrel.perpustakaan.service.PeminjamanService;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.*;

public class PeminjamanServiceTest {

    private InMemoryBukuRepo bukuRepo;
    private InMemoryAnggotaRepo anggotaRepo;
    private InMemoryPeminjamanRepo peminjamanRepo;
    private InMemoryWaitingListRepo waitingListRepo;
    private PeminjamanService service;

    @Before
    public void setUp() {
        bukuRepo = new InMemoryBukuRepo();
        anggotaRepo = new InMemoryAnggotaRepo();
        peminjamanRepo = new InMemoryPeminjamanRepo();
        waitingListRepo = new InMemoryWaitingListRepo();
        service = new PeminjamanService(peminjamanRepo, bukuRepo, anggotaRepo, waitingListRepo);
    }

    @Test(expected = IllegalArgumentException.class)
    public void pinjamBukuHarusGagalJikaBukuTidakDitemukan() throws Exception {
        Anggota anggota = createAnggota(1, "Budi", TipeAnggota.REGULAR, BigDecimal.ZERO);
        anggotaRepo.save(anggota);

        service.peminjamanBuku(1, 999);
    }

    @Test(expected = IllegalArgumentException.class)
    public void pinjamBukuHarusGagalJikaAnggotaTidakDitemukan() throws Exception {
        Buku buku = createBuku(1, "Clean Code", 2);
        bukuRepo.save(buku);

        service.peminjamanBuku(999, 1);
    }

    @Test
    public void pinjamBukuStokHabisMasukWaitingListTanpaDuplikat() {
        Buku buku = createBuku(1, "Java", 0);
        Anggota anggota = createAnggota(1, "Ani", TipeAnggota.REGULAR, BigDecimal.ZERO);
        bukuRepo.save(buku);
        anggotaRepo.save(anggota);

        try {
            service.peminjamanBuku(1, 1);
            fail("Seharusnya melempar StokTidakTersediaException");
        } catch (StokTidakTersediaException expected) {
            // expected
        } catch (Exception e) {
            fail("Exception tidak sesuai: " + e);
        }

        try {
            service.peminjamanBuku(1, 1);
            fail("Seharusnya melempar StokTidakTersediaException");
        } catch (StokTidakTersediaException expected) {
            // expected
        } catch (Exception e) {
            fail("Exception tidak sesuai: " + e);
        }

        assertEquals(1, waitingListRepo.findByBukuId(1).size());
    }

    @Test
    public void kembalikanBukuTelatBayarDendaLangsungDanAnggotaBisaPinjamLagi() throws Exception {
        Buku buku = createBuku(1, "Algoritma", 1);
        Anggota anggota = createAnggota(1, "Citra", TipeAnggota.REGULAR, BigDecimal.ZERO);
        bukuRepo.save(buku);
        anggotaRepo.save(anggota);

        Peminjaman p = new Peminjaman();
        p.setId(1);
        p.setBuku(buku);
        p.setAnggota(anggota);
        p.setTanggalPinjam(LocalDate.now().minusDays(10));
        p.setTanggalJatuhTempo(LocalDate.now().minusDays(3));
        p.setStatus(StatusPeminjaman.DIPINJAM);
        p.setDendaDibayar(BigDecimal.ZERO);
        peminjamanRepo.save(p);
        buku.setStok(0);

        service.kembalikanBuku(1);

        Peminjaman updated = peminjamanRepo.findById(1);
        assertEquals(StatusPeminjaman.SELESAI, updated.getStatus());
        assertEquals(0, BigDecimal.valueOf(6000).compareTo(updated.getDendaDibayar()));
        assertEquals(1, bukuRepo.findById(1).getStok());
        assertEquals(0, BigDecimal.ZERO.compareTo(anggotaRepo.findById(1).getTotalDendaBelumBayar()));

        // Anggota bisa meminjam kembali setelah denda dibayar langsung saat pengembalian
        service.peminjamanBuku(1, 1);
        assertEquals(0, bukuRepo.findById(1).getStok());
    }

    @Test(expected = IllegalStateException.class)
    public void kembalikanBukuDuaKaliHarusDitolak() {
        Buku buku = createBuku(1, "Struktur Data", 1);
        Anggota anggota = createAnggota(1, "Doni", TipeAnggota.REGULAR, BigDecimal.ZERO);
        bukuRepo.save(buku);
        anggotaRepo.save(anggota);

        Peminjaman p = new Peminjaman();
        p.setId(1);
        p.setBuku(buku);
        p.setAnggota(anggota);
        p.setTanggalPinjam(LocalDate.now().minusDays(2));
        p.setTanggalJatuhTempo(LocalDate.now().plusDays(5));
        p.setStatus(StatusPeminjaman.DIPINJAM);
        p.setDendaDibayar(BigDecimal.ZERO);
        peminjamanRepo.save(p);

        service.kembalikanBuku(1);
        service.kembalikanBuku(1);
    }

    @Test
    public void kembalikanBukuMenghapusAntrianPertamaWaitingList() {
        Buku buku = createBuku(1, "Design Patterns", 0);
        Anggota peminjam = createAnggota(1, "Eko", TipeAnggota.REGULAR, BigDecimal.ZERO);
        Anggota penunggu = createAnggota(2, "Fajar", TipeAnggota.PREMIUM, BigDecimal.ZERO);
        bukuRepo.save(buku);
        anggotaRepo.save(peminjam);
        anggotaRepo.save(penunggu);

        WaitingList wl = new WaitingList();
        wl.setId(1);
        wl.setBuku(buku);
        wl.setAnggota(penunggu);
        wl.setTanggalDaftarTunggu(LocalDate.now().minusDays(1));
        waitingListRepo.save(wl);

        Peminjaman p = new Peminjaman();
        p.setId(1);
        p.setBuku(buku);
        p.setAnggota(peminjam);
        p.setTanggalPinjam(LocalDate.now().minusDays(1));
        p.setTanggalJatuhTempo(LocalDate.now().plusDays(6));
        p.setStatus(StatusPeminjaman.DIPINJAM);
        p.setDendaDibayar(BigDecimal.ZERO);
        peminjamanRepo.save(p);

        service.kembalikanBuku(1);

        assertTrue(waitingListRepo.findByBukuId(1).isEmpty());
    }

    @Test(expected = LimitPinjamTercapaiException.class)
    public void pinjamMelebihiLimitHarusDitolak() throws Exception {
        Buku buku = createBuku(1, "Refactoring", 5);
        Anggota anggota = createAnggota(1, "Gita", TipeAnggota.REGULAR, BigDecimal.ZERO);
        bukuRepo.save(buku);
        anggotaRepo.save(anggota);

        service.peminjamanBuku(1, 1);
        service.peminjamanBuku(1, 1);
        service.peminjamanBuku(1, 1); // REGULAR limit = 2
    }

    @Test(expected = AnggotaMemilikiDendaException.class)
    public void pinjamDenganDendaBelumBayarHarusDitolak() throws Exception {
        Buku buku = createBuku(1, "DDD", 3);
        Anggota anggota = createAnggota(1, "Hadi", TipeAnggota.REGULAR, BigDecimal.valueOf(4000));
        bukuRepo.save(buku);
        anggotaRepo.save(anggota);

        service.peminjamanBuku(1, 1);
    }

    private Buku createBuku(int id, String judul, int stok) {
        Buku b = new Buku();
        b.setId(id);
        b.setJudul(judul);
        b.setPenulis("Penulis");
        b.setKategori("Teknologi");
        b.setJumlahHalaman(200);
        b.setHarga(BigDecimal.valueOf(100000));
        b.setStok(stok);
        return b;
    }

    private Anggota createAnggota(int id, String nama, TipeAnggota tipe, BigDecimal denda) {
        Anggota a = new Anggota();
        a.setId(id);
        a.setNama(nama);
        a.setTipe(tipe);
        a.setTotalDendaBelumBayar(denda);
        return a;
    }

    private static class InMemoryBukuRepo implements BukuRepository {
        private final Map<Integer, Buku> store = new LinkedHashMap<>();

        @Override public void save(Buku buku) { store.put(buku.getId(), buku); }
        @Override public List<Buku> findAll() { return new ArrayList<>(store.values()); }
        @Override public Buku findById(int id) { return store.get(id); }
        @Override public List<Buku> findByJudulOrPenulisOrKategori(String keyword) { return findAll(); }
        @Override public void update(Buku buku) { store.put(buku.getId(), buku); }
        @Override public void delete(int id) { store.remove(id); }
    }

    private static class InMemoryAnggotaRepo implements AnggotaRepository {
        private final Map<Integer, Anggota> store = new LinkedHashMap<>();

        @Override public void save(Anggota anggota) { store.put(anggota.getId(), anggota); }
        @Override public List<Anggota> findAll() { return new ArrayList<>(store.values()); }
        @Override public Anggota findById(int id) { return store.get(id); }
        @Override public void update(Anggota anggota) { store.put(anggota.getId(), anggota); }
        @Override public void delete(int id) { store.remove(id); }
    }

    private static class InMemoryPeminjamanRepo implements PeminjamanRepository {
        private final Map<Integer, Peminjaman> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public void save(Peminjaman p) {
            if (p.getId() == 0) {
                p.setId(seq++);
            } else {
                seq = Math.max(seq, p.getId() + 1);
            }
            store.put(p.getId(), p);
        }

        @Override public List<Peminjaman> findAll() { return new ArrayList<>(store.values()); }
        @Override public Peminjaman findById(int id) { return store.get(id); }

        @Override
        public List<Peminjaman> findByAnggotaId(int id) {
            return store.values().stream()
                    .filter(p -> p.getAnggota() != null && p.getAnggota().getId() == id)
                    .toList();
        }

        @Override
        public List<Peminjaman> findByBukuId(int id) {
            return store.values().stream()
                    .filter(p -> p.getBuku() != null && p.getBuku().getId() == id)
                    .toList();
        }

        @Override public void update(Peminjaman p) { store.put(p.getId(), p); }
    }

    private static class InMemoryWaitingListRepo implements WaitingListRepository {
        private final Map<Integer, WaitingList> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public void save(WaitingList wl) {
            if (wl.getId() == 0) {
                wl.setId(seq++);
            } else {
                seq = Math.max(seq, wl.getId() + 1);
            }
            store.put(wl.getId(), wl);
        }

        @Override
        public List<WaitingList> findByBukuId(int id) {
            return store.values().stream()
                    .filter(w -> w.getBuku() != null && w.getBuku().getId() == id)
                    .sorted(Comparator.comparing(WaitingList::getTanggalDaftarTunggu).thenComparingInt(WaitingList::getId))
                    .toList();
        }

        @Override public void delete(int id) { store.remove(id); }
    }
}
