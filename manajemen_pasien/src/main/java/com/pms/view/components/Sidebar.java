package com.pms.view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.pms.view.components.Icons.Kind;

/**
 * Menu navigasi di sisi kiri. Setiap menu punya "key" yang dipakai
 * DashboardFrame untuk menampilkan halaman yang sesuai.
 */
public class Sidebar extends JPanel {

    public static final String DASHBOARD = "dashboard";
    public static final String PASIEN = "pasien";
    public static final String DOKTER = "dokter";
    public static final String PROFIL_PASIEN = "profil_pasien";
    public static final String PROFIL_DOKTER = "profil_dokter";
    public static final String RIWAYAT = "riwayat";
    public static final String JADWAL = "jadwal";
    public static final String SIF = "sif";

    /** Satu baris menu. */
    public static final class Entry {
        public final String key;
        public final String title;
        final Kind icon;

        Entry(String key, String title, Kind icon) {
            this.key = key;
            this.title = title;
            this.icon = icon;
        }
    }

    /** Daftar menu, urutannya sama dengan yang tampil. Tambah menu baru di sini. */
    public static final List<Entry> ENTRIES = Collections.unmodifiableList(Arrays.asList(
            new Entry(DASHBOARD, "Dashboard", Kind.GRID),
            new Entry(PASIEN, "Manajemen Pasien", Kind.USERS),
            new Entry(DOKTER, "Manajemen Dokter", Kind.STETHOSCOPE),
            new Entry(PROFIL_PASIEN, "Profil Pasien", Kind.USERS),
            new Entry(PROFIL_DOKTER, "Profil Dokter", Kind.STETHOSCOPE),
            new Entry(RIWAYAT, "Riwayat Medis", Kind.CLIPBOARD),
            new Entry(JADWAL, "Manajemen Jadwal", Kind.CALENDAR),
            new Entry(SIF, "Manajemen Sif", Kind.CLOCK)));

    private final Map<String, MenuButton> buttons = new LinkedHashMap<>();

    public Sidebar(Consumer<String> onNavigate, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(Theme.SIDEBAR);
        setPreferredSize(new Dimension(248, 100));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Judul aplikasi
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel name = Theme.label("SMP", Font.BOLD, 22, Color.WHITE);
        JLabel desc = Theme.label("<html>Sistem Manajemen<br>Pasien</html>", Font.PLAIN, 11,
                new Color(0xDB, 0xE7, 0xF5));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(name);
        brand.add(Box.createVerticalStrut(4));
        brand.add(desc);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));
        add(brand, BorderLayout.NORTH);

        // Daftar menu
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        for (Entry entry : ENTRIES) {
            MenuButton button = new MenuButton(entry.title, entry.icon);
            button.addActionListener(e -> onNavigate.accept(entry.key));
            buttons.put(entry.key, button);
            menu.add(button);
            menu.add(Box.createVerticalStrut(6));
        }
        add(menu, BorderLayout.CENTER);

        // Tombol keluar
        MenuButton logout = new MenuButton("Keluar", Kind.LOGOUT);
        logout.addActionListener(e -> onLogout.run());
        add(logout, BorderLayout.SOUTH);

        setActive(DASHBOARD);
    }

    /** Menandai menu yang sedang dibuka. */
    public void setActive(String key) {
        for (Map.Entry<String, MenuButton> item : buttons.entrySet()) {
            item.getValue().setActive(item.getKey().equals(key));
        }
    }

    /** Tombol menu: putih saat aktif, sedikit terang saat disorot mouse. */
    private static class MenuButton extends JButton {
        private final Kind kind;
        private boolean active;
        private boolean hover;

        MenuButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setFont(Theme.font(Font.BOLD, 13));
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(14);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(100, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
            refresh();
        }

        void setActive(boolean value) {
            active = value;
            refresh();
        }

        private void refresh() {
            Color color = active ? Theme.SIDEBAR : Color.WHITE;
            setForeground(color);
            setIcon(Icons.icon(kind, 20, color));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
