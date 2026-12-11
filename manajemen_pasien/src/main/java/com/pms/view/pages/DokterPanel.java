package com.pms.view.pages;

import java.util.List;

import com.pms.model.Dokter;
import com.pms.service.DokterService;
import com.pms.view.components.FormDialog.Field;

public class DokterPanel extends CrudPanel<Dokter> {
    public DokterPanel(DokterService service) {
        super("Manajemen Dokter", "Kelola data dokter", "Dokter", "Cari dokter...",
                List.of(Field.text("Nama"), Field.text("Spesialisasi"), Field.text("Kontak").optional(),
                        Field.area("Alamat")),
                new double[] { 1.5, 1.1, 1.1, 1.5 }, -1, null, -1, service);
    }

    @Override
    protected Dokter fromForm(Integer id, String[] values) {
        return new Dokter(id,
                optional(values[0]),
                optional(values[1]),
                optional(values[2]),
                optional(values[3]));
    }

    @Override
    protected String[] toRow(Dokter model) {
        return new String[] {
                text(model.getNama()),
                text(model.getSpesialis()),
                text(model.getKontak()),
                text(model.getAlamat()),
                text(model.getId())
        };
    }
}
