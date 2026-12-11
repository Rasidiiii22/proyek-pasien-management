package com.pms.service;

import java.sql.SQLException;
import java.util.List;

import com.pms.dao.JdbcCrudDAO;
import com.pms.model.Entity;
import com.pms.model.User;

public abstract class BaseCrudService<T extends Entity, D extends JdbcCrudDAO<T>> extends SessionService {
    protected final D dao;
    private final boolean doctorOnly;

    protected BaseCrudService(D dao, boolean doctorOnly) {
        this.dao = dao;
        this.doctorOnly = doctorOnly;
    }

    public final boolean canWrite() {
        return hasSession() && (!doctorOnly || "dokter".equals(sessionUser.getRole()));
    }

    private User requireWrite() {
        User user = requireSession();
        if (doctorOnly && !"dokter".equals(user.getRole())) {
            throw new SecurityException("Perawat hanya dapat melihat jadwal dan shift dokter.");
        }
        return user;
    }

    public final List<T> list() throws SQLException {
        requireSession();
        return dao.list();
    }

    public final void save(T model) throws SQLException {
        requireWrite();
        validate(model);
        dao.save(model);
    }

    protected void validate(T model) {
        // Validasi tambahan sesuai fitur.
    }

    public void delete(int id) throws SQLException {
        User user = requireWrite();
        dao.delete(id, "dokter".equals(user.getRole()));
    }
}
