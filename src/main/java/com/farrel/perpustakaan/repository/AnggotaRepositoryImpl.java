package com.farrel.perpustakaan.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.farrel.perpustakaan.model.Anggota;
import com.farrel.perpustakaan.model.TipeAnggota;

public class AnggotaRepositoryImpl implements AnggotaRepository {
    private Connection connection;

    public AnggotaRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override 
    public void save(Anggota anggota) {
        String sql = "INSERT INTO anggota (nama, tipe, total_denda_belum_bayar) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, anggota.getNama());
            if (anggota.getTipe() != null) {
                stmt.setString(2, anggota.getTipe().name());
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }
            stmt.setBigDecimal(3, anggota.getTotalDendaBelumBayar());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override 
    public List<Anggota> findAll() {
       List<Anggota> daftarAnggota = new ArrayList<>();
       String sql = "SELECT * FROM anggota";

       try (PreparedStatement stmt = connection.prepareStatement(sql); 
            ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Anggota anggota = new Anggota();
                    anggota.setId(rs.getInt("id"));
                    anggota.setNama(rs.getString("nama"));
                    String tipeStr = rs.getString("tipe");
                    if (tipeStr != null) {
                        try {
                            anggota.setTipe(TipeAnggota.valueOf(tipeStr.toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            anggota.setTipe(null);
                        }
                    }
                    anggota.setTotalDendaBelumBayar(rs.getBigDecimal("total_denda_belum_bayar"));
                    daftarAnggota.add(anggota);
                }
        
       } catch (SQLException e) {
            e.printStackTrace();
       }

       return daftarAnggota;
    }

    @Override 
    public Anggota findById(int id) {
        Anggota anggota = null;
        String sql = "SELECT * FROM anggota WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    anggota = new Anggota();
                    anggota.setId(rs.getInt("id"));
                    anggota.setNama(rs.getString("nama"));
                    String tipeStr = rs.getString("tipe");
                    if (tipeStr != null) {
                        try {
                            anggota.setTipe(TipeAnggota.valueOf(tipeStr.toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            anggota.setTipe(null);
                        }
                    }
                    anggota.setTotalDendaBelumBayar(rs.getBigDecimal("total_denda_belum_bayar"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return anggota;
    }

    @Override 
    public void update(Anggota anggota) {
        String sql = "UPDATE anggota SET nama = ?, tipe = ?, total_denda_belum_bayar = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, anggota.getNama());
            if (anggota.getTipe() != null) {
                stmt.setString(2, anggota.getTipe().name());
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }
            stmt.setBigDecimal(3, anggota.getTotalDendaBelumBayar());
            stmt.setInt(4, anggota.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override 
    public void delete(int id) {
        String sql = "DELETE FROM anggota WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
