package com.pms.service;

import java.sql.SQLException;
import java.util.List;

import com.pms.dao.DokterDAO;
import com.pms.dao.JadwalDAO;
import com.pms.dao.PasienDAO;
import com.pms.dao.SifDokterDAO;

public final class DashboardService extends SessionService {
    private final DokterDAO dokterDAO = new DokterDAO();
    private final PasienDAO pasienDAO = new PasienDAO();
    private final JadwalDAO jadwalDAO = new JadwalDAO();
    private final SifDokterDAO sifDokterDAO = new SifDokterDAO();

    public DashboardData dashboard() throws SQLException {
        requireSession();
        return new DashboardData(pasienDAO.count(), dokterDAO.count(),
                jadwalDAO.todayAppointments(), sifDokterDAO.todayShifts());
    }

    public static final class DashboardData {
        public final int patients;
        public final int doctors;
        public final List<String[]> appointments;
        public final List<String[]> shifts;

        private DashboardData(int patients, int doctors, List<String[]> appointments, List<String[]> shifts) {
            this.patients = patients;
            this.doctors = doctors;
            this.appointments = appointments;
            this.shifts = shifts;
        }
    }
}
