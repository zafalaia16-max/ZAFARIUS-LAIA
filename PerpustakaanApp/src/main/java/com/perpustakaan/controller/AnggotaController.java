package com.perpustakaan.controller;

import com.perpustakaan.database.DatabaseManager;
import com.perpustakaan.model.Anggota;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk operasi CRUD Anggota
 */
public class AnggotaController {

    /**
     * Mengambil semua anggota dari database
     */
    public List<Anggota> getAllAnggota() {
        List<Anggota> list = new ArrayList<>();
        String sql = "SELECT * FROM anggota ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Mencari anggota berdasarkan kata kunci
     */
    public List<Anggota> searchAnggota(String keyword) {
        List<Anggota> list = new ArrayList<>();
        String sql = "SELECT * FROM anggota WHERE nama LIKE ? OR nim LIKE ? OR email LIKE ? OR telepon LIKE ? ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String search = "%" + keyword + "%";
            pstmt.setString(1, search);
            pstmt.setString(2, search);
            pstmt.setString(3, search);
            pstmt.setString(4, search);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Menambah anggota baru
     */
    public boolean tambahAnggota(Anggota anggota) {
        String sql = "INSERT INTO anggota (nama, nim, alamat, telepon, email, tanggal_daftar) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, anggota.getNama());
            pstmt.setString(2, anggota.getNim());
            pstmt.setString(3, anggota.getAlamat());
            pstmt.setString(4, anggota.getTelepon());
            pstmt.setString(5, anggota.getEmail());
            pstmt.setString(6, LocalDate.now().toString());
            pstmt.executeUpdate();
            addRiwayat("TAMBAH", "Anggota ditambahkan: " + anggota.getNama());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Mengupdate anggota
     */
    public boolean updateAnggota(Anggota anggota) {
        String sql = "UPDATE anggota SET nama=?, nim=?, alamat=?, telepon=?, email=? WHERE id=?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, anggota.getNama());
            pstmt.setString(2, anggota.getNim());
            pstmt.setString(3, anggota.getAlamat());
            pstmt.setString(4, anggota.getTelepon());
            pstmt.setString(5, anggota.getEmail());
            pstmt.setInt(6, anggota.getId());
            pstmt.executeUpdate();
            addRiwayat("EDIT", "Anggota diubah: " + anggota.getNama());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Menghapus anggota berdasarkan ID
     */
    public boolean hapusAnggota(int id, String nama) {
        // Cek apakah anggota punya peminjaman aktif
        String checkSql = "SELECT COUNT(*) FROM peminjaman WHERE id_anggota=? AND status='DIPINJAM'";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, id);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return false; // Masih ada peminjaman aktif
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        String sql = "DELETE FROM anggota WHERE id=?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            addRiwayat("HAPUS", "Anggota dihapus: " + nama);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Mengecek apakah NIM sudah ada di database (untuk validasi duplikat)
     * @param nim NIM yang akan dicek
     * @param excludeId ID anggota yang dikecualikan (untuk edit), gunakan -1 untuk tambah baru
     */
    public boolean isNimExists(String nim, int excludeId) {
        String sql;
        if (excludeId > 0) {
            sql = "SELECT COUNT(*) FROM anggota WHERE nim=? AND id!=?";
        } else {
            sql = "SELECT COUNT(*) FROM anggota WHERE nim=?";
        }
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nim);
            if (excludeId > 0) {
                pstmt.setInt(2, excludeId);
            }
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Menghitung total anggota
     */
    public int getTotalAnggota() {
        String sql = "SELECT COUNT(*) FROM anggota";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void addRiwayat(String aksi, String detail) {
        String sql = "INSERT INTO riwayat (aksi, detail) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, aksi);
            pstmt.setString(2, detail);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Anggota mapResultSet(ResultSet rs) throws SQLException {
        Anggota a = new Anggota();
        a.setId(rs.getInt("id"));
        a.setNama(rs.getString("nama"));
        a.setNim(rs.getString("nim"));
        a.setAlamat(rs.getString("alamat"));
        a.setTelepon(rs.getString("telepon"));
        a.setEmail(rs.getString("email"));
        a.setTanggalDaftar(rs.getString("tanggal_daftar"));
        return a;
    }
}
