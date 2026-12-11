package com.pms.service;

import java.sql.SQLException;
import java.util.Optional;

import com.pms.dao.UserDAO;
import com.pms.model.User;

public final class AuthService {
    private final UserDAO users = new UserDAO();

    public Optional<User> login(String username, char[] password, String role) throws SQLException {
        if (username.isBlank() || password.length == 0
                || !("dokter".equals(role) || "perawat".equals(role))) {
            return Optional.empty();
        }
        return users.authenticate(username.strip(), password, role);
    }
}
