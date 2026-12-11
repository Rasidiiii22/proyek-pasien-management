package com.pms.view.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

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

import com.pms.model.Entity;
import com.pms.model.person;
import com.pms.service.BaseCrudService;
import com.pms.view.DatabaseTask;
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
 * Isi halaman ditentukan oleh daftar Field dari kelas turunan.
 */
public abstract class CrudPanel<T extends Entity> extends JPanel {

    private static final Locale ID = new Locale("id", "ID");

    private final String namaData;
    private final List<Field> fields;
    private final BaseCrudService<T, ?> service;

    @FunctionalInterface
    protected interface Options {
        String[] load() throws java.sql.SQLException;
    }

    private final Options[] references;
    private final List<String[]> data = new ArrayList<>();

    private final DataTable table;
    private final JTextField search;
    private final JComboBox<String> filter; // null kalau halaman tidak punya filter
    private final int filterColumn;
    private JPanel tambahWrap;
    private boolean busy;
    private boolean loaded;
    private List<Field> formFields;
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
            String[] opsiFilter, int kolomFilter,
            BaseCrudService<T, ?> service, Options... references) {
        this.namaData = namaData;
        this.fields = fields;
        this.formFields = fields;
        this.service = service;
        this.references = references;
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
        updateActions();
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

    protected final void setOnOpenDetails(Consumer<String[]> action) {
        table.setOnOpenDetails(action);
    }

    public void reload() {
        if (busy) {
            return;
        }
        busy = true;
        loaded = false;
        updateActions();
        lblJumlah.setText("Memuat data...");
        DatabaseTask.run(this, () -> {
            List<Field> inputs = new ArrayList<>(fields);
            if (service.canWrite()) {
                for (int index = 0; index < references.length; index++) {
                    String[] options = references[index].load();
                    String[] choices = new String[options.length + 1];
                    choices[0] = "";
                    System.arraycopy(options, 0, choices, 1, options.length);
                    inputs.set(index, Field.combo(fields.get(index).label, choices));
                }
            }
            List<String[]> rows = new ArrayList<>();
            for (T model : service.list()) {
                rows.add(toRow(model));
            }
            return new LoadedPage(rows, inputs);
        }, page -> {
            formFields = page.fields;
            setData(page.rows);
            loaded = true;
        }, () -> {
            busy = false;
            updateActions();
            if (!loaded) {
                lblJumlah.setText("Gagal memuat data. Pilih kembali menu ini untuk mencoba lagi.");
            }
        });
    }

    private void updateActions() {
        setReadOnly(busy || !loaded || !service.canWrite());
    }

    // ------------------------------------------------------------------
    // Tambah, ubah, hapus
    // ------------------------------------------------------------------

    private void tambahBaris() {
        edit(null);
    }

    private void ubahBaris(String[] lama) {
        edit(lama);
    }

    private void edit(String[] oldRow) {
        if (busy || !loaded || !service.canWrite()) {
            return;
        }
        boolean adding = oldRow == null;
        List<Field> inputs = adding ? formFields : editFields(new ArrayList<>(formFields), oldRow);
        String[] values = FormDialog.show(this, (adding ? "Tambah " : "Ubah ") + namaData,
                inputs, adding ? null : Arrays.copyOf(oldRow, fields.size()), null);
        if (values != null) {
            write(() -> {
                T model = fromForm(adding ? null : rowId(oldRow), values);
                service.save(model);
                return null;
            });
        }
    }

    private void hapusBaris(String[] row) {
        if (busy || !loaded || !service.canWrite()) {
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data \"" + row[0] + "\"?", "Hapus " + namaData,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan == JOptionPane.YES_OPTION) {
            write(() -> {
                service.delete(rowId(row));
                return null;
            });
        }
    }

    protected abstract T fromForm(Integer id, String[] values);

    protected abstract String[] toRow(T model);

    protected static String text(Object value) {
        return value == null ? "" : value.toString();
    }

    protected static String optional(String value) {
        return value.isBlank() ? null : value;
    }

    protected static String label(person value) {
        return value == null ? "" : value.getId() + " | " + value.getNama();
    }

    protected static <P extends person> P reference(String value,
            java.util.function.BiFunction<Integer, String, P> factory) {
        int separator = value.indexOf(" | ");
        if (separator > 0) {
            try {
                return factory.apply(Integer.valueOf(value.substring(0, separator)), value.substring(separator + 3));
            } catch (NumberFormatException ignored) {
                // Tampilkan pesan yang sama untuk ID yang tidak valid.
            }
        }
        throw new IllegalArgumentException("Pilih dokter atau pasien dari daftar.");
    }

    private int rowId(String[] row) {
        return Integer.parseInt(row[fields.size()]);
    }

    private void write(Callable<Void> operation) {
        busy = true;
        updateActions();
        DatabaseTask.run(this, operation, ignored -> { }, () -> {
            busy = false;
            if (isDisplayable()) {
                reload();
            }
        });
    }

    private static final class LoadedPage {
        private final List<String[]> rows;
        private final List<Field> fields;

        private LoadedPage(List<String[]> rows, List<Field> fields) {
            this.rows = rows;
            this.fields = fields;
        }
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
            if (!kata.isEmpty() && !String.join(" ", Arrays.copyOf(row, fields.size())).toLowerCase(ID).contains(kata)) {
                continue;
            }
            tampil.add(row);
        }
        table.setRows(tampil);
        lblJumlah.setText("Menampilkan " + tampil.size() + " dari " + data.size() + " data");
    }

    protected List<Field> editFields(List<Field> fields, String[] row) {
        return fields;
    }
}
