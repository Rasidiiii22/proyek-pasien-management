package com.pms.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class SifDokter implements Entity {
    private final Integer id;
    private final Dokter dokter;
    private final LocalDate tanggal;
    private final LocalTime waktuMulai;
    private final LocalTime waktuSelesai;
    private final String status;

    public SifDokter(Integer id, Dokter dokter, LocalDate tanggal, LocalTime waktuMulai,
            LocalTime waktuSelesai, String status) {
        this.id = id;
        this.dokter = dokter;
        this.tanggal = tanggal;
        this.waktuMulai = waktuMulai;
        this.waktuSelesai = waktuSelesai;
        this.status = status;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public Dokter getDokter() {
        return dokter;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public LocalTime getWaktuMulai() {
        return waktuMulai;
    }

    public LocalTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public String getStatus() {
        return status;
    }
}
