package com.pms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import com.pms.config.DatabaseConnection;
import com.pms.model.User;
import com.pms.util.PasswordUtil;

public final class UserDAO {
    public Optional<User> authenticate(String username, char[] password, String role) throws SQLException {
        String sql = "SELECT id_users, id_dokter, username, role, password FROM users "
                + "WHERE username = ? AND role = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, role);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next() || !PasswordUtil.verify(password, row.getString("password"))) {
                    return Optional.empty();
                }
                return Optional.of(new User(row.getInt("id_users"), row.getObject("id_dokter", Integer.class),
                        row.getString("username"), row.getString("role")));
            }
        }
    }
}
