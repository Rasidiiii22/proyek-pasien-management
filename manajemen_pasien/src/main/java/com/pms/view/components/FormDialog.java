package com.pms.view.components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;

/**
 * Jendela isian (form) untuk menambah atau mengubah satu baris data.
 * Isi form ditentukan oleh daftar Field, jadi bisa dipakai untuk dokter, jadwal, dan lainnya.
 *
 * Pemakaian:
 *   String[] hasil = FormDialog.show(this, "Tambah Dokter", daftarField, null, null);
 *   if (hasil != null) { ... simpan ... }   // null berarti pengguna menekan Batal
 */
public final class FormDialog {

    public enum Type {
        TEXT, COMBO, AREA, DATE, DATETIME, TIME, NUMBER
    }

    /** Deskripsi satu isian di form. Buat lewat Field.text(...), Field.combo(...), dan seterusnya. */
    public static final class Field {
        public final String label;
        final Type type;
        final String[] options;
        final boolean required;

        private Field(String label, Type type, String[] options) {
            this(label, type, options, true);
        }

        private Field(String label, Type type, String[] options, boolean required) {
            this.label = label;
            this.type = type;
            this.options = options;
            this.required = required;
        }

        public static Field text(String label) {
            return new Field(label, Type.TEXT, null);
        }

        public static Field combo(String label, String... options) {
            return new Field(label, Type.COMBO, options);
        }

        /** Isian teks panjang (beberapa baris). Tidak wajib diisi. */
        public static Field area(String label) {
            return new Field(label, Type.AREA, null, false);
        }

        /** Tanggal dengan format 2026-12-31. */
        public static Field date(String label) {
            return new Field(label, Type.DATE, null);
        }

        /** Tanggal dan jam dengan format 2026-12-31 09:30. */
        public static Field dateTime(String label) {
            return new Field(label, Type.DATETIME, null);
        }

        /** Jam dengan format 09:30. */
        public static Field time(String label) {
            return new Field(label, Type.TIME, null);
        }

        public static Field number(String label) {
            return new Field(label, Type.NUMBER, null);
        }

        /** Menjadikan isian ini boleh dikosongkan. */
        public Field optional() {
            return new Field(label, type, options, false);
        }

        String petunjuk() {
            switch (type) {
                case DATE:
                    return " (contoh: 2026-12-31)";
                case DATETIME:
                    return " (contoh: 2026-12-31 09:30)";
                case TIME:
                    return " (contoh: 09:30)";
                default:
                    return "";
            }
        }
    }

    private FormDialog() {
    }

    /**
     * Menampilkan form dan menunggu sampai ditutup.
     *
     * @param initial   nilai awal tiap isian (untuk mode ubah), atau null untuk form kosong
     * @param validator pemeriksaan tambahan setelah semua isian valid: mengembalikan pesan
     *                  kesalahan, atau null kalau data sudah benar. Boleh null.
     * @return nilai tiap isian (urutan sama dengan fields), atau null kalau dibatalkan
     */
    public static String[] show(Component parent, String title, List<Field> fields, String[] initial,
            Function<String[], String> validator) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(java.awt.Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        root.add(Theme.label(title, Font.BOLD, 18, Theme.TITLE), BorderLayout.NORTH);

        // ---- isian ----
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        JComponent[] inputs = new JComponent[fields.size()];

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        int y = 0;
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            JLabel label = Theme.label(f.label + (f.required ? " *" : "") + f.petunjuk(), Font.BOLD, 12,
                    Theme.TEXT_LABEL);
            c.gridy = y++;
            c.insets = new Insets(14, 0, 5, 0);
            form.add(label, c);

            inputs[i] = buatInput(f, initial != null ? initial[i] : "");
            c.gridy = y++;
            c.insets = new Insets(0, 0, 0, 0);
            form.add(inputs[i], c);
        }
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // ---- pesan error + tombol ----
        JLabel error = Theme.label(" ", Font.PLAIN, 12, Theme.ERROR);
        JButton batal = Ui.outlineButton("Batal");
        JButton simpan = Ui.primaryButton("Simpan");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(batal);
        buttons.add(simpan);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        bottom.add(error, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        final String[][] hasil = { null };

        simpan.addActionListener(e -> {
            String[] nilai = new String[fields.size()];
            for (int i = 0; i < nilai.length; i++) {
                nilai[i] = bacaNilai(inputs[i]);
                String salah = periksa(fields.get(i), nilai[i]);
                if (salah != null) {
                    error.setText(salah);
                    inputs[i].requestFocusInWindow();
                    return;
                }
            }
            if (validator != null) {
                String salah = validator.apply(nilai);
                if (salah != null) {
                    error.setText(salah);
                    return;
                }
            }
            hasil[0] = nilai;
            dialog.dispose();
        });
        batal.addActionListener(e -> dialog.dispose());

        // Tombol Esc menutup form
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setContentPane(root);
        dialog.setResizable(false);
        dialog.pack();
        // Batasi tinggi supaya muat di layar kecil; sisanya bisa di-scroll
        int maxTinggi = 640;
        if (dialog.getHeight() > maxTinggi) {
            dialog.setSize(Math.max(dialog.getWidth(), 460), maxTinggi);
        } else {
            dialog.setSize(Math.max(dialog.getWidth(), 460), dialog.getHeight());
        }
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true); // berhenti di sini sampai dialog ditutup
        return hasil[0];
    }

    // ------------------------------------------------------------------

    private static JComponent buatInput(Field f, String nilaiAwal) {
        switch (f.type) {
            case COMBO: {
                JComboBox<String> combo = Ui.comboBox(f.options);
                combo.setPreferredSize(new java.awt.Dimension(300, 40));
                if (nilaiAwal != null && !nilaiAwal.isEmpty()) {
                    if (!java.util.Arrays.asList(f.options).contains(nilaiAwal)) {
                        combo.addItem(nilaiAwal);
                    }
                    combo.setSelectedItem(nilaiAwal);
                }
                return combo;
            }
            case AREA: {
                JTextArea area = new JTextArea(nilaiAwal, 3, 20);
                area.setFont(Theme.font(Font.PLAIN, 13));
                area.setForeground(Theme.TEXT);
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                JScrollPane pane = new JScrollPane(area);
                pane.setBorder(new LineBorder(Theme.BORDER, 1, true));
                return pane;
            }
            default: {
                JTextField field = Ui.inputField();
                field.setText(nilaiAwal);
                return field;
            }
        }
    }

    private static String bacaNilai(JComponent input) {
        if (input instanceof JComboBox) {
            Object dipilih = ((JComboBox<?>) input).getSelectedItem();
            return dipilih == null ? "" : dipilih.toString();
        }
        if (input instanceof JScrollPane) {
            JTextArea area = (JTextArea) ((JScrollPane) input).getViewport().getView();
            return area.getText().trim();
        }
        return ((JTextField) input).getText().trim();
    }

    /** Mengembalikan pesan kesalahan, atau null kalau isian benar. */
    private static String periksa(Field f, String nilai) {
        if (nilai.isEmpty()) {
            return f.required ? f.label + " wajib diisi." : null;
        }
        try {
            switch (f.type) {
                case DATE:
                    LocalDate.parse(nilai);
                    break;
                case DATETIME:
                    LocalDateTime.parse(nilai.replace(' ', 'T'));
                    break;
                case TIME:
                    LocalTime.parse(nilai);
                    break;
                case NUMBER:
                    new BigDecimal(nilai.replace(',', '.'));
                    break;
                default:
                    break;
            }
        } catch (DateTimeParseException | NumberFormatException e) {
            return f.type == Type.NUMBER ? f.label + " harus berupa angka."
                    : "Format " + f.label + " salah" + f.petunjuk() + ".";
        }
        return null;
    }
}
