package com.pms.view.components;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JLabel;

/**
 * Warna dan font yang dipakai bersama oleh semua tampilan.
 * Kalau ingin mengubah tema aplikasi, cukup ubah di file ini.
 */
public final class Theme {

    private Theme() {
    }

    // Warna utama
    public static final Color PRIMARY = new Color(0x25, 0x63, 0xEB);
    public static final Color PRIMARY_DARK = new Color(0x1D, 0x4E, 0xD8);
    public static final Color PRIMARY_SOFT = new Color(0xEF, 0xF6, 0xFF);
    public static final Color SIDEBAR = new Color(0x1C, 0x4A, 0x7A);
    public static final Color PAGE_BG = new Color(0xEB, 0xF3, 0xFC);
    public static final Color TITLE = new Color(0x1E, 0x4E, 0x79);

    // Teks
    public static final Color TEXT = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_LABEL = new Color(0x33, 0x41, 0x55);
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color ERROR = new Color(0xDC, 0x26, 0x26);

    // Garis dan border
    public static final Color BORDER = new Color(0xCB, 0xD5, 0xE1);
    public static final Color CARD_BORDER = new Color(0xDD, 0xE5, 0xEF);
    public static final Color ROW_LINE = new Color(0xE6, 0xEB, 0xF2);
    public static final Color TABLE_HEADER = new Color(0xDC, 0xE9, 0xF7);

    // Status
    public static final Color SUCCESS = new Color(0x05, 0x96, 0x69);

    private static final String FAMILY = pilihFont();

    private static String pilihFont() {
        Set<String> tersedia = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String nama : new String[] { "Inter", "Segoe UI", "Helvetica Neue", "Arial" }) {
            if (tersedia.contains(nama)) {
                return nama;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Font standar aplikasi. style: Font.PLAIN atau Font.BOLD. */
    public static Font font(int style, float size) {
        return new Font(FAMILY, style, 1).deriveFont(style, size);
    }

    /** Membuat JLabel dengan font dan warna sekaligus. */
    public static JLabel label(String text, int style, float size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }
}
