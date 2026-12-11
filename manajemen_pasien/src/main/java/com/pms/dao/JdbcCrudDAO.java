package com.pms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pms.config.DatabaseConnection;
import com.pms.model.Entity;

/** Mekanisme JDBC yang dipakai ulang oleh DAO per tabel. */
public abstract class JdbcCrudDAO<T extends Entity> {
    private final String tableName;
    private final String idColumn;
    private final String columns;
    private final String parameters;
    private final String listSql;
    private final List<String> scheduleDependencies;

    JdbcCrudDAO(String tableName, String idColumn, String columns, String parameters,
            String projection, String joins, String... scheduleDependencies) {
        this.tableName = tableName;
        this.idColumn = idColumn;
        this.columns = columns;
        this.parameters = parameters;
        this.listSql = "SELECT " + projection + ", t." + idColumn + " FROM "
                + tableName + " t" + joins + " ORDER BY t." + idColumn;
        this.scheduleDependencies = List.of(scheduleDependencies);
    }

    protected abstract T readRow(ResultSet row) throws SQLException;

    protected abstract Object[] parameters(T model);

    public List<T> list() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(listSql);
             ResultSet result = statement.executeQuery()) {
            List<T> rows = new ArrayList<>();
            while (result.next()) {
                rows.add(readRow(result));
            }
            return rows;
        }
    }

    public int count() throws SQLException {
        return Integer.parseInt(select("SELECT count(*) FROM " + tableName).get(0)[0]);
    }

    protected List<String[]> select(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            int columnCount = result.getMetaData().getColumnCount();
            List<String[]> rows = new ArrayList<>();
            while (result.next()) {
                String[] row = new String[columnCount];
                for (int index = 0; index < columnCount; index++) {
                    String value = result.getString(index + 1);
                    row[index] = value == null ? "" : value;
                }
                rows.add(row);
            }
            return rows;
        }
    }

    public void save(T model) throws SQLException {
        Integer id = model.getId();
        Object[] values = parameters(model);
        String sql;
        if (id == null) {
            sql = "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + parameters + ")";
        } else {
            sql = "UPDATE " + tableName + " SET (" + columns + ") = (" + parameters + ") WHERE "
                    + idColumn + " = ?";
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int index = 0; index < values.length; index++) {
                statement.setObject(index + 1, values[index]);
            }
            if (id != null) {
                statement.setInt(values.length + 1, id);
            }
            requireAffectedRow(statement);
        }
    }

    public void delete(int id, boolean allowScheduleCascade) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            connection.setAutoCommit(false);
            try {
                if (!allowScheduleCascade) {
                    preventScheduleCascade(connection, id);
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM " + tableName + " WHERE " + idColumn + " = ?")) {
                    statement.setInt(1, id);
                    requireAffectedRow(statement);
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    private void preventScheduleCascade(Connection connection, int id) throws SQLException {
        if (scheduleDependencies.isEmpty()) {
            return;
        }
        // FK memerlukan kunci pada baris induk. Tahan kunci ini sampai pemeriksaan dan penghapusan selesai.
        try (PreparedStatement lock = connection.prepareStatement(
                "SELECT 1 FROM " + tableName + " WHERE " + idColumn + " = ? FOR UPDATE")) {
            lock.setInt(1, id);
            try (ResultSet row = lock.executeQuery()) {
                if (!row.next()) {
                    throw new SQLException("Data sudah dihapus.", "02000");
                }
            }
        }
        for (String child : scheduleDependencies) {
            try (PreparedStatement check = connection.prepareStatement(
                    "SELECT 1 FROM " + child + " WHERE " + idColumn + " = ? LIMIT 1")) {
                check.setInt(1, id);
                try (ResultSet row = check.executeQuery()) {
                    if (row.next()) {
                        throw new SecurityException("Penghapusan ini akan menghapus jadwal atau shift dokter.");
                    }
                }
            }
        }
    }

    private static void requireAffectedRow(PreparedStatement statement) throws SQLException {
        if (statement.executeUpdate() != 1) {
            throw new SQLException("Data sudah dihapus atau tidak ditemukan.", "02000");
        }
    }
}
