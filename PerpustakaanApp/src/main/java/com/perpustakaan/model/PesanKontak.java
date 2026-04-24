package com.perpustakaan.model;

/**
 * Model pesan dari form Hubungi Kami.
 */
public class PesanKontak {
    private int id;
    private String nama;
    private String email;
    private String subjek;
    private String pesan;
    private String usernamePengirim;
    private String tipeAkun;
    private String dibuatPada;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSubjek() {
        return subjek;
    }

    public void setSubjek(String subjek) {
        this.subjek = subjek;
    }

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public String getUsernamePengirim() {
        return usernamePengirim;
    }

    public void setUsernamePengirim(String usernamePengirim) {
        this.usernamePengirim = usernamePengirim;
    }

    public String getTipeAkun() {
        return tipeAkun;
    }

    public void setTipeAkun(String tipeAkun) {
        this.tipeAkun = tipeAkun;
    }

    public String getDibuatPada() {
        return dibuatPada;
    }

    public void setDibuatPada(String dibuatPada) {
        this.dibuatPada = dibuatPada;
    }
}
