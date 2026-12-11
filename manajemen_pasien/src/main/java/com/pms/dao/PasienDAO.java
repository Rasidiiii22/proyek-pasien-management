package com.pms.dao;

import java.time.LocalDate;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.pms.model.Pasien;

public final class PasienDAO extends JdbcCrudDAO<Pasien> {
    public PasienDAO() {
        super("pasien", "id_pasien", "nama,tgl_lahir,jenis_kelamin,kontak,alamat", "?,?::date,?,?,?",
                "t.nama,t.tgl_lahir,t.jenis_kelamin,t.kontak,t.alamat", "", "jadwal");
    }

    public List<String[]> selectPatients() throws SQLException {
        return select("SELECT id_pasien || ' | ' || nama FROM pasien ORDER BY nama, id_pasien");
    }

    public List<String[]> patientProfiles() throws SQLException {
        return select("SELECT p.nama,p.jenis_kelamin,p.tgl_lahir,p.kontak,p.alamat,"
                + "r.tinggi_badan,r.berat_badan,r.diagnosis FROM pasien p LEFT JOIN LATERAL "
                + "(SELECT tinggi_badan,berat_badan,diagnosis FROM riwayat_pasien WHERE id_pasien=p.id_pasien "
                + "ORDER BY id_riwayat DESC LIMIT 1) r ON true ORDER BY p.nama,p.id_pasien");
    }

    @Override
    protected Pasien readRow(ResultSet row) throws SQLException {
        return new Pasien(row.getInt("id_pasien"),
                row.getString("nama"),
                row.getObject("tgl_lahir", LocalDate.class),
                row.getString("jenis_kelamin"),
                row.getString("kontak"),
                row.getString("alamat"));
    }

    @Override
    protected Object[] parameters(Pasien model) {
        return new Object[] {
                model.getNama(),
                model.getTanggalLahir(),
                model.getJenisKelamin(),
                model.getKontak(),
                model.getAlamat()
        };
    }
}
