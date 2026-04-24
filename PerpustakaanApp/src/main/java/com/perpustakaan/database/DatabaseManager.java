package com.perpustakaan.database;

import java.sql.*;
import java.time.LocalDate;

/**
 * Singleton Database Manager untuk koneksi SQLite
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private static final String DB_URL = "jdbc:sqlite:perpustakaan.db";

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Tabel Buku
            stmt.execute("CREATE TABLE IF NOT EXISTS buku (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "judul TEXT NOT NULL," +
                    "pengarang TEXT NOT NULL," +
                    "penerbit TEXT NOT NULL," +
                    "tahun_terbit INTEGER," +
                    "kategori TEXT," +
                    "jumlah_stok INTEGER DEFAULT 1," +
                    "tanggal_masuk TEXT DEFAULT (date('now'))," +
                    "deskripsi TEXT" +
                    ")");

            // Tabel Riwayat Aktivitas
            stmt.execute("CREATE TABLE IF NOT EXISTS riwayat (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "aksi TEXT NOT NULL," +
                    "detail TEXT," +
                    "tanggal TEXT DEFAULT (datetime('now','localtime'))" +
                    ")");

            // Tabel Anggota
            stmt.execute("CREATE TABLE IF NOT EXISTS anggota (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nama TEXT NOT NULL," +
                    "nim TEXT NOT NULL UNIQUE," +
                    "alamat TEXT," +
                    "telepon TEXT," +
                    "email TEXT," +
                    "tanggal_daftar TEXT DEFAULT (date('now'))" +
                    ")");

            // Tabel Peminjaman
            stmt.execute("CREATE TABLE IF NOT EXISTS peminjaman (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "id_anggota INTEGER NOT NULL," +
                    "id_buku INTEGER NOT NULL," +
                    "tanggal_pinjam TEXT NOT NULL," +
                    "tanggal_kembali TEXT NOT NULL," +
                    "tanggal_dikembalikan TEXT," +
                    "status TEXT DEFAULT 'DIPINJAM'," +
                    "denda INTEGER DEFAULT 0," +
                    "FOREIGN KEY (id_anggota) REFERENCES anggota(id)," +
                    "FOREIGN KEY (id_buku) REFERENCES buku(id)" +
                    ")");

            // Tabel Pesan Kontak
            stmt.execute("CREATE TABLE IF NOT EXISTS pesan_kontak (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nama TEXT NOT NULL," +
                    "email TEXT NOT NULL," +
                    "subjek TEXT NOT NULL," +
                    "pesan TEXT NOT NULL," +
                    "username_pengirim TEXT," +
                    "tipe_akun TEXT," +
                    "dibuat_pada TEXT DEFAULT (datetime('now','localtime'))" +
                    ")");

            // Seed data jika tabel kosong
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM buku");
            if (rs.next() && rs.getInt(1) == 0) {
                seedData(conn);
            }

            // Seed anggota jika kosong
            ResultSet rsAnggota = stmt.executeQuery("SELECT COUNT(*) FROM anggota");
            if (rsAnggota.next() && rsAnggota.getInt(1) == 0) {
                seedAnggota(conn);
            }

            // Seed peminjaman jika kosong
            ResultSet rsPeminjaman = stmt.executeQuery("SELECT COUNT(*) FROM peminjaman");
            if (rsPeminjaman.next() && rsPeminjaman.getInt(1) == 0) {
                seedPeminjaman(conn);
            }

            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    private void seedData(Connection conn) throws SQLException {
        String sql = "INSERT INTO buku (judul, pengarang, penerbit, tahun_terbit, kategori, jumlah_stok, tanggal_masuk, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            Object[][] books = {
                {"Laskar Pelangi", "Andrea Hirata", "Bentang Pustaka", 2005, "Novel", 5, "2026-01-15", "Novel inspiratif tentang pendidikan"},
                {"Bumi Manusia", "Pramoedya Ananta Toer", "Hasta Mitra", 1980, "Novel", 3, "2026-01-20", "Karya sastra klasik Indonesia"},
                {"Filosofi Teras", "Henry Manampiring", "Penerbit Buku Kompas", 2018, "Filsafat", 7, "2026-02-01", "Filsafat Stoa untuk kehidupan modern"},
                {"Atomic Habits", "James Clear", "Gramedia", 2019, "Self-Help", 4, "2026-02-10", "Perubahan kecil yang memberikan hasil luar biasa"},
                {"Sapiens", "Yuval Noah Harari", "Gramedia", 2011, "Sejarah", 6, "2026-02-15", "Sejarah singkat umat manusia"},
                {"Negeri 5 Menara", "A. Fuadi", "Gramedia", 2009, "Novel", 4, "2026-03-01", "Novel tentang kehidupan di pesantren"},
                {"Dilan 1990", "Pidi Baiq", "Pastel Books", 2014, "Novel", 8, "2026-03-05", "Novel romance populer Indonesia"},
                {"Pemrograman Java", "Abdul Kadir", "ANDI Publisher", 2020, "Teknologi", 3, "2026-03-10", "Panduan lengkap belajar Java"},
                {"Data Science Handbook", "Jake VanderPlas", "O'Reilly", 2016, "Teknologi", 2, "2026-03-15", "Panduan data science dengan Python"},
                {"Sejarah Indonesia Modern", "M.C. Ricklefs", "Serambi", 2005, "Sejarah", 3, "2026-03-20", "Sejarah Indonesia dari abad ke-19"},
                {"Matematika Diskrit", "Rinaldi Munir", "Informatika", 2016, "Pendidikan", 5, "2026-04-01", "Buku teks matematika diskrit"},
                {"Perahu Kertas", "Dee Lestari", "Truedee Books", 2009, "Novel", 6, "2026-04-05", "Novel tentang seni dan cinta"},
            };

            for (Object[] book : books) {
                pstmt.setString(1, (String) book[0]);
                pstmt.setString(2, (String) book[1]);
                pstmt.setString(3, (String) book[2]);
                pstmt.setInt(4, (int) book[3]);
                pstmt.setString(5, (String) book[4]);
                pstmt.setInt(6, (int) book[5]);
                pstmt.setString(7, (String) book[6]);
                pstmt.setString(8, (String) book[7]);
                pstmt.addBatch();
            }
            pstmt.executeBatch();

            // Seed riwayat
            String riwayatSql = "INSERT INTO riwayat (aksi, detail, tanggal) VALUES (?, ?, ?)";
            try (PreparedStatement rpstmt = conn.prepareStatement(riwayatSql)) {
                rpstmt.setString(1, "TAMBAH");
                rpstmt.setString(2, "12 buku awal ditambahkan ke sistem");
                rpstmt.setString(3, LocalDate.now().toString() + " 08:00:00");
                rpstmt.execute();
            }
        }
    }

    private void seedAnggota(Connection conn) throws SQLException {
        String sql = "INSERT INTO anggota (nama, nim, alamat, telepon, email, tanggal_daftar) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            Object[][] anggota = {
                {"Budi Santoso", "2024001", "Jl. Merdeka No. 10, Jakarta", "081234567890", "budi@email.com", "2026-01-10"},
                {"Siti Rahayu", "2024002", "Jl. Sudirman No. 25, Bandung", "081234567891", "siti@email.com", "2026-01-15"},
                {"Ahmad Fadillah", "2024003", "Jl. Diponegoro No. 5, Surabaya", "081234567892", "ahmad@email.com", "2026-02-01"},
                {"Dewi Lestari", "2024004", "Jl. Gatot Subroto No. 15, Medan", "081234567893", "dewi@email.com", "2026-02-20"},
                {"Rizky Pratama", "2024005", "Jl. Ahmad Yani No. 30, Semarang", "081234567894", "rizky@email.com", "2026-03-05"},
                {"Maria Natalia", "2024006", "Jl. Pahlawan No. 8, Yogyakarta", "081234567895", "maria@email.com", "2026-03-10"},
                {"Andi Wijaya", "2024007", "Jl. Veteran No. 12, Makassar", "081234567896", "andi@email.com", "2026-03-20"},
            };

            for (Object[] a : anggota) {
                pstmt.setString(1, (String) a[0]);
                pstmt.setString(2, (String) a[1]);
                pstmt.setString(3, (String) a[2]);
                pstmt.setString(4, (String) a[3]);
                pstmt.setString(5, (String) a[4]);
                pstmt.setString(6, (String) a[5]);
                pstmt.addBatch();
            }
            pstmt.executeBatch();

            // Seed riwayat
            String riwayatSql = "INSERT INTO riwayat (aksi, detail, tanggal) VALUES (?, ?, ?)";
            try (PreparedStatement rpstmt = conn.prepareStatement(riwayatSql)) {
                rpstmt.setString(1, "TAMBAH");
                rpstmt.setString(2, "7 anggota awal ditambahkan ke sistem");
                rpstmt.setString(3, LocalDate.now().toString() + " 08:30:00");
                rpstmt.execute();
            }
        }
    }

    private void seedPeminjaman(Connection conn) throws SQLException {
        String sql = "INSERT INTO peminjaman (id_anggota, id_buku, tanggal_pinjam, tanggal_kembali, tanggal_dikembalikan, status, denda) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            LocalDate today = LocalDate.now();

            // Peminjaman aktif (belum dikembalikan)
            pstmt.setInt(1, 1); // Budi
            pstmt.setInt(2, 1); // Laskar Pelangi
            pstmt.setString(3, today.minusDays(3).toString());
            pstmt.setString(4, today.plusDays(4).toString());
            pstmt.setString(5, null);
            pstmt.setString(6, "DIPINJAM");
            pstmt.setInt(7, 0);
            pstmt.addBatch();

            pstmt.setInt(1, 2); // Siti
            pstmt.setInt(2, 3); // Filosofi Teras
            pstmt.setString(3, today.minusDays(5).toString());
            pstmt.setString(4, today.plusDays(2).toString());
            pstmt.setString(5, null);
            pstmt.setString(6, "DIPINJAM");
            pstmt.setInt(7, 0);
            pstmt.addBatch();

            pstmt.setInt(1, 3); // Ahmad
            pstmt.setInt(2, 5); // Sapiens
            pstmt.setString(3, today.minusDays(2).toString());
            pstmt.setString(4, today.plusDays(5).toString());
            pstmt.setString(5, null);
            pstmt.setString(6, "DIPINJAM");
            pstmt.setInt(7, 0);
            pstmt.addBatch();

            // Peminjaman yang sudah dikembalikan
            pstmt.setInt(1, 4); // Dewi
            pstmt.setInt(2, 7); // Dilan 1990
            pstmt.setString(3, today.minusDays(14).toString());
            pstmt.setString(4, today.minusDays(7).toString());
            pstmt.setString(5, today.minusDays(6).toString());
            pstmt.setString(6, "DIKEMBALIKAN");
            pstmt.setInt(7, 0);
            pstmt.addBatch();

            pstmt.executeBatch();

            // Kurangi stok buku yang dipinjam (yang aktif saja)
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("UPDATE buku SET jumlah_stok = jumlah_stok - 1 WHERE id IN (1, 3, 5)");
            }

            // Riwayat peminjaman
            String riwayatSql = "INSERT INTO riwayat (aksi, detail, tanggal) VALUES (?, ?, ?)";
            try (PreparedStatement rpstmt = conn.prepareStatement(riwayatSql)) {
                rpstmt.setString(1, "PINJAM");
                rpstmt.setString(2, "4 peminjaman awal ditambahkan ke sistem");
                rpstmt.setString(3, LocalDate.now().toString() + " 09:00:00");
                rpstmt.execute();
            }
        }
    }
}
