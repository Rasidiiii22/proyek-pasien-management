package com.pms.view.pages;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import com.pms.model.Dokter;
import com.pms.model.Pasien;
import com.pms.model.RiwayatPasien;
import com.pms.service.DokterService;
import com.pms.service.PasienService;
import com.pms.service.RiwayatPasienService;
import com.pms.view.components.FormDialog.Field;
import com.pms.view.components.RoundedPanel;
import com.pms.view.components.Theme;
import com.pms.view.components.Ui;

public class RiwayatPasienPanel extends CrudPanel<RiwayatPasien> {
    public RiwayatPasienPanel(RiwayatPasienService service, PasienService pasien, DokterService dokter) {
        super("Riwayat Pasien", "Kelola riwayat pemeriksaan pasien", "Riwayat", "Cari riwayat...",
                List.of(Field.text("Pasien"), Field.text("Dokter"), Field.text("Diagnosis"),
                        Field.area("Catatan"), Field.number("Tinggi (cm)").optional(), Field.number("Berat (kg)").optional()),
                new double[] { 1.5, 1.1, 1.1, 1.1, 1.1, 1.5 }, -1, null, -1, service, pasien::options, dokter::options);
        setOnOpenDetails(this::showDetails);
    }

    @Override
    protected List<Field> editFields(List<Field> fields, String[] row) {
        if (row[1].isEmpty()) {
            // Dokter pada riwayat lama mungkin sudah dihapus.
            fields.set(1, fields.get(1).optional());
        }
        return fields;
    }

    private void showDetails(String[] row) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Detail Riwayat Pasien",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        RoundedPanel card = new RoundedPanel(12, Color.WHITE, Theme.CARD_BORDER);
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 16, 22));
        card.add(Theme.label("Detail Riwayat Pasien", Font.BOLD, 20, Theme.TITLE), BorderLayout.NORTH);

        JTextArea details = new JTextArea(String.join("\n\n",
                detail("Pasien", row[0]),
                detail("Dokter", row[1]),
                detail("Diagnosis", row[2]),
                detail("Catatan", row[3]),
                detail("Tinggi (cm)", row[4]),
                detail("Berat (kg)", row[5])));
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(Theme.font(Font.PLAIN, 14));
        details.setForeground(Theme.TEXT);
        details.setBackground(Color.WHITE);
        details.setCaretPosition(0);
        details.getAccessibleContext().setAccessibleName("Isi lengkap riwayat pasien");

        JScrollPane scroll = new JScrollPane(details);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(520, 375));
        card.add(scroll, BorderLayout.CENTER);

        JButton close = Ui.primaryButton("Tutup");
        close.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(close);
        card.add(footer, BorderLayout.SOUTH);
        dialog.setContentPane(card);
        dialog.getRootPane().setDefaultButton(close);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private static String detail(String label, String value) {
        return label + "\n" + (value.isBlank() ? "Tidak diisi" : value);
    }

    @Override
    protected RiwayatPasien fromForm(Integer id, String[] values) {
        return new RiwayatPasien(id,
                reference(values[0], Pasien::reference),
                values[1].isBlank() ? null : reference(values[1], Dokter::reference),
                optional(values[2]),
                optional(values[3]),
                decimal(values[4]),
                decimal(values[5]));
    }

    @Override
    protected String[] toRow(RiwayatPasien model) {
        return new String[] {
                label(model.getPasien()),
                label(model.getDokter()),
                text(model.getDiagnosis()),
                text(model.getCatatan()),
                text(model.getTinggiBadan()),
                text(model.getBeratBadan()),
                text(model.getId())
        };
    }

    private static BigDecimal decimal(String value) {
        if (value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Tinggi dan berat badan harus berupa angka.");
        }
    }
}
