package com.pms.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.pms.service.DashboardService;
import com.pms.service.DokterService;
import com.pms.service.JadwalService;
import com.pms.service.PasienService;
import com.pms.service.RiwayatPasienService;
import com.pms.service.SifDokterService;
import com.pms.util.SessionManager;
import com.pms.view.components.Sidebar;
import com.pms.view.components.Theme;
import com.pms.view.pages.DashboardPanel;
import com.pms.view.pages.CrudPanel;
import com.pms.view.pages.DokterPanel;
import com.pms.view.pages.JadwalPanel;
import com.pms.view.pages.PasienPanel;
import com.pms.view.pages.ProfilDokterPanel;
import com.pms.view.pages.ProfilPasienPanel;
import com.pms.view.pages.RiwayatPasienPanel;
import com.pms.view.pages.SifDokterPanel;

/**
 * Jendela utama setelah login: sidebar di kiri, isi halaman di kanan.
 * Halaman diganti lewat CardLayout setiap kali menu di sidebar diklik.
 */
public class DashboardFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Sidebar sidebar;
    private final Map<String, Runnable> reloaders = new HashMap<>();
    private final Set<JPanel> loading = new HashSet<>();

    public DashboardFrame() {
        super("Sistem Manajemen Pasien");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        sidebar = new Sidebar(this::showPage, this::logout);
        content.setBackground(Theme.PAGE_BG);

        DashboardService dashboardService = new DashboardService();
        DokterService dokter = new DokterService();
        PasienService pasien = new PasienService();
        DashboardPanel dashboard = new DashboardPanel(this::showPage);
        addLivePage(Sidebar.DASHBOARD, dashboard, dashboardService::dashboard, data -> {
            dashboard.setStatistik(data.patients, data.doctors, data.appointments.size(), data.shifts.size());
            dashboard.setJadwalHariIni(data.appointments, data.appointments.size());
            dashboard.setDokterBertugas(data.shifts, data.shifts.size());
        });
        addCrudPage(Sidebar.PASIEN, new PasienPanel(pasien));
        addCrudPage(Sidebar.DOKTER, new DokterPanel(dokter));
        addCrudPage(Sidebar.RIWAYAT, new RiwayatPasienPanel(new RiwayatPasienService(), pasien, dokter));
        addCrudPage(Sidebar.JADWAL, new JadwalPanel(new JadwalService(), dokter, pasien));
        addCrudPage(Sidebar.SIF, new SifDokterPanel(new SifDokterService(), dokter));

        ProfilPasienPanel patients = new ProfilPasienPanel(this::showPage);
        addLivePage(Sidebar.PROFIL_PASIEN, patients, pasien::profiles, patients::setData);
        ProfilDokterPanel doctors = new ProfilDokterPanel(this::showPage);
        addLivePage(Sidebar.PROFIL_DOKTER, doctors, dokter::profiles, doctors::setData);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 640));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                showPage(Sidebar.DASHBOARD);
            }
        });
    }

    /** Mendaftarkan halaman baru. Panel yang sudah ada dengan key sama akan diganti. */
    public void addPage(String key, JPanel page) {
        content.add(page, key);
    }

    private void addCrudPage(String key, CrudPanel<?> page) {
        addPage(key, page);
        reloaders.put(key, page::reload);
    }

    private <T> void addLivePage(String key, JPanel page, Callable<T> load, Consumer<T> display) {
        addPage(key, page);
        reloaders.put(key, () -> {
            if (loading.add(page)) {
                DatabaseTask.run(page, load, display, () -> loading.remove(page));
            }
        });
    }

    /** Menampilkan halaman dan menandai menu yang sesuai di sidebar. */
    public void showPage(String key) {
        cards.show(content, key);
        sidebar.setActive(key);
        Runnable reload = reloaders.get(key);
        if (reload != null) {
            reload.run();
        }
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            SessionManager.clear();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

}
