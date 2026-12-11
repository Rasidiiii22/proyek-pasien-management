package com.pms.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.pms.model.Dokter;
import com.pms.model.SifDokter;

public final class SifDokterDAO extends JdbcCrudDAO<SifDokter> {
    public SifDokterDAO() {
        super("shift_dokter", "id_shift", "id_dokter,tanggal,waktu_mulai,waktu_selesai,status",
                "?::int,?::date,?::time,?::time,?",
                "t.id_dokter,t.tanggal,t.waktu_mulai,t.waktu_selesai,t.status,d.nama AS nama_dokter",
                " JOIN dokter d ON d.id_dokter=t.id_dokter");
    }

    public List<String[]> todayShifts() throws SQLException {
        return select("SELECT d.nama,d.spesialis,string_agg(to_char(s.waktu_mulai,'HH24:MI') || ' - ' "
                + "|| to_char(s.waktu_selesai,'HH24:MI'), ', ' ORDER BY s.waktu_mulai) "
                + "FROM shift_dokter s JOIN dokter d USING (id_dokter) WHERE s.tanggal=CURRENT_DATE "
                + "GROUP BY d.id_dokter ORDER BY d.nama,d.id_dokter");
    }

    @Override
    protected SifDokter readRow(ResultSet row) throws SQLException {
        return new SifDokter(row.getInt("id_shift"),
                Dokter.reference(row.getInt("id_dokter"), row.getString("nama_dokter")),
                row.getObject("tanggal", LocalDate.class),
                row.getObject("waktu_mulai", LocalTime.class),
                row.getObject("waktu_selesai", LocalTime.class),
                row.getString("status"));
    }

    @Override
    protected Object[] parameters(SifDokter model) {
        return new Object[] {
                model.getDokter().getId(),
                model.getTanggal(),
                model.getWaktuMulai(),
                model.getWaktuSelesai(),
                model.getStatus()
        };
    }
}
