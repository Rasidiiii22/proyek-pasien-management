package com.pms.view.pages;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.pms.view.components.Icons;
import com.pms.view.components.Icons.Kind;
import com.pms.view.components.RoundedPanel;
import com.pms.view.components.Sidebar;
import com.pms.view.components.Theme;

/**
 * Halaman Dashboard. Tampilan mengikuti desain "02 - Dashboard".
 *
 * Data di halaman ini sekarang masih contoh (lihat muatDataContoh()).
 * Untuk memakai data asli, panggil tiga method publik di bawah dari service/DAO:
 * setStatistik(), setJadwalHariIni(), dan setDokterBertugas().
 */
public class DashboardPanel extends JPanel {

    private static final Locale ID = new Locale("id", "ID");

    // Lebar relatif tiap kolom tabel jadwal
    private static final String[] JUDUL_KOLOM = { "No.", "Nama Pasien", "Nama Dokter", "Waktu", "Jenis Pemeriksaan",
            "Status" };
    private static final double[] LEBAR_KOLOM = { 0.05, 0.21, 0.21, 0.09, 0.26, 0.18 };

    private final Consumer<String> onNavigate;

    private final JLabel lblTotalPasien = angka();
    private final JLabel lblTotalDokter = angka();
    private final JLabel lblJadwal = angka();
    private final JLabel lblDokterBertugas = angka();

    private final JLabel lblJadwalSubtitle = Theme.label(" ", Font.PLAIN, 11, Theme.TEXT_MUTED);
    private final JLabel lblJadwalFooter = Theme.label(" ", Font.PLAIN, 11, Theme.TEXT_MUTED);
    private final JPanel jadwalBody = verticalList();

    private final JLabel lblDokterFooter = Theme.label(" ", Font.PLAIN, 11, Theme.TEXT_MUTED);
    private final JPanel dokterBody = verticalList();

    /**
     * @param onNavigate dipanggil dengan key halaman (lihat konstanta di Sidebar)
     *                   saat tombol "Lihat semua" diklik
     */
    public DashboardPanel(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;

        setLayout(new BorderLayout(0, 22));
        setBackground(Theme.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        add(buildTopBar(), BorderLayout.NORTH);

        JPanel column = new JPanel(new BorderLayout(0, 18));
        column.setOpaque(false);
        column.add(buildStatRow(), BorderLayout.NORTH);

        JPanel lowerHolder = new JPanel(new BorderLayout());
        lowerHolder.setOpaque(false);
        lowerHolder.add(buildLowerRow(), BorderLayout.NORTH);
        column.add(lowerHolder, BorderLayout.CENTER);
        add(column, BorderLayout.CENTER);

        muatDataContoh();
    }

    // ------------------------------------------------------------------
    // Method untuk mengisi data (dipanggil dari service/DAO)
    // ------------------------------------------------------------------

    public void setStatistik(int totalPasien, int totalDokter, int jadwalPemeriksaan, int dokterBertugas) {
        NumberFormat format = NumberFormat.getInstance(ID);
        lblTotalPasien.setText(format.format(totalPasien));
        lblTotalDokter.setText(format.format(totalDokter));
        lblJadwal.setText(format.format(jadwalPemeriksaan));
        lblDokterBertugas.setText(format.format(dokterBertugas));
    }

    /**
     * @param rows  tiap baris: {namaPasien, namaDokter, waktu, jenisPemeriksaan, status}
     *              status: "Selesai", "Berlangsung", atau "Menunggu"
     * @param total jumlah seluruh pemeriksaan hari ini (untuk teks "5 dari 48")
     */
    public void setJadwalHariIni(List<String[]> rows, int total) {
        jadwalBody.removeAll();
        for (int i = 0; i < rows.size(); i++) {
            jadwalBody.add(buildJadwalRow(i + 1, rows.get(i)));
        }
        lblJadwalSubtitle.setText(rows.size() + " dari " + total + " pemeriksaan hari ini");
        lblJadwalFooter.setText("Menampilkan " + rows.size() + " dari " + total + " pemeriksaan");
        jadwalBody.revalidate();
        jadwalBody.repaint();
    }

    /**
     * @param rows  tiap baris: {namaDokter, spesialisasi, jamTugas}
     * @param total jumlah seluruh dokter yang sedang bertugas
     */
    public void setDokterBertugas(List<String[]> rows, int total) {
        dokterBody.removeAll();
        for (String[] dokter : rows) {
            dokterBody.add(buildDokterRow(dokter));
        }
        lblDokterFooter.setText(total + " dokter sedang bertugas");
        dokterBody.revalidate();
        dokterBody.repaint();
    }

    /** Data contoh sesuai desain. TODO: ganti dengan data dari JadwalService, DokterService, dan SifDokterService. */
    private void muatDataContoh() {
        setStatistik(1250, 35, 48, 12);

        List<String[]> jadwal = new ArrayList<>();
        jadwal.add(new String[] { "Andi Pratama", "dr. Maya Putri", "08.00", "Konsultasi Umum", "Selesai" });
        jadwal.add(new String[] { "Siti Rahmawati", "dr. Budi Santoso", "08.30", "Pemeriksaan Jantung", "Berlangsung" });
        jadwal.add(new String[] { "Muhammad Rizki", "dr. Maya Putri", "09.00", "Kontrol Rutin", "Menunggu" });
        jadwal.add(new String[] { "Dewi Lestari", "dr. Rina Wulandari", "09.30", "Konsultasi Anak", "Menunggu" });
        jadwal.add(new String[] { "Ahmad Fauzi", "dr. Aditya Wijaya", "10.00", "Pemeriksaan Saraf", "Menunggu" });
        setJadwalHariIni(jadwal, 48);

        List<String[]> dokter = new ArrayList<>();
        dokter.add(new String[] { "dr. Maya Putri", "Dokter Umum", "07.00–14.00 WITA" });
        dokter.add(new String[] { "dr. Budi Santoso", "Spesialis Jantung", "07.00–14.00 WITA" });
        dokter.add(new String[] { "dr. Rina Wulandari", "Spesialis Anak", "07.00–14.00 WITA" });
        dokter.add(new String[] { "dr. Aditya Wijaya", "Spesialis Saraf", "07.00–14.00 WITA" });
        setDokterBertugas(dokter, 12);
    }

    // ------------------------------------------------------------------
    // Bagian atas: judul + tanggal
    // ------------------------------------------------------------------

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(Theme.label("Dashboard", Font.BOLD, 26, Theme.TITLE), BorderLayout.WEST);

        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID));
        JLabel date = Theme.label(tanggal, Font.PLAIN, 13, Theme.TITLE);
        date.setIcon(Icons.icon(Kind.CALENDAR, 18, Theme.TITLE));
        date.setIconTextGap(8);
        bar.add(date, BorderLayout.EAST);
        return bar;
    }

    // ------------------------------------------------------------------
    // Empat kartu statistik
    // ------------------------------------------------------------------

    private JPanel buildStatRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(100, 120));
        row.add(statCard("Total Pasien", lblTotalPasien));
        row.add(statCard("Total Dokter", lblTotalDokter));
        row.add(statCard("Jadwal Pemeriksaan", lblJadwal));
        row.add(statCard("Dokter Sedang Bertugas", lblDokterBertugas));
        return row;
    }

    private JPanel statCard(String title, JLabel value) {
        RoundedPanel card = new RoundedPanel(8, Color.WHITE, Theme.CARD_BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(22, 20, 14, 20));

        JLabel label = Theme.label(title, Font.PLAIN, 13, Theme.TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(label);
        card.add(javax.swing.Box.createVerticalStrut(8));
        card.add(value);
        return card;
    }

    private static JLabel angka() {
        return Theme.label("0", Font.BOLD, 32, Theme.TEXT);
    }

    // ------------------------------------------------------------------
    // Baris bawah: tabel jadwal (kiri) + dokter bertugas (kanan)
    // ------------------------------------------------------------------

    private JPanel buildLowerRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 0;

        c.gridx = 0;
        c.weightx = 2.1;
        row.add(buildJadwalCard(), c);

        c.gridx = 1;
        c.weightx = 1;
        c.insets = new java.awt.Insets(0, 16, 0, 0);
        row.add(buildDokterCard(), c);
        return row;
    }

    /** Kartu putih dengan lebar ditentukan oleh bobot (weightx) saja, bukan isinya. */
    private static RoundedPanel card() {
        RoundedPanel card = new RoundedPanel(8, Color.WHITE, Theme.CARD_BORDER) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1, super.getPreferredSize().height);
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(1, 1);
            }
        };
        card.setLayout(new BorderLayout());
        return card;
    }

    private JPanel buildJadwalCard() {
        RoundedPanel card = card();

        JButton lihatSemua = new PillButton("Lihat semua", true);
        lihatSemua.addActionListener(e -> onNavigate.accept(Sidebar.JADWAL));
        card.add(cardHeader("Jadwal Pemeriksaan Hari Ini", lblJadwalSubtitle, lihatSemua), BorderLayout.NORTH);

        // Baris judul kolom + isi tabel
        JPanel table = new JPanel(new BorderLayout());
        table.setOpaque(false);
        Component[] headers = new Component[JUDUL_KOLOM.length];
        for (int i = 0; i < headers.length; i++) {
            headers[i] = Theme.label(JUDUL_KOLOM[i], Font.BOLD, 11, Theme.TEXT_LABEL);
        }
        table.add(row(headers, Theme.TABLE_HEADER, 38), BorderLayout.NORTH);
        table.add(jadwalBody, BorderLayout.CENTER);
        card.add(table, BorderLayout.CENTER);

        card.add(cardFooter(lblJadwalFooter,
                Theme.label("Waktu Indonesia Tengah (WITA)", Font.PLAIN, 11, Theme.TEXT_MUTED)), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildDokterCard() {
        RoundedPanel card = card();
        card.add(cardHeader("Dokter Sedang Bertugas",
                Theme.label("Sif pagi · 07.00–14.00 WITA", Font.PLAIN, 11, Theme.TEXT_MUTED), null),
                BorderLayout.NORTH);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(dokterBody, BorderLayout.NORTH);
        card.add(holder, BorderLayout.CENTER);

        JButton lihatSemua = new PillButton("Lihat semua", false);
        lihatSemua.addActionListener(e -> onNavigate.accept(Sidebar.SIF));
        card.add(cardFooter(lblDokterFooter, lihatSemua), BorderLayout.SOUTH);
        return card;
    }

    private JPanel cardHeader(String title, JLabel subtitle, Component right) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel t = Theme.label(title, Font.BOLD, 15, Theme.TEXT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(t);
        texts.add(javax.swing.Box.createVerticalStrut(3));
        texts.add(subtitle);
        header.add(texts, BorderLayout.WEST);

        if (right != null) {
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setOpaque(false);
            wrap.add(right);
            header.add(wrap, BorderLayout.EAST);
        }
        return header;
    }

    private JPanel cardFooter(Component left, Component right) {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 0, Theme.ROW_LINE),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        footer.add(left, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    // ------------------------------------------------------------------
    // Baris tabel dan daftar dokter
    // ------------------------------------------------------------------

    private static JPanel verticalList() {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        return list;
    }

    /** Satu baris tabel; lebar tiap kolom mengikuti LEBAR_KOLOM supaya judul dan isi rata. */
    private static JPanel row(Component[] cells, Color background, int height) {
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
            c.weightx = LEBAR_KOLOM[i];
            row.add(new Cell(cells[i]), c);
        }
        row.setPreferredSize(new Dimension(0, height));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return row;
    }

    private JPanel buildJadwalRow(int no, String[] data) {
        Component[] cells = new Component[] {
                Theme.label(String.valueOf(no), Font.PLAIN, 13, Theme.TEXT_LABEL),
                Theme.label(data[0], Font.BOLD, 13, Theme.TEXT),
                Theme.label(data[1], Font.PLAIN, 13, Theme.TEXT_LABEL),
                Theme.label(data[2], Font.PLAIN, 13, Theme.TEXT_LABEL),
                Theme.label(data[3], Font.PLAIN, 13, Theme.TEXT_LABEL),
                new Badge(data[4]) };
        return row(cells, null, 46);
    }

    private JPanel buildDokterRow(String[] data) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.ROW_LINE),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        row.add(new Avatar(inisial(data[0])), BorderLayout.WEST);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel name = Theme.label(data[0], Font.BOLD, 13, Theme.TEXT);
        JLabel spec = Theme.label(data[1], Font.PLAIN, 12, Theme.TEXT_MUTED);
        JLabel time = Theme.label(data[2], Font.PLAIN, 11, Theme.TEXT_MUTED);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        spec.setAlignmentX(Component.LEFT_ALIGNMENT);
        time.setAlignmentX(Component.LEFT_ALIGNMENT);
        texts.add(name);
        texts.add(spec);
        texts.add(time);
        row.add(texts, BorderLayout.CENTER);

        JLabel status = Theme.label("Bertugas", Font.BOLD, 11, Theme.SUCCESS);
        status.setIcon(new DotIcon(Theme.SUCCESS, 7));
        status.setIconTextGap(5);
        JPanel east = new JPanel(new GridBagLayout());
        east.setOpaque(false);
        east.add(status);
        row.add(east, BorderLayout.EAST);

        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    /** "dr. Maya Putri" -> "MP" */
    private static String inisial(String nama) {
        String bersih = nama.replaceFirst("(?i)^dr\\.?\\s*", "").trim();
        StringBuilder sb = new StringBuilder();
        for (String kata : bersih.split("\\s+")) {
            if (!kata.isEmpty() && sb.length() < 2) {
                sb.append(Character.toUpperCase(kata.charAt(0)));
            }
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Komponen kecil
    // ------------------------------------------------------------------

    /** Pembungkus sel tabel: lebarnya diatur oleh bobot kolom, bukan oleh isinya. */
    private static class Cell extends JPanel {
        Cell(Component content) {
            super(new GridBagLayout());
            setOpaque(false);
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

    /** Label status berbentuk pil: Selesai (hijau), Berlangsung (biru), Menunggu (kuning). */
    private static class Badge extends JComponent {
        private final String text;
        private final Color background;
        private final Color foreground;

        Badge(String text) {
            this.text = text;
            switch (text) {
                case "Selesai":
                    background = new Color(0xDC, 0xFC, 0xE7);
                    foreground = new Color(0x15, 0x80, 0x3D);
                    break;
                case "Berlangsung":
                    background = new Color(0xDB, 0xEA, 0xFE);
                    foreground = new Color(0x1D, 0x4E, 0xD8);
                    break;
                default:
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

    /** Kotak inisial dokter. */
    private static class Avatar extends JComponent {
        private final String initials;

        Avatar(String initials) {
            this.initials = initials;
            setPreferredSize(new Dimension(36, 36));
            setFont(Theme.font(Font.BOLD, 11));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(0xE8, 0xF0, 0xFE));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(Theme.PRIMARY_DARK);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Titik kecil berwarna di samping teks "Bertugas". */
    private static class DotIcon implements Icon {
        private final Color color;
        private final int size;

        DotIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    /** Tombol "Lihat semua": berlatar biru muda (filled) atau hanya teks biru. */
    private static class PillButton extends JButton {
        private final boolean filled;

        PillButton(String text, boolean filled) {
            super(text);
            this.filled = filled;
            setFont(Theme.font(Font.BOLD, 11));
            setForeground(Theme.PRIMARY_DARK);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.CENTER);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(filled ? BorderFactory.createEmptyBorder(7, 14, 7, 14)
                    : BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (filled) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xEA, 0xF1, 0xFE));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
