package com.perpustakaan.controller;

import com.perpustakaan.database.DatabaseManager;
import com.perpustakaan.model.PesanKontak;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Controller untuk menyimpan pesan dari form Hubungi Kami.
 */
public class PesanKontakController {

    public boolean simpanPesan(PesanKontak pesanKontak) {
        String sql = "INSERT INTO pesan_kontak (nama, email, subjek, pesan, username_pengirim, tipe_akun) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, pesanKontak.getNama());
            pstmt.setString(2, pesanKontak.getEmail());
            pstmt.setString(3, pesanKontak.getSubjek());
            pstmt.setString(4, pesanKontak.getPesan());
            pstmt.setString(5, pesanKontak.getUsernamePengirim());
            pstmt.setString(6, pesanKontak.getTipeAkun());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
