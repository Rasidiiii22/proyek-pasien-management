package com.pms.service;

import java.sql.SQLException;
import java.util.List;

import com.pms.model.Pasien;
import com.pms.dao.PasienDAO;

public final class PasienService extends BaseCrudService<Pasien, PasienDAO> {
    public PasienService() {
        super(new PasienDAO(), false);
    }

    public List<String[]> profiles() throws SQLException {
        requireSession();
        return dao.patientProfiles();
    }

    public String[] options() throws SQLException {
        requireSession();
        return dao.selectPatients().stream().map(row -> row[0]).toArray(String[]::new);
    }
}
