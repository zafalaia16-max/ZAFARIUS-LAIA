package com.perpustakaan.controller;

import com.perpustakaan.database.DatabaseManager;
import com.perpustakaan.model.Peminjaman;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller untuk operasi Peminjaman dan Pengembalian Buku
 *
 * ATURAN DENDA KETERLAMBATAN:
 * ┌──────────────────────┬──────────────────┬─────────────────────────┐
 * │ Jangka Keterlambatan │ Denda per Hari   │ Contoh                  │
 * ├──────────────────────┼──────────────────┼─────────────────────────┤
 * │ 1 - 3 hari           │ Rp 1.000/hari    │ 3 hari = Rp 3.000       │
 * │ 4 - 7 hari           │ Rp 2.000/hari    │ 7 hari = Rp 11.000      │
 * │ 8 - 14 hari          │ Rp 3.000/hari    │ 14 hari = Rp 32.000     │
 * │ 15 - 30 hari         │ Rp 5.000/hari    │ 30 hari = Rp 112.000    │
 * │ > 30 hari            │ Rp 10.000/hari   │ 45 hari = Rp 262.000    │
 * └──────────────────────┴──────────────────┴─────────────────────────┘
 * Denda maksimal: Rp 500.000
 * Durasi peminjaman: 7 hari
 */
public class PeminjamanController {

    private static final int LAMA_PINJAM_HARI = 7;  // Default 7 hari peminjaman
    private static final int DENDA_MAKSIMAL = 500000; // Rp 500.000 maksimal

    /**
     * Menghitung denda berdasarkan jumlah hari terlambat (sistem berjenjang)
     *
     * @param hariTerlambat jumlah hari keterlambatan
     * @return total denda dalam rupiah
     */
    public static int hitungDenda(long hariTerlambat) {
        if (hariTerlambat <= 0) return 0;

        int denda = 0;

        // Tier 1: Hari ke 1-3 → Rp 1.000/hari
        long tier1 = Math.min(hariTerlambat, 3);
        denda += tier1 * 1000;

        // Tier 2: Hari ke 4-7 → Rp 2.000/hari
        if (hariTerlambat > 3) {
            long tier2 = Math.min(hariTerlambat - 3, 4);
            denda += tier2 * 2000;
        }

        // Tier 3: Hari ke 8-14 → Rp 3.000/hari
        if (hariTerlambat > 7) {
            long tier3 = Math.min(hariTerlambat - 7, 7);
            denda += tier3 * 3000;
        }

        // Tier 4: Hari ke 15-30 → Rp 5.000/hari
        if (hariTerlambat > 14) {
            long tier4 = Math.min(hariTerlambat - 14, 16);
            denda += tier4 * 5000;
        }

        // Tier 5: Hari ke 31+ → Rp 10.000/hari
        if (hariTerlambat > 30) {
            long tier5 = hariTerlambat - 30;
            denda += tier5 * 10000;
        }

        // Batas maksimal denda
        return Math.min(denda, DENDA_MAKSIMAL);
    }

    /**
     * Mendapatkan informasi denda berjenjang dalam bentuk string
     */
    public static String getInfoDenda(long hariTerlambat) {
        if (hariTerlambat <= 0) return "Tidak ada denda (tepat waktu)";

        StringBuilder sb = new StringBuilder();
        sb.append("Rincian Denda Keterlambatan (").append(hariTerlambat).append(" hari):\n\n");

        int total = 0;

        // Tier 1
        long tier1 = Math.min(hariTerlambat, 3);
        int dendaTier1 = (int) (tier1 * 1000);
        total += dendaTier1;
        sb.append("  • Hari 1-3  :  ").append(tier1).append(" hari × Rp 1.000 = Rp ").append(String.format("%,d", dendaTier1)).append("\n");

        // Tier 2
        if (hariTerlambat > 3) {
            long tier2 = Math.min(hariTerlambat - 3, 4);
            int dendaTier2 = (int) (tier2 * 2000);
            total += dendaTier2;
            sb.append("  • Hari 4-7  :  ").append(tier2).append(" hari × Rp 2.000 = Rp ").append(String.format("%,d", dendaTier2)).append("\n");
        }

        // Tier 3
        if (hariTerlambat > 7) {
            long tier3 = Math.min(hariTerlambat - 7, 7);
            int dendaTier3 = (int) (tier3 * 3000);
            total += dendaTier3;
            sb.append("  • Hari 8-14 :  ").append(tier3).append(" hari × Rp 3.000 = Rp ").append(String.format("%,d", dendaTier3)).append("\n");
        }

        // Tier 4
        if (hariTerlambat > 14) {
            long tier4 = Math.min(hariTerlambat - 14, 16);
            int dendaTier4 = (int) (tier4 * 5000);
            total += dendaTier4;
            sb.append("  • Hari 15-30:  ").append(tier4).append(" hari × Rp 5.000 = Rp ").append(String.format("%,d", dendaTier4)).append("\n");
        }

        // Tier 5
        if (hariTerlambat > 30) {
            long tier5 = hariTerlambat - 30;
            int dendaTier5 = (int) (tier5 * 10000);
            total += dendaTier5;
            sb.append("  • Hari 31+  :  ").append(tier5).append(" hari × Rp 10.000 = Rp ").append(String.format("%,d", dendaTier5)).append("\n");
        }

        int finalDenda = Math.min(total, DENDA_MAKSIMAL);
        sb.append("\n──────────────────────────\n");
        sb.append("  Total Denda : Rp ").append(String.format("%,d", finalDenda));
        if (total > DENDA_MAKSIMAL) {
            sb.append(" (maks Rp 500.000)");
        }

        return sb.toString();
    }

    /**
     * Mendapatkan label tier denda berdasarkan jumlah hari terlambat
     */
    public static String getTierLabel(long hariTerlambat) {
        if (hariTerlambat <= 0) return "TEPAT WAKTU";
        if (hariTerlambat <= 3) return "RINGAN (Rp 1.000/hari)";
        if (hariTerlambat <= 7) return "SEDANG (Rp 2.000/hari)";
        if (hariTerlambat <= 14) return "BERAT (Rp 3.000/hari)";
        if (hariTerlambat <= 30) return "SANGAT BERAT (Rp 5.000/hari)";
        return "MAKSIMAL (Rp 10.000/hari)";
    }

    public int getLamaPinjamHari() {
        return LAMA_PINJAM_HARI;
    }

    /**
     * Mengambil semua peminjaman dari database
     */
    public List<Peminjaman> getAllPeminjaman() {
        List<Peminjaman> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nama as nama_anggota, b.judul as judul_buku " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON p.id_anggota = a.id " +
                     "JOIN buku b ON p.id_buku = b.id " +
                     "ORDER BY p.id DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Update status terlambat otomatis
        updateStatusTerlambat(list);
        return list;
    }

    /**
     * Mengambil peminjaman aktif (belum dikembalikan)
     */
    public List<Peminjaman> getPeminjamanAktif() {
        List<Peminjaman> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nama as nama_anggota, b.judul as judul_buku " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON p.id_anggota = a.id " +
                     "JOIN buku b ON p.id_buku = b.id " +
                     "WHERE p.status IN ('DIPINJAM', 'TERLAMBAT') " +
                     "ORDER BY p.tanggal_kembali ASC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        updateStatusTerlambat(list);
        return list;
    }

    /**
     * Mencari peminjaman berdasarkan kata kunci
     */
    public List<Peminjaman> searchPeminjaman(String keyword) {
        List<Peminjaman> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nama as nama_anggota, b.judul as judul_buku " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON p.id_anggota = a.id " +
                     "JOIN buku b ON p.id_buku = b.id " +
                     "WHERE a.nama LIKE ? OR b.judul LIKE ? OR p.status LIKE ? " +
                     "ORDER BY p.id DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String search = "%" + keyword + "%";
            pstmt.setString(1, search);
            pstmt.setString(2, search);
            pstmt.setString(3, search);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        updateStatusTerlambat(list);
        return list;
    }

    /**
     * Tambah peminjaman baru (pinjam buku)
     */
    public boolean tambahPeminjaman(int idAnggota, int idBuku) {
        Connection conn = null;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            conn.setAutoCommit(false);

            // Cek stok buku
            String cekStok = "SELECT jumlah_stok, judul FROM buku WHERE id=?";
            PreparedStatement cekStmt = conn.prepareStatement(cekStok);
            cekStmt.setInt(1, idBuku);
            ResultSet rs = cekStmt.executeQuery();
            if (!rs.next() || rs.getInt("jumlah_stok") <= 0) {
                conn.rollback();
                return false;
            }
            String judulBuku = rs.getString("judul");

            // Ambil nama anggota
            String cekAnggota = "SELECT nama FROM anggota WHERE id=?";
            PreparedStatement anggotaStmt = conn.prepareStatement(cekAnggota);
            anggotaStmt.setInt(1, idAnggota);
            ResultSet rsAnggota = anggotaStmt.executeQuery();
            String namaAnggota = rsAnggota.next() ? rsAnggota.getString("nama") : "Unknown";

            // Kurangi stok
            String updateStok = "UPDATE buku SET jumlah_stok = jumlah_stok - 1 WHERE id=?";
            PreparedStatement updateStmt = conn.prepareStatement(updateStok);
            updateStmt.setInt(1, idBuku);
            updateStmt.executeUpdate();

            // Insert peminjaman
            LocalDate today = LocalDate.now();
            LocalDate tanggalKembali = today.plusDays(LAMA_PINJAM_HARI);

            String sql = "INSERT INTO peminjaman (id_anggota, id_buku, tanggal_pinjam, tanggal_kembali, status, denda) VALUES (?,?,?,?,?,?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idAnggota);
            pstmt.setInt(2, idBuku);
            pstmt.setString(3, today.toString());
            pstmt.setString(4, tanggalKembali.toString());
            pstmt.setString(5, "DIPINJAM");
            pstmt.setInt(6, 0);
            pstmt.executeUpdate();

            conn.commit();

            // Catat riwayat
            addRiwayat("PINJAM", namaAnggota + " meminjam buku: " + judulBuku +
                       " (Kembali: " + tanggalKembali + ")");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    /**
     * Kembalikan buku - hitung denda berjenjang jika terlambat (gunakan tanggal hari ini)
     * @return denda yang harus dibayar, -1 jika gagal
     */
    public int kembalikanBuku(int idPeminjaman) {
        return kembalikanBuku(idPeminjaman, LocalDate.now());
    }

    /**
     * Kembalikan buku dengan tanggal pengembalian custom
     * @param idPeminjaman ID peminjaman
     * @param tanggalDikembalikan tanggal pengembalian yang dipilih user
     * @return denda yang harus dibayar, -1 jika gagal
     */
    public int kembalikanBuku(int idPeminjaman, LocalDate tanggalDikembalikan) {
        Connection conn = null;
        int denda = 0;
        try {
            conn = DatabaseManager.getInstance().getConnection();
            conn.setAutoCommit(false);

            // Ambil data peminjaman
            String getPeminjaman = "SELECT p.*, b.judul as judul_buku, a.nama as nama_anggota " +
                                   "FROM peminjaman p JOIN buku b ON p.id_buku = b.id JOIN anggota a ON p.id_anggota = a.id " +
                                   "WHERE p.id=?";
            PreparedStatement getStmt = conn.prepareStatement(getPeminjaman);
            getStmt.setInt(1, idPeminjaman);
            ResultSet rs = getStmt.executeQuery();

            if (!rs.next()) {
                conn.rollback();
                return -1;
            }

            int idBuku = rs.getInt("id_buku");
            String tanggalKembali = rs.getString("tanggal_kembali");
            String judulBuku = rs.getString("judul_buku");
            String namaAnggota = rs.getString("nama_anggota");

            LocalDate tglKembali = LocalDate.parse(tanggalKembali);

            // Hitung denda berjenjang berdasarkan tanggal pengembalian
            if (tanggalDikembalikan.isAfter(tglKembali)) {
                long hariTerlambat = ChronoUnit.DAYS.between(tglKembali, tanggalDikembalikan);
                denda = hitungDenda(hariTerlambat);
            }

            // Update peminjaman
            String updatePeminjaman = "UPDATE peminjaman SET tanggal_dikembalikan=?, status='DIKEMBALIKAN', denda=? WHERE id=?";
            PreparedStatement updateStmt = conn.prepareStatement(updatePeminjaman);
            updateStmt.setString(1, tanggalDikembalikan.toString());
            updateStmt.setInt(2, denda);
            updateStmt.setInt(3, idPeminjaman);
            updateStmt.executeUpdate();

            // Tambah stok kembali
            String addStok = "UPDATE buku SET jumlah_stok = jumlah_stok + 1 WHERE id=?";
            PreparedStatement addStmt = conn.prepareStatement(addStok);
            addStmt.setInt(1, idBuku);
            addStmt.executeUpdate();

            conn.commit();

            // Catat riwayat
            String detail = namaAnggota + " mengembalikan buku: " + judulBuku + " (Tgl: " + tanggalDikembalikan + ")";
            if (denda > 0) {
                long hariTerlambat = ChronoUnit.DAYS.between(tglKembali, tanggalDikembalikan);
                detail += " - Terlambat " + hariTerlambat + " hari, Denda: Rp " + String.format("%,d", denda);
            }
            addRiwayat("KEMBALI", detail);

            return denda;
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return -1;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    /**
     * Menghitung total peminjaman aktif
     */
    public int getTotalPeminjamanAktif() {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE status IN ('DIPINJAM', 'TERLAMBAT')";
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
     * Menghitung total buku terlambat
     */
    public int getTotalTerlambat() {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE status IN ('DIPINJAM','TERLAMBAT') AND tanggal_kembali < date('now')";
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
     * Menghitung total denda yang belum dibayar (dari peminjaman terlambat yang belum dikembalikan)
     */
    public int getTotalDendaBerjalan() {
        int total = 0;
        String sql = "SELECT tanggal_kembali FROM peminjaman WHERE status IN ('DIPINJAM','TERLAMBAT') AND tanggal_kembali < date('now')";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            LocalDate today = LocalDate.now();
            while (rs.next()) {
                LocalDate tglKembali = LocalDate.parse(rs.getString("tanggal_kembali"));
                long hariTerlambat = ChronoUnit.DAYS.between(tglKembali, today);
                total += hitungDenda(hariTerlambat);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    /**
     * Mendapatkan data peminjaman per bulan untuk chart
     */
    public Map<String, Integer> getPeminjamanPerBulan() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT substr(tanggal_pinjam,1,7) as bulan, COUNT(*) as jumlah FROM peminjaman GROUP BY bulan ORDER BY bulan";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("bulan"), rs.getInt("jumlah"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Update status peminjaman yang terlambat secara otomatis
     */
    private void updateStatusTerlambat(List<Peminjaman> list) {
        LocalDate today = LocalDate.now();
        for (Peminjaman p : list) {
            if (("DIPINJAM".equals(p.getStatus()) || "TERLAMBAT".equals(p.getStatus()))
                    && p.getTanggalKembali() != null
                    && p.getTanggalDikembalikan() == null) {
                try {
                    LocalDate tglKembali = LocalDate.parse(p.getTanggalKembali());
                    if (today.isAfter(tglKembali)) {
                        long hariTerlambat = ChronoUnit.DAYS.between(tglKembali, today);
                        p.setStatus("TERLAMBAT");
                        p.setDenda(hitungDenda(hariTerlambat));
                    } else {
                        p.setStatus("DIPINJAM");
                        p.setDenda(0);
                    }
                } catch (Exception e) {
                    // ignore parsing errors
                }
            }
        }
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

    private Peminjaman mapResultSet(ResultSet rs) throws SQLException {
        Peminjaman p = new Peminjaman();
        p.setId(rs.getInt("id"));
        p.setIdAnggota(rs.getInt("id_anggota"));
        p.setIdBuku(rs.getInt("id_buku"));
        p.setNamaAnggota(rs.getString("nama_anggota"));
        p.setJudulBuku(rs.getString("judul_buku"));
        p.setTanggalPinjam(rs.getString("tanggal_pinjam"));
        p.setTanggalKembali(rs.getString("tanggal_kembali"));
        p.setTanggalDikembalikan(rs.getString("tanggal_dikembalikan"));
        p.setStatus(rs.getString("status"));
        p.setDenda(rs.getInt("denda"));
        return p;
    }
}
