package com.farrel.perpustakaan.repository;

import com.farrel.perpustakaan.model.Buku;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BukuRepositoryImpl implements BukuRepository {
    private Connection connection;

    public BukuRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Buku buku) {
        String sql = "INSERT INTO buku (judul, penulis, kategori, jumlah_halaman, harga, stok) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, buku.getJudul());
            stmt.setString(2, buku.getPenulis());
            stmt.setString(3, buku.getKategori());
            stmt.setInt(4, buku.getJumlahHalaman());
            stmt.setBigDecimal(5, buku.getHarga());
            stmt.setInt(6, buku.getStok());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Buku> findAll() {   
        List<Buku> daftarBuku = new ArrayList<>();
        String sql = "SELECT * FROM buku";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {

                while(rs.next()) {
                    Buku buku = new Buku();
                    buku.setId(rs.getInt("id"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setKategori(rs.getString("kategori"));
                    buku.setJumlahHalaman(rs.getInt("jumlah_halaman"));
                    buku.setHarga(rs.getBigDecimal("harga"));
                    buku.setStok(rs.getInt("stok"));
                    daftarBuku.add(buku);
                }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftarBuku;
    }

    @Override
    public Buku findById(int id) { 
        Buku buku = null;
        String sql = "SELECT * FROM buku WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    buku = new Buku();
                    buku.setId(rs.getInt("id"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setKategori(rs.getString("kategori"));
                    buku.setJumlahHalaman(rs.getInt("jumlah_halaman"));
                    buku.setHarga(rs.getBigDecimal("harga"));
                    buku.setStok(rs.getInt("stok"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return buku;

    } 

    @Override
    public List<Buku> findByJudulOrPenulisOrKategori(String keyword) { 
        List<Buku> daftarBukuByKey = new ArrayList<>();
        String sql = "SELECT * FROM buku WHERE judul LIKE ? OR penulis LIKE ? OR kategori LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String queryParam = "%" + keyword + "%";
            stmt.setString(1, queryParam);
            stmt.setString(2, queryParam);
            stmt.setString(3, queryParam);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Buku buku = new Buku();
                    buku.setId(rs.getInt("id"));
                    buku.setJudul(rs.getString("judul"));
                    buku.setPenulis(rs.getString("penulis"));
                    buku.setKategori(rs.getString("kategori"));
                    buku.setJumlahHalaman(rs.getInt("jumlah_halaman"));
                    buku.setHarga(rs.getBigDecimal("harga"));
                    buku.setStok(rs.getInt("stok"));
                    daftarBukuByKey.add(buku);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftarBukuByKey;
    } 

    @Override
    public void update(Buku buku) {
        String sql = "UPDATE buku SET judul = ?, penulis = ?, kategori = ?, jumlah_halaman = ?, harga = ?, stok = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, buku.getJudul());
            stmt.setString(2, buku.getPenulis());
            stmt.setString(3, buku.getKategori());
            stmt.setInt(4, buku.getJumlahHalaman());
            stmt.setBigDecimal(5, buku.getHarga());
            stmt.setInt(6, buku.getStok());
            stmt.setInt(7, buku.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    } 
    
    @Override
    public void delete(int id) {
        String sql = "DELETE FROM buku WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    } 
}