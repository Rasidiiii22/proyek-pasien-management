package com.pms.model;

import java.time.LocalDateTime;

public class Jadwal implements Entity {
    private final Integer id;
    private final Dokter dokter;
    private final Pasien pasien;
    private final String jenisJadwal;
    private final LocalDateTime waktu;
    private final String status;
    private final String catatan;

    public Jadwal(Integer id, Dokter dokter, Pasien pasien, String jenisJadwal,
            LocalDateTime waktu, String status, String catatan) {
        this.id = id;
        this.dokter = dokter;
        this.pasien = pasien;
        this.jenisJadwal = jenisJadwal;
        this.waktu = waktu;
        this.status = status;
        this.catatan = catatan;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public Dokter getDokter() {
        return dokter;
    }

    public Pasien getPasien() {
        return pasien;
    }

    public String getJenisJadwal() {
        return jenisJadwal;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public String getStatus() {
        return status;
    }

    public String getCatatan() {
        return catatan;
    }
}
