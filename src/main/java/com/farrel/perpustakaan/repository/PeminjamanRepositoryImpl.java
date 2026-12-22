package com.farrel.perpustakaan.repository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

import com.farrel.perpustakaan.model.Anggota;
import com.farrel.perpustakaan.model.Buku;
import com.farrel.perpustakaan.model.Peminjaman;
import com.farrel.perpustakaan.model.StatusPeminjaman;

public class PeminjamanRepositoryImpl implements PeminjamanRepository {
    private Connection connection;

    public PeminjamanRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Peminjaman peminjaman) {
        String sql = "INSERT INTO peminjaman (id_buku, id_anggota, tanggal_pinjam, tanggal_jatuh_tempo, tanggal_kembali, status, denda_dibayar) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, peminjaman.getBuku().getId());
            stmt.setInt(2, peminjaman.getAnggota().getId());
            stmt.setDate(3, Date.valueOf(peminjaman.getTanggalPinjam()));
            stmt.setDate(4, Date.valueOf(peminjaman.getTanggalJatuhTempo()));

            if (peminjaman.getTanggalKembali() != null) {
                stmt.setDate(5, Date.valueOf(peminjaman.getTanggalKembali()));
            } else {
                stmt.setNull(5, Types.DATE);
            }

            if (peminjaman.getStatus() != null) {
                stmt.setString(6, peminjaman.getStatus().name());
            } else {
                stmt.setNull(6, Types.VARCHAR);
            }

            BigDecimal denda = peminjaman.getDendaDibayar() != null
                    ? peminjaman.getDendaDibayar()
                    : BigDecimal.ZERO;
            stmt.setBigDecimal(7, denda);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan peminjaman: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Peminjaman> findAll() {
        List<Peminjaman> daftarPeminjam = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman ORDER BY id ASC";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarPeminjam.add(mapResultSetToPeminjaman(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar peminjaman: " + e.getMessage(), e);
        }

        return daftarPeminjam;
    }

    @Override
    public Peminjaman findById(int id) {
        Peminjaman peminjaman = null;
        String sql = "SELECT * FROM peminjaman WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    peminjaman = mapResultSetToPeminjaman(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari peminjaman berdasarkan ID: " + e.getMessage(), e);
        }

        return peminjaman;
    }

    @Override
    public List<Peminjaman> findByAnggotaId(int id) {
        List<Peminjaman> daftarDipinjam = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman WHERE id_anggota = ? ORDER BY id ASC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    daftarDipinjam.add(mapResultSetToPeminjaman(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat peminjaman anggota: " + e.getMessage(), e);
        }

        return daftarDipinjam;
    }

    @Override
    public List<Peminjaman> findByBukuId(int id) {
        List<Peminjaman> daftarPeminjamBuku = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman WHERE id_buku = ? ORDER BY id ASC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    daftarPeminjamBuku.add(mapResultSetToPeminjaman(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil riwayat peminjaman buku: " + e.getMessage(), e);
        }

        return daftarPeminjamBuku;
    }

    @Override
    public void update(Peminjaman peminjaman) {
        String sql = "UPDATE peminjaman SET tanggal_kembali = ?, status = ?, denda_dibayar = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            if (peminjaman.getTanggalKembali() != null) {
                stmt.setDate(1, Date.valueOf(peminjaman.getTanggalKembali()));
            } else {
                stmt.setNull(1, Types.DATE);
            }

            if (peminjaman.getStatus() != null) {
                stmt.setString(2, peminjaman.getStatus().name());
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }

            BigDecimal denda = peminjaman.getDendaDibayar() != null
                    ? peminjaman.getDendaDibayar()
                    : BigDecimal.ZERO;
            stmt.setBigDecimal(3, denda);
            stmt.setInt(4, peminjaman.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui peminjaman: " + e.getMessage(), e);
        }
    }

    private Peminjaman mapResultSetToPeminjaman(ResultSet rs) throws SQLException {
        Peminjaman peminjaman = new Peminjaman();
        peminjaman.setId(rs.getInt("id"));

        Buku buku = new Buku();
        buku.setId(rs.getInt("id_buku"));
        peminjaman.setBuku(buku);

        Anggota anggota = new Anggota();
        anggota.setId(rs.getInt("id_anggota"));
        peminjaman.setAnggota(anggota);

        Date tglPinjam = rs.getDate("tanggal_pinjam");
        if (tglPinjam != null) {
            peminjaman.setTanggalPinjam(tglPinjam.toLocalDate());
        }

        Date tglJatuhTempo = rs.getDate("tanggal_jatuh_tempo");
        if (tglJatuhTempo != null) {
            peminjaman.setTanggalJatuhTempo(tglJatuhTempo.toLocalDate());
        }

        Date tglKembali = rs.getDate("tanggal_kembali");
        peminjaman.setTanggalKembali(tglKembali != null ? tglKembali.toLocalDate() : null);

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            peminjaman.setStatus(StatusPeminjaman.valueOf(statusStr.toUpperCase()));
        }

        BigDecimal denda = rs.getBigDecimal("denda_dibayar");
        peminjaman.setDendaDibayar(denda != null ? denda : BigDecimal.ZERO);
        return peminjaman;
    }
}
