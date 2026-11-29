package com.pms.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.pms.view.components.Sidebar;
import com.pms.view.components.Theme;
import com.pms.view.pages.DashboardPanel;

/**
 * Jendela utama setelah login: sidebar di kiri, isi halaman di kanan.
 * Halaman diganti lewat CardLayout setiap kali menu di sidebar diklik.
 */
public class DashboardFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Sidebar sidebar;

    public DashboardFrame() {
        super("Sistem Manajemen Pasien");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        sidebar = new Sidebar(this::showPage, this::logout);
        content.setBackground(Theme.PAGE_BG);

        // Halaman yang sudah jadi
        addPage(Sidebar.DASHBOARD, new DashboardPanel(this::showPage));

        // Halaman lain masih berupa placeholder. Kalau panelnya sudah dibuat
        // (misalnya PasienPanel), ganti baris di bawah menjadi:
        // addPage(Sidebar.PASIEN, new PasienPanel());
        for (Sidebar.Entry entry : Sidebar.ENTRIES) {
            if (!Sidebar.DASHBOARD.equals(entry.key)) {
                addPage(entry.key, placeholder(entry.title));
            }
        }

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 640));
        setLocationRelativeTo(null);
    }

    /** Mendaftarkan halaman baru. Panel yang sudah ada dengan key sama akan diganti. */
    public void addPage(String key, JPanel page) {
        content.add(page, key);
    }

    /** Menampilkan halaman dan menandai menu yang sesuai di sidebar. */
    public void showPage(String key) {
        cards.show(content, key);
        sidebar.setActive(key);
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            // TODO: hapus sesi di SessionManager sebelum kembali ke login
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private JPanel placeholder(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.PAGE_BG);
        panel.add(Theme.label("Halaman " + title + " belum dibuat", Font.PLAIN, 16, Theme.TEXT_MUTED));
        return panel;
    }
}
