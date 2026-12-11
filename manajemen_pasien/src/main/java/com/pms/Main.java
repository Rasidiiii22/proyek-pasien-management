package com.pms;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.pms.config.DatabaseConnection;
import com.pms.view.LoginFrame;

/** Titik masuk aplikasi: menampilkan halaman login. */
public class Main {
    public static void main(String[] args) {
        if (args.length == 1 && "--cek-database".equals(args[0])) {
            try (Connection connection = DatabaseConnection.getConnection()) {
                if (!connection.isValid(5)) {
                    throw new SQLException("Koneksi PostgreSQL tidak valid.");
                }
                System.out.println("Koneksi PostgreSQL berhasil.");
            } catch (SQLException e) {
                System.err.println("Koneksi PostgreSQL gagal. " + e.getMessage());
                System.exit(1);
            }
            return;
        }

        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // pakai tampilan bawaan Java jika gagal
            }
            new LoginFrame().setVisible(true);
        });
    }
}
