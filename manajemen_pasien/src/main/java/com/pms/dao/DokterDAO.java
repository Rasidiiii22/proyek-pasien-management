package com.pms.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.pms.model.Dokter;

public final class DokterDAO extends JdbcCrudDAO<Dokter> {
    public DokterDAO() {
        super("dokter", "id_dokter", "nama,spesialis,kontak,alamat", "?,?,?,?",
                "t.nama,t.spesialis,t.kontak,t.alamat", "", "jadwal", "shift_dokter");
    }

    public List<String[]> selectDoctors() throws SQLException {
        return select("SELECT id_dokter || ' | ' || nama FROM dokter ORDER BY nama, id_dokter");
    }

    public List<String[]> doctorProfiles() throws SQLException {
        return select("SELECT d.nama,d.spesialis,d.kontak,d.alamat,"
                + "(SELECT string_agg(to_char(s.waktu_mulai,'HH24:MI') || ' - ' || to_char(s.waktu_selesai,'HH24:MI'),"
                + "'; ' ORDER BY s.waktu_mulai) FROM shift_dokter s WHERE s.id_dokter=d.id_dokter AND s.tanggal=CURRENT_DATE),"
                + "(SELECT count(DISTINCT r.id_pasien) FROM riwayat_pasien r WHERE r.id_dokter=d.id_dokter),"
                + "(SELECT count(*) FROM jadwal j WHERE j.id_dokter=d.id_dokter "
                + "AND j.waktu >= CURRENT_DATE AND j.waktu < CURRENT_DATE + 1) FROM dokter d ORDER BY d.nama,d.id_dokter");
    }

    @Override
    protected Dokter readRow(ResultSet row) throws SQLException {
        return new Dokter(row.getInt("id_dokter"),
                row.getString("nama"),
                row.getString("spesialis"),
                row.getString("kontak"),
                row.getString("alamat"));
    }

    @Override
    protected Object[] parameters(Dokter model) {
        return new Object[] {
                model.getNama(),
                model.getSpesialis(),
                model.getKontak(),
                model.getAlamat()
        };
    }
}
