package com.pms.view.pages;

import static org.junit.Assert.*;

import javax.swing.SwingUtilities;
import org.junit.Test;

import com.pms.model.Jadwal;
import com.pms.model.RiwayatPasien;
import com.pms.service.DokterService;
import com.pms.service.JadwalService;
import com.pms.service.PasienService;
import com.pms.service.RiwayatPasienService;
import com.pms.service.SifDokterService;

public class ModelPanelTest {
    @Test
    public void formAndTableUseTheSameFields() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DokterService dokter = new DokterService();
            PasienService pasien = new PasienService();
            DokterPanel doctors = new DokterPanel(dokter);
            assertArrayEquals(new String[]{"A", "B", "", "C", "7"},
                    doctors.toRow(doctors.fromForm(7, new String[]{"A", "B", "", "C"})));
            PasienPanel patients = new PasienPanel(pasien);
            assertArrayEquals(new String[]{"P", "2000-02-01", "L", "", "X", "3"},
                    patients.toRow(patients.fromForm(3, new String[]{"P", "2000-02-01", "L", "", "X"})));
            JadwalPanel schedules = new JadwalPanel(new JadwalService(), dokter, pasien);
            String[] values = {"7 | A", "3 | P", "K", "2026-01-02 09:30", "S", ""};
            Jadwal item = schedules.fromForm(null, values);
            assertNull(item.getId());
            assertEquals(Integer.valueOf(7), item.getDokter().getId());
            assertEquals(Integer.valueOf(3), item.getPasien().getId());
            assertArrayEquals(new String[]{"7 | A", "3 | P", "K", "2026-01-02 09:30", "S", "", ""},
                    schedules.toRow(item));
            values[0] = "Invalid";
            assertThrows(IllegalArgumentException.class, () -> schedules.fromForm(null, values));

            SifDokterPanel shifts = new SifDokterPanel(new SifDokterService(), dokter);
            assertArrayEquals(new String[]{"7 | A", "2026-01-02", "08:00", "16:00", "S", "4"},
                    shifts.toRow(shifts.fromForm(4, new String[]{"7 | A", "2026-01-02", "08:00", "16:00", "S"})));
            RiwayatPasienPanel histories = new RiwayatPasienPanel(new RiwayatPasienService(), pasien, dokter);
            RiwayatPasien history = histories.fromForm(9, new String[]{"3 | P", "", "D", "", "160,5", ""});
            assertNull(history.getDokter());
            assertArrayEquals(new String[]{"3 | P", "", "D", "", "160.5", "", "9"}, histories.toRow(history));
        });
    }
}
