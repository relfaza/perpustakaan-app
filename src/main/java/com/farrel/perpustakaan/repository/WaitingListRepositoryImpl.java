package com.farrel.perpustakaan.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.farrel.perpustakaan.model.Anggota;
import com.farrel.perpustakaan.model.Buku;
import com.farrel.perpustakaan.model.WaitingList;

public class WaitingListRepositoryImpl implements WaitingListRepository {
    private Connection connection;

    public WaitingListRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(WaitingList waitingList) {
        String sql = "INSERT INTO waiting_list (id_buku, id_anggota, tanggal_daftar_tunggu) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, waitingList.getBuku().getId());
            stmt.setInt(2, waitingList.getAnggota().getId());
            stmt.setDate(3, Date.valueOf(waitingList.getTanggalDaftarTunggu()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan waiting list: " + e.getMessage(), e);
        }
    }

    @Override
    public List<WaitingList> findByBukuId(int id) {
        List<WaitingList> daftarTunggu = new ArrayList<>();
        String sql = "SELECT * FROM waiting_list WHERE id_buku = ? ORDER BY tanggal_daftar_tunggu ASC, id ASC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    WaitingList penunggu = new WaitingList();
                    penunggu.setId(rs.getInt("id"));

                    Buku buku = new Buku();
                    buku.setId(id);
                    penunggu.setBuku(buku);

                    Anggota anggota = new Anggota();
                    anggota.setId(rs.getInt("id_anggota"));
                    penunggu.setAnggota(anggota);

                    penunggu.setTanggalDaftarTunggu(rs.getDate("tanggal_daftar_tunggu").toLocalDate());

                    daftarTunggu.add(penunggu);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil waiting list: " + e.getMessage(), e);
        }

        return daftarTunggu;
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM waiting_list WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus waiting list: " + e.getMessage(), e);
        }
    }

}
