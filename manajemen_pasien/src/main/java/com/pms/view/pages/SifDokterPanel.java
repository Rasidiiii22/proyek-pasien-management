package com.pms.view.pages;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.pms.model.Dokter;
import com.pms.model.SifDokter;
import com.pms.service.DokterService;
import com.pms.service.SifDokterService;
import com.pms.view.components.FormDialog.Field;

public class SifDokterPanel extends CrudPanel<SifDokter> {
    public SifDokterPanel(SifDokterService service, DokterService dokter) {
        super("Shift Dokter", "Lihat jadwal tugas dokter", "Shift", "Cari shift...",
                List.of(Field.text("Dokter"), Field.date("Tanggal"), Field.time("Waktu Mulai"),
                        Field.time("Waktu Selesai"), Field.text("Status")),
                new double[] { 1.5, 1.1, 1.1, 1.1, 1.5 }, 4, null, -1, service, dokter::options);
    }

    @Override
    protected SifDokter fromForm(Integer id, String[] values) {
        return new SifDokter(id,
                reference(values[0], Dokter::reference),
                LocalDate.parse(values[1]),
                LocalTime.parse(values[2]),
                LocalTime.parse(values[3]),
                optional(values[4]));
    }

    @Override
    protected String[] toRow(SifDokter model) {
        return new String[] {
                label(model.getDokter()),
                text(model.getTanggal()),
                text(model.getWaktuMulai()),
                text(model.getWaktuSelesai()),
                text(model.getStatus()),
                text(model.getId())
        };
    }
}
