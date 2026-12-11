package com.pms.view.pages;

import java.time.LocalDateTime;
import java.util.List;

import com.pms.model.Dokter;
import com.pms.model.Pasien;
import com.pms.model.Jadwal;
import com.pms.service.DokterService;
import com.pms.service.JadwalService;
import com.pms.service.PasienService;
import com.pms.view.components.FormDialog.Field;

public class JadwalPanel extends CrudPanel<Jadwal> {
    public JadwalPanel(JadwalService service, DokterService dokter, PasienService pasien) {
        super("Manajemen Jadwal", "Lihat jadwal pemeriksaan pasien", "Jadwal", "Cari jadwal...",
                List.of(Field.text("Dokter"), Field.text("Pasien"), Field.text("Jenis Jadwal"),
                        Field.dateTime("Waktu"), Field.text("Status"), Field.area("Catatan")),
                new double[] { 1.5, 1.1, 1.1, 1.1, 1.1, 1.5 }, 4, null, -1, service, dokter::options, pasien::options);
    }

    @Override
    protected Jadwal fromForm(Integer id, String[] values) {
        return new Jadwal(id,
                reference(values[0], Dokter::reference),
                reference(values[1], Pasien::reference),
                optional(values[2]),
                LocalDateTime.parse(values[3].replace(' ', 'T')),
                optional(values[4]),
                optional(values[5]));
    }

    @Override
    protected String[] toRow(Jadwal model) {
        return new String[] {
                label(model.getDokter()),
                label(model.getPasien()),
                text(model.getJenisJadwal()),
                text(model.getWaktu()).replace('T', ' '),
                text(model.getStatus()),
                text(model.getCatatan()),
                text(model.getId())
        };
    }
}
