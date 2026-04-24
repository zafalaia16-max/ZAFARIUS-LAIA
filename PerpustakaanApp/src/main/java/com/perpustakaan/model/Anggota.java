package com.perpustakaan.model;

/**
 * Model class untuk Anggota Perpustakaan
 */
public class Anggota {
    private int id;
    private String nama;
    private String nim;
    private String alamat;
    private String telepon;
    private String email;
    private String tanggalDaftar;

    public Anggota() {}

    public Anggota(String nama, String nim, String alamat, String telepon, String email) {
        this.nama = nama;
        this.nim = nim;
        this.alamat = alamat;
        this.telepon = telepon;
        this.email = email;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getTelepon() { return telepon; }
    public void setTelepon(String telepon) { this.telepon = telepon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(String tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }

    @Override
    public String toString() {
        return nim + " - " + nama;
    }
}
