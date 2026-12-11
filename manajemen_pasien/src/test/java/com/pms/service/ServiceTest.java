package com.pms.service;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import com.pms.model.Pasien;
import com.pms.model.RiwayatPasien;
import org.junit.After;
import org.junit.Test;

import com.pms.model.User;
import com.pms.util.SessionManager;

public class ServiceTest {
    @After
    public void logout() {
        SessionManager.clear();
    }

    @Test
    public void nurseCanOnlyReadSchedulesAndShifts() {
        SessionManager.start(new User(1, null, "nurse", "perawat"));
        assertTrue(new DokterService().canWrite());
        assertTrue(new PasienService().canWrite());
        assertTrue(new RiwayatPasienService().canWrite());
        JadwalService jadwal = new JadwalService();
        SifDokterService sif = new SifDokterService();
        assertFalse(jadwal.canWrite());
        assertFalse(sif.canWrite());
        assertThrows(SecurityException.class, () -> jadwal.save(null));
        assertThrows(SecurityException.class, () -> sif.save(null));
    }

    @Test
    public void servicesExpireWhenSessionChanges() {
        SessionManager.start(new User(2, 1, "doctor", "dokter"));
        JadwalService jadwal = new JadwalService();
        DashboardService dashboard = new DashboardService();
        assertTrue(jadwal.canWrite());
        assertTrue(new SifDokterService().canWrite());
        SessionManager.start(new User(3, 2, "other", "dokter"));
        assertFalse(jadwal.canWrite());
        assertThrows(SecurityException.class, jadwal::list);
        assertThrows(SecurityException.class, dashboard::dashboard);
    }

    @Test
    public void historyAllowsMissingDoctorAndChecksMeasurements() {
        RiwayatPasienService service = new RiwayatPasienService();
        Pasien patient = Pasien.reference(5, "Patient");
        service.validate(new RiwayatPasien(1, patient, null, "A", null, BigDecimal.ZERO, null));
        for (String invalid : new String[]{"-1", "1000"}) {
            assertThrows(IllegalArgumentException.class, () -> service.validate(
                    new RiwayatPasien(1, patient, null, "A", null, new BigDecimal(invalid), null)));
        }
    }
}
