package com.pms.service;

import java.sql.SQLException;
import java.util.List;

import com.pms.model.Dokter;
import com.pms.dao.DokterDAO;

public final class DokterService extends BaseCrudService<Dokter, DokterDAO> {
    public DokterService() {
        super(new DokterDAO(), false);
    }

    public List<String[]> profiles() throws SQLException {
        requireSession();
        return dao.doctorProfiles();
    }

    public String[] options() throws SQLException {
        requireSession();
        return dao.selectDoctors().stream().map(row -> row[0]).toArray(String[]::new);
    }

    @Override
    public void delete(int id) throws SQLException {
        try {
            super.delete(id);
        } catch (SQLException e) {
            if ("23502".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Dokter masih dirujuk riwayat pasien. "
                        + "Database ini mewajibkan dokter pada riwayat.", e);
            }
            throw e;
        }
    }
}
