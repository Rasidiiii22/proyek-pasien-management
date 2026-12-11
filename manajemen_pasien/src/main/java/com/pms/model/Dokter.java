package com.pms.model;

public class Dokter extends person {
    private final String spesialis;
    private final String kontak;
    private final String alamat;

    public Dokter(Integer id, String nama, String spesialis, String kontak, String alamat) {
        super(id, nama);
        this.spesialis = spesialis;
        this.kontak = kontak;
        this.alamat = alamat;
    }

    public static Dokter reference(Integer id, String nama) {
        return new Dokter(id, nama, null, null, null);
    }

    public String getSpesialis() {
        return spesialis;
    }

    public String getKontak() {
        return kontak;
    }

    public String getAlamat() {
        return alamat;
    }

    @Override
    public String get_info() {
        return "Dokter " + getNama() + " | Spesialisasi: " + spesialis;
    }
}
