package com.pms;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.pms.view.LoginFrame;

/** Titik masuk aplikasi: menampilkan halaman login. */
public class Main {
    public static void main(String[] args) {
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
