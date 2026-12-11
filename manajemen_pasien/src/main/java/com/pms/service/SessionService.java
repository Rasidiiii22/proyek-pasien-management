package com.pms.service;

import com.pms.model.User;
import com.pms.util.SessionManager;

abstract class SessionService {
    protected final User sessionUser = SessionManager.getCurrentUser();

    protected final boolean hasSession() {
        return sessionUser != null && sessionUser == SessionManager.getCurrentUser()
                && ("dokter".equals(sessionUser.getRole()) || "perawat".equals(sessionUser.getRole()));
    }

    protected final User requireSession() {
        if (!hasSession()) {
            throw new SecurityException("Sesi berakhir. Silakan login kembali.");
        }
        return sessionUser;
    }
}
