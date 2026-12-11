package com.pms.service;

import java.math.BigDecimal;

import com.pms.model.RiwayatPasien;
import com.pms.dao.RiwayatPasienDAO;

public final class RiwayatPasienService extends BaseCrudService<RiwayatPasien, RiwayatPasienDAO> {
    public RiwayatPasienService() {
        super(new RiwayatPasienDAO(), false);
    }

    @Override
    protected void validate(RiwayatPasien model) {
        checkMeasurement(model.getTinggiBadan());
        checkMeasurement(model.getBeratBadan());
    }

    private static void checkMeasurement(BigDecimal value) {
        if (value != null && (value.signum() < 0 || value.compareTo(new BigDecimal("999.99")) > 0)) {
            throw new IllegalArgumentException("Tinggi dan berat badan harus di antara 0 dan 999,99.");
        }
    }
}
