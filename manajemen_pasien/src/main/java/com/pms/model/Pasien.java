package com.pms.model;

import java.time.LocalDate;

public class Pasien extends person {
    private final LocalDate tanggalLahir;
    private final String jenisKelamin;
    private final String kontak;
    private final String alamat;

    public Pasien(Integer id, String nama, LocalDate tanggalLahir, String jenisKelamin,
            String kontak, String alamat) {
        super(id, nama);
        this.tanggalLahir = tanggalLahir;
        this.jenisKelamin = jenisKelamin;
        this.kontak = kontak;
        this.alamat = alamat;
    }

    public static Pasien reference(Integer id, String nama) {
        return new Pasien(id, nama, null, null, null, null);
    }

    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getKontak() {
        return kontak;
    }

    public String getAlamat() {
        return alamat;
    }

    @Override
    public String get_info() {
        return "Pasien " + getNama() + " | Tanggal lahir: " + tanggalLahir + " | Jenis kelamin: " + jenisKelamin;
    }
}
