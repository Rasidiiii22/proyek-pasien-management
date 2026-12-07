package com.pms.view.pages;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.pms.view.components.RoundedPanel;
import com.pms.view.components.Theme;
import com.pms.view.components.Ui;

/**
 * Kerangka halaman profil: daftar nama di kiri, rincian orang yang dipilih di kanan.
 * Dipakai oleh ProfilPasienPanel dan ProfilDokterPanel.
 *
 * Satu baris data adalah String[]; elemen ke-0 selalu nama. Kolom lain diambil
 * berdasarkan nomornya (lihat parameter konstruktor).
 */
public class ProfilPanel extends JPanel {

    private static final Locale ID = new Locale("id", "ID");

    private final String[] namaKolom;
    private final int kolomSub;
    private final int[] kolomInfo;
    private final int[] kolomRingkasan;
    private final String judulRingkasan;
    private final String teksAksi;
    private final String tujuanAksi;
    private final Consumer<String> onNavigate;

    private final List<String[]> data = new ArrayList<>();
    private final JPanel listBody = new JPanel();
    private JTextField searchRef; // kolom pencarian (dibuat di buildListCard)
    private final RoundedPanel detailCard = card();
    private final List<ItemRow> items = new ArrayList<>();
    private String[] terpilih;

    /**
     * @param namaKolom      nama setiap kolom data (dipakai sebagai label)
     * @param kolomSub       nomor kolom yang jadi tulisan kecil di bawah nama
     * @param kolomInfo      nomor kolom yang ditampilkan di bagian "Informasi"
     * @param judulRingkasan judul bagian kartu-kartu kecil di bawah informasi
     * @param kolomRingkasan nomor kolom yang ditampilkan sebagai kartu kecil
     * @param teksAksi       tulisan tombol di bawah (mis. "Lihat Riwayat Medis")
     * @param tujuanAksi     key halaman tujuan tombol (lihat konstanta di Sidebar)
     * @param onNavigate     fungsi untuk pindah halaman
     */
    public ProfilPanel(String judul, String keterangan, String petunjukCari,
            String[] namaKolom, int kolomSub, int[] kolomInfo,
            String judulRingkasan, int[] kolomRingkasan,
            String teksAksi, String tujuanAksi, Consumer<String> onNavigate) {
        this.namaKolom = namaKolom;
        this.kolomSub = kolomSub;
        this.kolomInfo = kolomInfo;
        this.judulRingkasan = judulRingkasan;
        this.kolomRingkasan = kolomRingkasan;
        this.teksAksi = teksAksi;
        this.tujuanAksi = tujuanAksi;
        this.onNavigate = onNavigate;

        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        // ---- judul ----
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
        add(texts, BorderLayout.NORTH);

        // ---- kiri: daftar, kanan: rincian ----
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0;
        c.weightx = 1;
        row.add(buildListCard(petunjukCari), c);
        c.gridx = 1;
        c.weightx = 2.2;
        c.insets = new Insets(0, 16, 0, 0);
        row.add(detailCard, c);
        add(row, BorderLayout.CENTER);

        tampilkanRincian(null);
    }

    // ------------------------------------------------------------------
    // Untuk dipanggil dari luar
    // ------------------------------------------------------------------

    /** Mengganti seluruh data lalu memilih orang pertama. */
    public void setData(List<String[]> baru) {
        data.clear();
        data.addAll(baru);
        terpilih = data.isEmpty() ? null : data.get(0);
        segarkanDaftar();
        tampilkanRincian(terpilih);
    }

    // ------------------------------------------------------------------
    // Kartu daftar (kiri)
    // ------------------------------------------------------------------

    private RoundedPanel buildListCard(String petunjukCari) {
        RoundedPanel card = card();

        searchRef = Ui.searchField(petunjukCari);
        searchRef.setPreferredSize(new Dimension(100, 38));
        searchRef.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                segarkanDaftar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                segarkanDaftar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                segarkanDaftar();
            }
        });
        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setOpaque(false);
        searchWrap.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));
        searchWrap.add(searchRef, BorderLayout.CENTER);
        card.add(searchWrap, BorderLayout.NORTH);

        listBody.setOpaque(false);
        listBody.setLayout(new BoxLayout(listBody, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        holder.add(listBody, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void segarkanDaftar() {
        String kata = searchRef == null ? "" : searchRef.getText().trim().toLowerCase(ID);
        listBody.removeAll();
        items.clear();
        for (String[] row : data) {
            if (!kata.isEmpty() && !String.join(" ", row).toLowerCase(ID).contains(kata)) {
                continue;
            }
            ItemRow item = new ItemRow(row);
            items.add(item);
            listBody.add(item);
            listBody.add(Box.createVerticalStrut(4));
        }
        tandaiTerpilih();
        listBody.revalidate();
        listBody.repaint();
    }

    private void tandaiTerpilih() {
        for (ItemRow item : items) {
            item.tandai(item.row == terpilih);
        }
    }

    private void pilih(String[] row) {
        terpilih = row;
        tandaiTerpilih();
        tampilkanRincian(row);
    }

    /** Satu baris di daftar kiri: avatar + nama + tulisan kecil. Bisa diklik. */
    private class ItemRow extends RoundedPanel {
        final String[] row;

        ItemRow(String[] row) {
            super(10, null, null, 0);
            this.row = row;
            setLayout(new BorderLayout(12, 0));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            add(new Ui.Avatar(row[0], 38), BorderLayout.WEST);
            JPanel teks = new JPanel();
            teks.setOpaque(false);
            teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
            JLabel nama = Theme.label(row[0], Font.BOLD, 13, Theme.TEXT);
            JLabel kecil = Theme.label(row[kolomSub], Font.PLAIN, 12, Theme.TEXT_MUTED);
            nama.setAlignmentX(Component.LEFT_ALIGNMENT);
            kecil.setAlignmentX(Component.LEFT_ALIGNMENT);
            teks.add(Box.createVerticalGlue());
            teks.add(nama);
            teks.add(kecil);
            teks.add(Box.createVerticalGlue());
            add(teks, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    pilih(row);
                }
            });
        }

        void tandai(boolean aktif) {
            setStyle(aktif ? Theme.PRIMARY_SOFT : null, aktif ? Theme.PRIMARY : null, aktif ? 1f : 0f);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(1, 60);
        }
    }

    // ------------------------------------------------------------------
    // Kartu rincian (kanan)
    // ------------------------------------------------------------------

    private void tampilkanRincian(String[] row) {
        detailCard.removeAll();
        detailCard.setLayout(new BorderLayout());

        if (row == null) {
            JPanel kosong = new JPanel(new GridBagLayout());
            kosong.setOpaque(false);
            kosong.add(Theme.label("Pilih data dari daftar di sebelah kiri", Font.PLAIN, 14, Theme.TEXT_MUTED));
            detailCard.add(kosong, BorderLayout.CENTER);
        } else {
            JPanel isi = new JPanel();
            isi.setOpaque(false);
            isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
            isi.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

            isi.add(kiri(buildHeader(row)));
            isi.add(Box.createVerticalStrut(24));
            isi.add(kiri(Theme.label("Informasi", Font.BOLD, 15, Theme.TEXT)));
            isi.add(Box.createVerticalStrut(12));
            isi.add(kiri(buildInfoGrid(row)));
            isi.add(Box.createVerticalStrut(26));
            isi.add(kiri(Theme.label(judulRingkasan, Font.BOLD, 15, Theme.TEXT)));
            isi.add(Box.createVerticalStrut(12));
            isi.add(kiri(buildRingkasan(row)));

            JPanel holder = new JPanel(new BorderLayout());
            holder.setOpaque(false);
            holder.add(isi, BorderLayout.NORTH);
            detailCard.add(holder, BorderLayout.CENTER);

            JButton aksi = Ui.primaryButton(teksAksi);
            aksi.addActionListener(e -> onNavigate.accept(tujuanAksi));
            JPanel bawah = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
            bawah.setOpaque(false);
            bawah.setBorder(BorderFactory.createEmptyBorder(0, 28, 24, 28));
            bawah.add(aksi);
            detailCard.add(bawah, BorderLayout.SOUTH);
        }
        detailCard.revalidate();
        detailCard.repaint();
    }

    private JPanel buildHeader(String[] row) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(new Ui.Avatar(row[0], 64), BorderLayout.WEST);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel nama = Theme.label(row[0], Font.BOLD, 22, Theme.TEXT);
        JLabel kecil = Theme.label(row[kolomSub], Font.PLAIN, 13, Theme.TEXT_MUTED);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);
        kecil.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(Box.createVerticalGlue());
        teks.add(nama);
        teks.add(Box.createVerticalStrut(2));
        teks.add(kecil);
        teks.add(Box.createVerticalGlue());
        header.add(teks, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildInfoGrid(String[] row) {
        JPanel grid = new JPanel(new GridLayout(0, 2, 28, 16));
        grid.setOpaque(false);
        for (int index : kolomInfo) {
            JPanel sel = new JPanel();
            sel.setOpaque(false);
            sel.setLayout(new BoxLayout(sel, BoxLayout.Y_AXIS));
            JLabel label = Theme.label(namaKolom[index], Font.PLAIN, 11, Theme.TEXT_MUTED);
            JLabel nilai = Theme.label(row[index], Font.PLAIN, 14, Theme.TEXT);
            nilai.setToolTipText(row[index]);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
            sel.add(label);
            sel.add(Box.createVerticalStrut(3));
            sel.add(nilai);
            grid.add(sel);
        }
        return grid;
    }

    private JPanel buildRingkasan(String[] row) {
        JPanel kartu = new JPanel(new GridLayout(1, kolomRingkasan.length, 12, 0));
        kartu.setOpaque(false);
        for (int index : kolomRingkasan) {
            RoundedPanel mini = new RoundedPanel(10, Theme.PRIMARY_SOFT, Theme.CARD_BORDER);
            mini.setLayout(new BoxLayout(mini, BoxLayout.Y_AXIS));
            mini.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
            JLabel label = Theme.label(namaKolom[index], Font.PLAIN, 11, Theme.TEXT_MUTED);
            JLabel nilai = Theme.label(row[index], Font.BOLD, 17, Theme.TITLE);
            nilai.setToolTipText(row[index]);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            nilai.setAlignmentX(Component.LEFT_ALIGNMENT);
            mini.add(label);
            mini.add(Box.createVerticalStrut(6));
            mini.add(nilai);
            kartu.add(mini);
        }
        return kartu;
    }

    private static JPanel kiri(Component c) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(c, BorderLayout.CENTER);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, wrap.getPreferredSize().height));
        return wrap;
    }

    /** Kartu putih yang lebarnya ditentukan bobot (weightx), bukan isinya. */
    private static RoundedPanel card() {
        RoundedPanel card = new RoundedPanel(8, Color.WHITE, Theme.CARD_BORDER) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1, 1);
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(1, 1);
            }
        };
        card.setLayout(new BorderLayout());
        return card;
    }
}
