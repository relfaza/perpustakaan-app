package com.farrel.perpustakaan.repository;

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

            stmt.setBigDecimal(7, peminjaman.getDendaDibayar());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override 
    public List<Peminjaman> findAll() {
        List<Peminjaman> daftarPeminjam = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman";

        try (PreparedStatement stmt = connection.prepareStatement(sql); 
             ResultSet rs = stmt.executeQuery()) {
             
            while(rs.next()) {
                Peminjaman peminjaman = new Peminjaman();
                peminjaman.setId(rs.getInt("id"));

                Buku buku = new Buku();
                buku.setId(rs.getInt("id_buku"));
                peminjaman.setBuku(buku);

                Anggota anggota = new Anggota();
                anggota.setId(rs.getInt("id_anggota"));
                peminjaman.setAnggota(anggota);

                peminjaman.setTanggalPinjam(rs.getDate("tanggal_pinjam").toLocalDate());
                peminjaman.setTanggalJatuhTempo(rs.getDate("tanggal_jatuh_tempo").toLocalDate());

                Date tglKembali = rs.getDate("tanggal_kembali");
                if (tglKembali != null) {
                    peminjaman.setTanggalKembali(tglKembali.toLocalDate());
                } else {
                    peminjaman.setTanggalKembali(null);
                }

                String statusStr = rs.getString("status");
                if (statusStr != null) {
                    peminjaman.setStatus(StatusPeminjaman.valueOf(statusStr.toUpperCase()));
                } 

                peminjaman.setDendaDibayar(rs.getBigDecimal("denda_dibayar"));
                daftarPeminjam.add(peminjaman);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftarPeminjam;
    }

    @Override 
    public Peminjaman findById(int id) {
        Peminjaman peminjaman = null;
        String sql = "SELECT * FROM Peminjaman WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    peminjaman = new Peminjaman();
                    peminjaman.setId(rs.getInt("id"));

                    Buku buku = new Buku();
                    buku.setId(rs.getInt("id_buku"));
                    peminjaman.setBuku(buku);

                    Anggota anggota = new Anggota();
                    anggota.setId(rs.getInt("id_anggota"));
                    peminjaman.setAnggota(anggota);

                    peminjaman.setTanggalPinjam(rs.getDate("tanggal_pinjam").toLocalDate());
                    peminjaman.setTanggalJatuhTempo(rs.getDate("tanggal_jatuh_tempo").toLocalDate());

                    Date tglKembali = rs.getDate("tanggal_kembali");
                    if (tglKembali != null) { 
                        peminjaman.setTanggalKembali(tglKembali.toLocalDate());
                    }

                    peminjaman.setStatus(StatusPeminjaman.valueOf(rs.getString("status")));
                    peminjaman.setDendaDibayar(rs.getBigDecimal("denda_dibayar"));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return peminjaman;
    }

    @Override 
    public List<Peminjaman> findByAnggotaId(int id) {
        List<Peminjaman> daftarDipinjam = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman WHERE id_anggota = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Peminjaman infoPinjaman = new Peminjaman();
                    infoPinjaman.setId(rs.getInt("id"));
                    
                    Buku buku = new Buku();
                    buku.setId(rs.getInt("id_buku"));
                    infoPinjaman.setBuku(buku);

                    Anggota anggtota = new Anggota();
                    anggtota.setId(id);
                    infoPinjaman.setAnggota(anggtota);

                    infoPinjaman.setTanggalPinjam(rs.getDate("tanggal_pinjam").toLocalDate());
                    infoPinjaman.setTanggalJatuhTempo(rs.getDate("tanggal_jatuh_tempo").toLocalDate());

                    Date tglKembali = rs.getDate("tanggal_kembali");
                    if(tglKembali != null) {
                        infoPinjaman.setTanggalKembali(tglKembali.toLocalDate());
                    } else {
                        infoPinjaman.setTanggalKembali(null);
                    }

                    String statusStr = rs.getString("status");
                    if (statusStr != null) {
                        infoPinjaman.setStatus(StatusPeminjaman.valueOf(statusStr.toUpperCase()));
                    }

                    infoPinjaman.setDendaDibayar(rs.getBigDecimal("denda_dibayar"));
                    daftarDipinjam.add(infoPinjaman);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftarDipinjam;
    }

    @Override 
    public List<Peminjaman> findByBukuId(int id) {
        List<Peminjaman> daftarPeminjamBuku = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman WHERE id_buku = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Peminjaman infoPinjaman = new Peminjaman();
                    infoPinjaman.setId(rs.getInt("id"));

                    Buku buku = new Buku();
                    buku.setId(id); 
                    infoPinjaman.setBuku(buku);
                    
                    Anggota anggtota = new Anggota();
                    anggtota.setId(rs.getInt("id_anggota"));
                    infoPinjaman.setAnggota(anggtota);

                    infoPinjaman.setTanggalPinjam(rs.getDate("tanggal_pinjam").toLocalDate());
                    infoPinjaman.setTanggalJatuhTempo(rs.getDate("tanggal_jatuh_tempo").toLocalDate());

                    Date tglKembali = rs.getDate("tanggal_kembali");
                    if(tglKembali != null) {
                        infoPinjaman.setTanggalKembali(tglKembali.toLocalDate());
                    } else {
                        infoPinjaman.setTanggalKembali(null);
                    }

                    String statusStr = rs.getString("status");
                    if (statusStr != null) {
                        infoPinjaman.setStatus(StatusPeminjaman.valueOf(statusStr.toUpperCase()));
                    }

                    infoPinjaman.setDendaDibayar(rs.getBigDecimal("denda_dibayar"));
                    daftarPeminjamBuku.add(infoPinjaman);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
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

            stmt.setBigDecimal(3, peminjaman.getDendaDibayar());
            stmt.setInt(4, peminjaman.getId());

            stmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
