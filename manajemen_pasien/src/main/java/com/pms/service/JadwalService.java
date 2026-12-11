package com.pms.service;

import com.pms.model.Jadwal;
import com.pms.dao.JadwalDAO;

public final class JadwalService extends BaseCrudService<Jadwal, JadwalDAO> {
    public JadwalService() {
        super(new JadwalDAO(), true);
    }
}
