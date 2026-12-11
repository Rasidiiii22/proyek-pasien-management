package com.pms.service;

import com.pms.model.SifDokter;
import com.pms.dao.SifDokterDAO;

public final class SifDokterService extends BaseCrudService<SifDokter, SifDokterDAO> {
    public SifDokterService() {
        super(new SifDokterDAO(), true);
    }
}
