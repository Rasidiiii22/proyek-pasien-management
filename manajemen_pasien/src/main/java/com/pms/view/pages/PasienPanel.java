package com.pms.view.pages;

import java.time.LocalDate;
import java.util.List;

import com.pms.model.Pasien;
import com.pms.service.PasienService;
import com.pms.view.components.FormDialog.Field;

public class PasienPanel extends CrudPanel<Pasien> {
    public PasienPanel(PasienService service) {
        super("Manajemen Pasien", "Kelola data pasien", "Pasien", "Cari pasien...",
                List.of(Field.text("Nama"), Field.date("Tanggal Lahir"), Field.text("Jenis Kelamin"),
                        Field.text("Kontak").optional(), Field.area("Alamat")),
                new double[] { 1.5, 1.1, 1.1, 1.1, 1.5 }, -1, null, -1, service);
    }

    @Override
    protected Pasien fromForm(Integer id, String[] values) {
        return new Pasien(id,
                optional(values[0]),
                LocalDate.parse(values[1]),
                optional(values[2]),
                optional(values[3]),
                optional(values[4]));
    }

    @Override
    protected String[] toRow(Pasien model) {
        return new String[] {
                text(model.getNama()),
                text(model.getTanggalLahir()),
                text(model.getJenisKelamin()),
                text(model.getKontak()),
                text(model.getAlamat()),
                text(model.getId())
        };
    }
}
