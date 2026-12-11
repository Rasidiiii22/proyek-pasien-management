package com.pms.view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 * Tabel data sederhana yang digambar dari JPanel dan JLabel.
 * Kolom "No." di kiri dan kolom "Aksi" (Ubah/Hapus) di kanan ditambahkan otomatis.
 * Isi tabel diganti lewat setRows().
 */
public class DataTable extends JPanel {

    /** Dipanggil saat tombol Ubah atau Hapus pada sebuah baris diklik. */
    public interface Listener {
        void onEdit(String[] row);

        void onDelete(String[] row);
    }

    private static final double LEBAR_NO = 0.05;
    private static final double LEBAR_AKSI = 0.14;
    private static final int TINGGI_BARIS = 48;

    private final String[] columns;
    private final double[] weights;
    private final int statusColumn;
    private final Listener listener;
    private Consumer<String[]> onOpenDetails;
    private final ScrollBody body = new ScrollBody();
    private boolean readOnly;
    private JPanel header;
    private List<String[]> rowsTerakhir = new java.util.ArrayList<>();

    /**
     * @param columns      judul kolom data (tanpa "No." dan "Aksi")
     * @param weights      lebar relatif tiap kolom, jumlahnya sama dengan columns
     * @param statusColumn nomor kolom yang ditampilkan sebagai Badge, atau -1 kalau tidak ada
     * @param listener     penerima klik Ubah/Hapus; kalau null kolom "Aksi" tidak muncul
     */
    public DataTable(String[] columns, double[] weights, int statusColumn, Listener listener) {
        this.columns = columns;
        this.weights = weights;
        this.statusColumn = statusColumn;
        this.listener = listener;

        setOpaque(false);
        setLayout(new BorderLayout());

        header = buildHeader();
        add(header, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    /** Mengganti seluruh isi tabel. Setiap elemen list = satu baris, urutan kolom sesuai columns. */
    public void setRows(List<String[]> rows) {
        rowsTerakhir = new java.util.ArrayList<>(rows);
        body.removeAll();
        if (rows.isEmpty()) {
            JLabel kosong = Theme.label("Belum ada data", Font.PLAIN, 13, Theme.TEXT_MUTED);
            kosong.setHorizontalAlignment(SwingConstants.CENTER);
            kosong.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));
            body.add(kosong);
        }
        for (int i = 0; i < rows.size(); i++) {
            body.add(buildRow(i + 1, rows.get(i)));
        }
        body.revalidate();
        body.repaint();
    }

    /** Kalau true, kolom "Aksi" (Ubah/Hapus) disembunyikan: tabel hanya bisa dilihat. */
    public void setReadOnly(boolean value) {
        if (readOnly == value) {
            return;
        }
        readOnly = value;
        remove(header);
        header = buildHeader();
        add(header, BorderLayout.NORTH);
        setRows(rowsTerakhir);
        revalidate();
        repaint();
    }

    public void setOnOpenDetails(Consumer<String[]> action) {
        onOpenDetails = action;
        setRows(rowsTerakhir);
    }

    private boolean punyaAksi() {
        return listener != null && !readOnly;
    }

    // ------------------------------------------------------------------

    private JPanel buildHeader() {
        int jumlah = columns.length + 1 + (punyaAksi() ? 1 : 0);
        Component[] cells = new Component[jumlah];
        cells[0] = Theme.label("No.", Font.BOLD, 11, Theme.TEXT_LABEL);
        for (int i = 0; i < columns.length; i++) {
            cells[i + 1] = Theme.label(columns[i], Font.BOLD, 11, Theme.TEXT_LABEL);
        }
        if (punyaAksi()) {
            cells[jumlah - 1] = Theme.label("Aksi", Font.BOLD, 11, Theme.TEXT_LABEL);
        }
        return row(cells, Theme.TABLE_HEADER, 40);
    }

    private JPanel buildRow(int no, String[] data) {
        int jumlah = columns.length + 1 + (punyaAksi() ? 1 : 0);
        Component[] cells = new Component[jumlah];
        cells[0] = Theme.label(String.valueOf(no), Font.PLAIN, 13, Theme.TEXT_LABEL);

        for (int i = 0; i < columns.length; i++) {
            String nilai = data[i];
            if (i == 0 && onOpenDetails != null) {
                javax.swing.JButton details = Ui.linkButton(nilai, Theme.PRIMARY);
                details.setHorizontalAlignment(SwingConstants.LEFT);
                details.setFocusPainted(true);
                details.setToolTipText("Lihat detail riwayat pasien");
                details.getAccessibleContext().setAccessibleName("Lihat detail " + nilai);
                details.addActionListener(e -> onOpenDetails.accept(data));
                cells[i + 1] = details;
            } else if (i == statusColumn) {
                cells[i + 1] = new Ui.Badge(nilai);
            } else {
                // Kolom pertama dicetak tebal sebagai "judul" baris
                JLabel label = Theme.label(nilai, i == 0 ? Font.BOLD : Font.PLAIN, 13,
                        i == 0 ? Theme.TEXT : Theme.TEXT_LABEL);
                label.setToolTipText(nilai.isEmpty() ? null : nilai);
                cells[i + 1] = label;
            }
        }

        if (punyaAksi()) {
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            aksi.setOpaque(false);
            javax.swing.JButton ubah = Ui.linkButton("Ubah", Theme.PRIMARY);
            javax.swing.JButton hapus = Ui.linkButton("Hapus", Theme.ERROR);
            ubah.addActionListener(e -> listener.onEdit(data));
            hapus.addActionListener(e -> listener.onDelete(data));
            aksi.add(ubah);
            aksi.add(hapus);
            cells[jumlah - 1] = aksi;
        }
        return row(cells, null, TINGGI_BARIS);
    }

    /** Lebar kolom: No., kolom data (sesuai weights), lalu Aksi. */
    private double bobot(int index) {
        if (index == 0) {
            return LEBAR_NO;
        }
        if (index <= weights.length) {
            return weights[index - 1];
        }
        return LEBAR_AKSI;
    }

    private JPanel row(Component[] cells, Color background, int height) {
        JPanel row = new JPanel(new GridBagLayout());
        if (background != null) {
            row.setOpaque(true);
            row.setBackground(background);
        } else {
            row.setOpaque(false);
        }
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.ROW_LINE),
                BorderFactory.createEmptyBorder(0, 20, 0, 20)));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        for (int i = 0; i < cells.length; i++) {
            c.gridx = i;
            c.weightx = bobot(i);
            row.add(new Cell(cells[i]), c);
        }
        row.setPreferredSize(new Dimension(0, height));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return row;
    }

    /** Pembungkus sel: lebarnya diatur bobot kolom, bukan panjang isinya. */
    private static class Cell extends JPanel {
        Cell(Component content) {
            super(new GridBagLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14)); // jarak antar kolom
            GridBagConstraints c = new GridBagConstraints();
            c.anchor = GridBagConstraints.WEST;
            c.weightx = 1;
            c.fill = (content instanceof JLabel) ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
            add(content, c);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(0, super.getPreferredSize().height);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(0, super.getMinimumSize().height);
        }
    }

    /** Daftar baris yang mengikuti lebar jendela dan bisa di-scroll ke bawah. */
    private static class ScrollBody extends JPanel implements Scrollable {
        ScrollBody() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int orientation, int direction) {
            return 100;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
