package com.pms.dao;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.pms.model.Dokter;
import com.pms.model.Pasien;
import com.pms.model.RiwayatPasien;

public final class RiwayatPasienDAO extends JdbcCrudDAO<RiwayatPasien> {
    public RiwayatPasienDAO() {
        super("riwayat_pasien", "id_riwayat", "id_pasien,id_dokter,diagnosis,catatan,tinggi_badan,berat_badan",
                "?::int,?::int,?,?,?::numeric,?::numeric",
                "t.id_pasien,t.id_dokter,t.diagnosis,t.catatan,t.tinggi_badan,t.berat_badan,d.nama AS nama_dokter,p.nama AS nama_pasien",
                " JOIN pasien p ON p.id_pasien=t.id_pasien LEFT JOIN dokter d ON d.id_dokter=t.id_dokter");
    }

    @Override
    protected RiwayatPasien readRow(ResultSet row) throws SQLException {
        return new RiwayatPasien(row.getInt("id_riwayat"),
                Pasien.reference(row.getInt("id_pasien"), row.getString("nama_pasien")),
                row.getObject("id_dokter") == null ? null :
                        Dokter.reference(row.getInt("id_dokter"), row.getString("nama_dokter")),
                row.getString("diagnosis"),
                row.getString("catatan"),
                row.getBigDecimal("tinggi_badan"),
                row.getBigDecimal("berat_badan"));
    }

    @Override
    protected Object[] parameters(RiwayatPasien model) {
        return new Object[] {
                model.getPasien().getId(),
                model.getDokter() == null ? null : model.getDokter().getId(),
                model.getDiagnosis(),
                model.getCatatan(),
                model.getTinggiBadan(),
                model.getBeratBadan()
        };
    }
}
