package com.perpustakaan.model;

/**
 * Model class untuk Peminjaman Buku
 */
public class Peminjaman {
    private int id;
    private int idAnggota;
    private int idBuku;
    private String namaAnggota;
    private String judulBuku;
    private String tanggalPinjam;
    private String tanggalKembali;
    private String tanggalDikembalikan;
    private String status; // DIPINJAM, DIKEMBALIKAN, TERLAMBAT
    private int denda;

    public Peminjaman() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdAnggota() { return idAnggota; }
    public void setIdAnggota(int idAnggota) { this.idAnggota = idAnggota; }

    public int getIdBuku() { return idBuku; }
    public void setIdBuku(int idBuku) { this.idBuku = idBuku; }

    public String getNamaAnggota() { return namaAnggota; }
    public void setNamaAnggota(String namaAnggota) { this.namaAnggota = namaAnggota; }

    public String getJudulBuku() { return judulBuku; }
    public void setJudulBuku(String judulBuku) { this.judulBuku = judulBuku; }

    public String getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(String tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

    public String getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(String tanggalKembali) { this.tanggalKembali = tanggalKembali; }

    public String getTanggalDikembalikan() { return tanggalDikembalikan; }
    public void setTanggalDikembalikan(String tanggalDikembalikan) { this.tanggalDikembalikan = tanggalDikembalikan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getDenda() { return denda; }
    public void setDenda(int denda) { this.denda = denda; }

    @Override
    public String toString() {
        return namaAnggota + " - " + judulBuku + " (" + status + ")";
    }
}
