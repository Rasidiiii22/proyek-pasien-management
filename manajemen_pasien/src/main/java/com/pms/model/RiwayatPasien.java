package com.pms.model;

import java.math.BigDecimal;

public class RiwayatPasien implements Entity {
    private final Integer id;
    private final Pasien pasien;
    private final Dokter dokter;
    private final String diagnosis;
    private final String catatan;
    private final BigDecimal tinggiBadan;
    private final BigDecimal beratBadan;

    public RiwayatPasien(Integer id, Pasien pasien, Dokter dokter, String diagnosis,
            String catatan, BigDecimal tinggiBadan, BigDecimal beratBadan) {
        this.id = id;
        this.pasien = pasien;
        this.dokter = dokter;
        this.diagnosis = diagnosis;
        this.catatan = catatan;
        this.tinggiBadan = tinggiBadan;
        this.beratBadan = beratBadan;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public Pasien getPasien() {
        return pasien;
    }

    public Dokter getDokter() {
        return dokter;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getCatatan() {
        return catatan;
    }

    public BigDecimal getTinggiBadan() {
        return tinggiBadan;
    }

    public BigDecimal getBeratBadan() {
        return beratBadan;
    }
}
