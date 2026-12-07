package com.pms.view.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;

/**
 * Kumpulan komponen kecil yang dipakai di banyak halaman:
 * tombol, kolom input, kolom pencarian, label status (Badge), dan Avatar inisial.
 * Jadi setiap halaman tidak perlu membuat ulang.
 */
public final class Ui {

    private Ui() {
    }

    // ------------------------------------------------------------------
    // Tombol
    // ------------------------------------------------------------------

    /** Tombol biru penuh, misalnya "+ Tambah Dokter". */
    public static JButton primaryButton(String text) {
        return new RoundButton(text, Theme.PRIMARY, Theme.PRIMARY_DARK, Color.WHITE, null);
    }

    /** Tombol putih dengan garis tepi, misalnya "Batal". */
    public static JButton outlineButton(String text) {
        return new RoundButton(text, Color.WHITE, Theme.PRIMARY_SOFT, Theme.TEXT_LABEL, Theme.BORDER);
    }

    /** Tombol berupa teks berwarna saja (dipakai untuk "Ubah" dan "Hapus" di tabel). */
    public static JButton linkButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setForeground(color);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static class RoundButton extends JButton {
        private final Color normal;
        private final Color hover;
        private final Color outline;

        RoundButton(String text, Color normal, Color hover, Color textColor, Color outline) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            this.outline = outline;
            setFont(Theme.font(Font.BOLD, 13));
            setForeground(textColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? hover : normal);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            if (outline != null) {
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------

    /** Kolom isian biasa (untuk form). */
    public static JTextField inputField() {
        JTextField field = new JTextField();
        field.setFont(Theme.font(Font.PLAIN, 13));
        field.setForeground(Theme.TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        return field;
    }

    /** Kolom pencarian dengan tulisan petunjuk (placeholder) yang hilang saat diketik. */
    public static JTextField searchField(String hint) {
        return new HintField(hint);
    }

    /** Pilihan dropdown dengan font dan tinggi yang seragam. */
    public static JComboBox<String> comboBox(String... options) {
        JComboBox<String> combo = new JComboBox<>(options);
        combo.setFont(Theme.font(Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(Math.max(170, combo.getPreferredSize().width), 38));
        return combo;
    }

    private static class HintField extends JTextField {
        private final String hint;

        HintField(String hint) {
            this.hint = hint;
            setOpaque(false);
            setFont(Theme.font(Font.PLAIN, 13));
            setForeground(Theme.TEXT);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
            setPreferredSize(new Dimension(300, 38));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(isFocusOwner() ? Theme.PRIMARY : Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty()) {
                Graphics2D t = (Graphics2D) g.create();
                t.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                t.setColor(Theme.TEXT_MUTED);
                t.setFont(getFont());
                FontMetrics fm = t.getFontMetrics();
                t.drawString(hint, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                t.dispose();
            }
        }
    }

    // ------------------------------------------------------------------
    // Label status dan avatar
    // ------------------------------------------------------------------

    /** Label status berbentuk pil. Warna ditentukan dari teksnya. */
    public static class Badge extends JComponent {
        private final String text;
        private final Color background;
        private final Color foreground;

        public Badge(String text) {
            this.text = text;
            switch (text) {
                case "Selesai":
                case "Bertugas":
                    background = new Color(0xDC, 0xFC, 0xE7);
                    foreground = new Color(0x15, 0x80, 0x3D);
                    break;
                case "Berlangsung":
                case "Terjadwal":
                    background = new Color(0xDB, 0xEA, 0xFE);
                    foreground = new Color(0x1D, 0x4E, 0xD8);
                    break;
                case "Dibatalkan":
                case "Izin":
                    background = new Color(0xFE, 0xE2, 0xE2);
                    foreground = new Color(0xB9, 0x1C, 0x1C);
                    break;
                default: // Menunggu dan lainnya
                    background = new Color(0xFE, 0xF3, 0xC7);
                    foreground = new Color(0xB4, 0x53, 0x09);
                    break;
            }
            setFont(Theme.font(Font.BOLD, 10.5f));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(text) + 20, 22);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(foreground);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Kotak berisi inisial nama, misalnya "MP" untuk dr. Maya Putri. */
    public static class Avatar extends JComponent {
        private final String initials;
        private final int size;

        public Avatar(String nama, int size) {
            this.initials = inisial(nama);
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setFont(Theme.font(Font.BOLD, size * 0.32f));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(0xE8, 0xF0, 0xFE));
            g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);
            g2.setColor(Theme.PRIMARY_DARK);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (size - fm.stringWidth(initials)) / 2,
                    (size - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** "dr. Maya Putri" menjadi "MP". */
    public static String inisial(String nama) {
        String bersih = nama.replaceFirst("(?i)^dr\\.?\\s*", "").trim();
        StringBuilder sb = new StringBuilder();
        for (String kata : bersih.split("\\s+")) {
            if (!kata.isEmpty() && sb.length() < 2) {
                sb.append(Character.toUpperCase(kata.charAt(0)));
            }
        }
        return sb.toString();
    }
}
