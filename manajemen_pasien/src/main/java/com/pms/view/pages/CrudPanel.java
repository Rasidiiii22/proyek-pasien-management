package com.pms.view.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.pms.view.components.DataTable;
import com.pms.view.components.FormDialog;
import com.pms.view.components.FormDialog.Field;
import com.pms.view.components.RoundedPanel;
import com.pms.view.components.Theme;
import com.pms.view.components.Ui;

/**
 * Kerangka halaman "daftar data + tambah/ubah/hapus" yang dipakai bersama oleh
 * DokterPanel, RiwayatPasienPanel, JadwalPanel, dan SifDokterPanel.
 *
 * Isi halaman (judul kolom, isian form) ditentukan oleh daftar Field dari kelas turunan.
 * Data disimpan sementara di memori. Untuk menyambungkan ke database, override tiga
 * method onTambah / onUbah / onHapus di kelas turunan, dan panggil setData() untuk
 * mengisi tabel dari database.
 */
public abstract class CrudPanel extends JPanel {

    private static final Locale ID = new Locale("id", "ID");

    private final String namaData;
    private final List<Field> fields;
    private final List<String[]> data = new ArrayList<>();

    private final DataTable table;
    private final JTextField search;
    private final JComboBox<String> filter; // null kalau halaman tidak punya filter
    private final int filterColumn;
    private JPanel tambahWrap;
    private final JLabel lblJumlah = Theme.label(" ", Font.PLAIN, 12, Theme.TEXT_MUTED);

    /**
     * @param judul         judul besar di kiri atas, misalnya "Manajemen Dokter"
     * @param keterangan    kalimat kecil di bawah judul
     * @param namaData      nama satu data, dipakai di tombol dan judul form ("Dokter" -> "+ Tambah Dokter")
     * @param petunjukCari  tulisan abu-abu di kolom pencarian
     * @param fields        daftar isian; juga menentukan judul kolom tabel
     * @param lebarKolom    lebar relatif tiap kolom tabel (jumlahnya sama dengan fields)
     * @param kolomStatus   nomor kolom yang tampil sebagai label status, atau -1
     * @param opsiFilter    pilihan dropdown filter (elemen pertama = "Semua ..."), atau null
     * @param kolomFilter   nomor kolom yang difilter oleh dropdown
     */
    protected CrudPanel(String judul, String keterangan, String namaData, String petunjukCari,
            List<Field> fields, double[] lebarKolom, int kolomStatus,
            String[] opsiFilter, int kolomFilter) {
        this.namaData = namaData;
        this.fields = fields;
        this.filterColumn = kolomFilter;

        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        // ---- tabel ----
        String[] judulKolom = new String[fields.size()];
        for (int i = 0; i < judulKolom.length; i++) {
            judulKolom[i] = fields.get(i).label;
        }
        table = new DataTable(judulKolom, lebarKolom, kolomStatus, new DataTable.Listener() {
            @Override
            public void onEdit(String[] row) {
                ubahBaris(row);
            }

            @Override
            public void onDelete(String[] row) {
                hapusBaris(row);
            }
        });

        // ---- bagian atas: judul + tombol tambah, lalu pencarian + filter ----
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel title = Theme.label(judul, Font.BOLD, 26, Theme.TITLE);
        JLabel sub = Theme.label(keterangan, Font.PLAIN, 13, Theme.TEXT_MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(title);
        texts.add(Box.createVerticalStrut(4));
        texts.add(sub);
        titleRow.add(texts, BorderLayout.WEST);

        JButton tambah = Ui.primaryButton("+ Tambah " + namaData);
        tambah.addActionListener(e -> tambahBaris());
        tambahWrap = new JPanel(new java.awt.GridBagLayout());
        tambahWrap.setOpaque(false);
        tambahWrap.add(tambah);
        titleRow.add(tambahWrap, BorderLayout.EAST);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(titleRow);
        top.add(Box.createVerticalStrut(16));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        toolbar.setOpaque(false);
        search = Ui.searchField(petunjukCari);
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                segarkan();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                segarkan();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                segarkan();
            }
        });
        toolbar.add(search);
        if (opsiFilter != null) {
            filter = Ui.comboBox(opsiFilter);
            filter.addActionListener(e -> segarkan());
            toolbar.add(Box.createHorizontalStrut(12));
            toolbar.add(filter);
        } else {
            filter = null;
        }
        toolbar.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(toolbar);
        add(top, BorderLayout.NORTH);

        // ---- kartu putih berisi tabel + keterangan jumlah ----
        RoundedPanel card = new RoundedPanel(8, java.awt.Color.WHITE, Theme.CARD_BORDER);
        card.setLayout(new BorderLayout());
        card.add(table, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        footer.add(lblJumlah, BorderLayout.WEST);
        footer.add(Theme.label(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", ID)),
                Font.PLAIN, 12, Theme.TEXT_MUTED), BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------
    // Untuk dipanggil dari luar (service/DAO)
    // ------------------------------------------------------------------

    /** Mengganti seluruh data (misalnya hasil query database) lalu menampilkannya. */
    public void setData(List<String[]> baru) {
        data.clear();
        data.addAll(baru);
        segarkan();
    }

    /**
     * Mode hanya-lihat: tombol "+ Tambah" dan kolom Ubah/Hapus disembunyikan.
     * Pencarian dan filter tetap bisa dipakai.
     */
    public void setReadOnly(boolean value) {
        tambahWrap.setVisible(!value);
        table.setReadOnly(value);
    }

    public List<String[]> getData() {
        return Collections.unmodifiableList(data);
    }

    // ------------------------------------------------------------------
    // Titik sambung ke database. Isi di kelas turunan.
    // ------------------------------------------------------------------

    /** Dipanggil setelah pengguna menyimpan data baru. TODO: simpan ke database lewat service. */
    protected void onTambah(String[] baru) {
    }

    /** Dipanggil setelah pengguna menyimpan perubahan. TODO: update database lewat service. */
    protected void onUbah(String[] lama, String[] baru) {
    }

    /** Dipanggil setelah pengguna mengonfirmasi hapus. TODO: hapus dari database lewat service. */
    protected void onHapus(String[] row) {
    }

    /** Pemeriksaan tambahan sebelum data disimpan. Kembalikan pesan salah, atau null kalau benar. */
    protected String validasi(String[] row) {
        return null;
    }

    // ------------------------------------------------------------------
    // Tambah, ubah, hapus
    // ------------------------------------------------------------------

    private void tambahBaris() {
        String[] baru = FormDialog.show(this, "Tambah " + namaData, fields, null, this::validasi);
        if (baru != null) {
            data.add(baru);
            onTambah(baru);
            segarkan();
        }
    }

    private void ubahBaris(String[] lama) {
        String[] baru = FormDialog.show(this, "Ubah " + namaData, fields, lama, this::validasi);
        if (baru != null) {
            int index = cariIndex(lama);
            if (index >= 0) {
                data.set(index, baru);
            }
            onUbah(lama, baru);
            segarkan();
        }
    }

    private void hapusBaris(String[] row) {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data \"" + row[0] + "\"?", "Hapus " + namaData,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            data.remove(cariIndex(row));
            onHapus(row);
            segarkan();
        }
    }

    /** Mencari baris yang sama persis (objek yang sama), bukan sekadar isi yang mirip. */
    private int cariIndex(String[] row) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i) == row) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // Pencarian + filter
    // ------------------------------------------------------------------

    private void segarkan() {
        String kata = search.getText().trim().toLowerCase(ID);
        String pilihan = null;
        if (filter != null && filter.getSelectedIndex() > 0) {
            pilihan = (String) filter.getSelectedItem();
        }

        List<String[]> tampil = new ArrayList<>();
        for (String[] row : data) {
            if (pilihan != null && !pilihan.equals(row[filterColumn])) {
                continue;
            }
            if (!kata.isEmpty() && !String.join(" ", row).toLowerCase(ID).contains(kata)) {
                continue;
            }
            tampil.add(row);
        }
        table.setRows(tampil);
        lblJumlah.setText("Menampilkan " + tampil.size() + " dari " + data.size() + " data");
    }
}