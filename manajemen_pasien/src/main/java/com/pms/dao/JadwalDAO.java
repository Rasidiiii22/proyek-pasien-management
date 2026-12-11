package com.pms.dao;

import java.time.LocalDateTime;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.pms.model.Dokter;
import com.pms.model.Pasien;
import com.pms.model.Jadwal;

public final class JadwalDAO extends JdbcCrudDAO<Jadwal> {
    public JadwalDAO() {
        super("jadwal", "id_jadwal", "id_dokter,id_pasien,jenis_jadwal,waktu,status,catatan",
                "?::int,?::int,?,?::timestamp,?,?",
                "t.id_dokter,t.id_pasien,t.jenis_jadwal,t.waktu,t.status,t.catatan,d.nama AS nama_dokter,p.nama AS nama_pasien",
                " JOIN dokter d ON d.id_dokter=t.id_dokter JOIN pasien p ON p.id_pasien=t.id_pasien");
    }

    public List<String[]> todayAppointments() throws SQLException {
        return select("SELECT p.nama,d.nama,to_char(j.waktu,'HH24:MI'),j.jenis_jadwal,j.status "
                + "FROM jadwal j JOIN pasien p USING (id_pasien) JOIN dokter d USING (id_dokter) "
                + "WHERE j.waktu >= CURRENT_DATE AND j.waktu < CURRENT_DATE + 1 ORDER BY j.waktu,j.id_jadwal");
    }

    @Override
    protected Jadwal readRow(ResultSet row) throws SQLException {
        return new Jadwal(row.getInt("id_jadwal"),
                Dokter.reference(row.getInt("id_dokter"), row.getString("nama_dokter")),
                Pasien.reference(row.getInt("id_pasien"), row.getString("nama_pasien")),
                row.getString("jenis_jadwal"),
                row.getObject("waktu", LocalDateTime.class),
                row.getString("status"),
                row.getString("catatan"));
    }

    @Override
    protected Object[] parameters(Jadwal model) {
        return new Object[] {
                model.getDokter().getId(),
                model.getPasien().getId(),
                model.getJenisJadwal(),
                model.getWaktu(),
                model.getStatus(),
                model.getCatatan()
        };
    }
}
