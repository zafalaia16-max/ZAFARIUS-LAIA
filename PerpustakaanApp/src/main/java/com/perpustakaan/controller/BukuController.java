package com.perpustakaan.controller;

import com.perpustakaan.database.DatabaseManager;
import com.perpustakaan.model.Buku;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller untuk operasi CRUD Buku
 */
public class BukuController {

    /**
     * Mengambil semua buku dari database
     */
    public List<Buku> getAllBuku() {
        List<Buku> list = new ArrayList<>();
        String sql = "SELECT * FROM buku ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Buku b = mapResultSet(rs);
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Mencari buku berdasarkan kata kunci
     */
    public List<Buku> searchBuku(String keyword) {
        List<Buku> list = new ArrayList<>();
        String sql = "SELECT * FROM buku WHERE judul LIKE ? OR pengarang LIKE ? OR penerbit LIKE ? OR kategori LIKE ? ORDER BY id DESC";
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
     * Menambah buku baru
     */
    public boolean tambahBuku(Buku buku) {
        String sql = "INSERT INTO buku (judul, pengarang, penerbit, tahun_terbit, kategori, jumlah_stok, tanggal_masuk, deskripsi) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buku.getJudul());
            pstmt.setString(2, buku.getPengarang());
            pstmt.setString(3, buku.getPenerbit());
            pstmt.setInt(4, buku.getTahunTerbit());
            pstmt.setString(5, buku.getKategori());
            pstmt.setInt(6, buku.getJumlahStok());
            pstmt.setString(7, LocalDate.now().toString());
            pstmt.setString(8, buku.getDeskripsi());
            pstmt.executeUpdate();
            addRiwayat("TAMBAH", "Buku ditambahkan: " + buku.getJudul());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Mengupdate buku
     */
    public boolean updateBuku(Buku buku) {
        String sql = "UPDATE buku SET judul=?, pengarang=?, penerbit=?, tahun_terbit=?, kategori=?, jumlah_stok=?, deskripsi=? WHERE id=?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, buku.getJudul());
            pstmt.setString(2, buku.getPengarang());
            pstmt.setString(3, buku.getPenerbit());
            pstmt.setInt(4, buku.getTahunTerbit());
            pstmt.setString(5, buku.getKategori());
            pstmt.setInt(6, buku.getJumlahStok());
            pstmt.setString(7, buku.getDeskripsi());
            pstmt.setInt(8, buku.getId());
            pstmt.executeUpdate();
            addRiwayat("EDIT", "Buku diubah: " + buku.getJudul());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Menghapus buku berdasarkan ID
     */
    public boolean hapusBuku(int id, String judul) {
        String sql = "DELETE FROM buku WHERE id=?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            addRiwayat("HAPUS", "Buku dihapus: " + judul);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Menghitung total buku
     */
    public int getTotalBuku() {
        String sql = "SELECT COUNT(*) FROM buku";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Menghitung total stok semua buku
     */
    public int getTotalStok() {
        String sql = "SELECT COALESCE(SUM(jumlah_stok), 0) FROM buku";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Menghitung jumlah kategori unik
     */
    public int getTotalKategori() {
        String sql = "SELECT COUNT(DISTINCT kategori) FROM buku";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Mendapatkan jumlah buku per kategori untuk chart
     */
    public Map<String, Integer> getBukuPerKategori() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT kategori, COUNT(*) as jumlah FROM buku GROUP BY kategori ORDER BY jumlah DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("kategori"), rs.getInt("jumlah"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Mendapatkan stok buku per kategori untuk chart
     */
    public Map<String, Integer> getStokPerKategori() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT kategori, SUM(jumlah_stok) as total FROM buku GROUP BY kategori ORDER BY total DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("kategori"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Mendapatkan buku masuk per bulan untuk chart
     */
    public Map<String, Integer> getBukuPerBulan() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT substr(tanggal_masuk,1,7) as bulan, COUNT(*) as jumlah FROM buku GROUP BY bulan ORDER BY bulan";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String bulan = rs.getString("bulan");
                map.put(bulan, rs.getInt("jumlah"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Mendapatkan riwayat aktivitas
     */
    public List<String[]> getRiwayat() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT aksi, detail, tanggal FROM riwayat ORDER BY id DESC LIMIT 50";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("aksi"), rs.getString("detail"), rs.getString("tanggal")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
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

    /**
     * Mendapatkan buku yang tersedia (stok > 0) untuk peminjaman
     */
    public List<Buku> getBukuTersedia() {
        List<Buku> list = new ArrayList<>();
        String sql = "SELECT * FROM buku WHERE jumlah_stok > 0 ORDER BY judul ASC";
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

    private Buku mapResultSet(ResultSet rs) throws SQLException {
        Buku b = new Buku();
        b.setId(rs.getInt("id"));
        b.setJudul(rs.getString("judul"));
        b.setPengarang(rs.getString("pengarang"));
        b.setPenerbit(rs.getString("penerbit"));
        b.setTahunTerbit(rs.getInt("tahun_terbit"));
        b.setKategori(rs.getString("kategori"));
        b.setJumlahStok(rs.getInt("jumlah_stok"));
        b.setTanggalMasuk(rs.getString("tanggal_masuk"));
        b.setDeskripsi(rs.getString("deskripsi"));
        return b;
    }
}
