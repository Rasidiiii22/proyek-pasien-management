package com.pms.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.text.JTextComponent;

import com.pms.model.User;
import com.pms.service.AuthService;
import com.pms.util.SessionManager;
import com.pms.view.components.Icons;
import com.pms.view.components.Icons.Kind;
import com.pms.view.components.RoundedPanel;
import com.pms.view.components.Theme;

/**
 * Halaman login. Tampilan mengikuti desain "04 - Login".
 */
public class LoginFrame extends JFrame {

    // Nilai ini sama dengan kolom users.role di database
    private static final String ROLE_PERAWAT = "perawat";
    private static final String ROLE_DOKTER = "dokter";

    private final HintTextField usernameField = new HintTextField("Masukkan username");
    private final HintPasswordField passwordField = new HintPasswordField("Masukkan password");
    private final JLabel errorLabel = Theme.label(" ", Font.PLAIN, 12, Theme.ERROR);
    private final PrimaryButton loginButton = new PrimaryButton("Login");
    private final AuthService authService = new AuthService();

    private RoleCard perawatCard;
    private RoleCard dokterCard;
    private String selectedRole = ROLE_PERAWAT;

    public LoginFrame() {
        super("Login - Sistem Manajemen Pasien");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel background = new GradientBackground();
        background.setLayout(new GridBagLayout());
        background.add(buildCard());
        setContentPane(background);

        getRootPane().setDefaultButton(loginButton); // tombol Enter = Login
        loginButton.addActionListener(e -> doLogin());

        setSize(1100, 720);
        setMinimumSize(new Dimension(540, 700));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Aksi
    // ------------------------------------------------------------------

    private void doLogin() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            errorLabel.setText("Username dan password wajib diisi.");
            return;
        }

        String role = selectedRole;
        loginButton.setEnabled(false);
        usernameField.setEnabled(false);
        passwordField.setEnabled(false);
        errorLabel.setText("Memeriksa akun...");
        new SwingWorker<Optional<User>, Void>() {
            @Override
            protected Optional<User> doInBackground() throws Exception {
                try {
                    return authService.login(username, password, role);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {
                try {
                    Optional<User> user = get();
                    if (user.isPresent()) {
                        SessionManager.start(user.get());
                        new DashboardFrame().setVisible(true);
                        dispose();
                    } else {
                        errorLabel.setText("Username, password, atau role salah.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    errorLabel.setText("Pemeriksaan akun terhenti.");
                } catch (ExecutionException e) {
                    errorLabel.setText(loginError(e.getCause()));
                } finally {
                    passwordField.setText("");
                    usernameField.setEnabled(true);
                    passwordField.setEnabled(true);
                    loginButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private static String loginError(Throwable cause) {
        if (cause instanceof SQLNonTransientConnectionException && ((SQLException) cause).getSQLState() == null) {
            return cause.getMessage();
        }
        if (cause instanceof SQLException) {
            String state = ((SQLException) cause).getSQLState();
            if ("28P01".equals(state) || "28000".equals(state)) {
                return "PostgreSQL menolak login. Periksa PMS_DB_USER dan PMS_DB_PASSWORD.";
            }
            if ("3D000".equals(state)) {
                return "Nama database pada PMS_DB_URL tidak ditemukan.";
            }
            if ("42P01".equals(state)) {
                return "Tabel users tidak ditemukan di database yang dipilih.";
            }
            if ("42501".equals(state)) {
                return "Pengguna PostgreSQL tidak punya izin membaca tabel users.";
            }
            if (state != null && state.startsWith("08")) {
                return "Koneksi gagal. Periksa alamat PostgreSQL dan driver JDBC.";
            }
        }
        return "Gagal memeriksa akun. Periksa konfigurasi database.";
    }

    private void selectRole(String role) {
        if (!loginButton.isEnabled()) {
            return;
        }
        selectedRole = role;
        perawatCard.setSelected(ROLE_PERAWAT.equals(role));
        dokterCard.setSelected(ROLE_DOKTER.equals(role));
    }

    /** Role yang dipilih di form: "perawat" atau "dokter". */
    public String getSelectedRole() {
        return selectedRole;
    }

    // ------------------------------------------------------------------
    // Membangun tampilan
    // ------------------------------------------------------------------

    private JPanel buildCard() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(0xBF, 0xDB, 0xFE));
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(32, 40, 24, 40));

        // Logo
        RoundedPanel logoBox = new RoundedPanel(12, Theme.PRIMARY_SOFT, null);
        logoBox.setLayout(new GridBagLayout());
        logoBox.add(new JLabel(Icons.icon(Kind.LOGO, 24, Theme.PRIMARY)));
        logoBox.setPreferredSize(new Dimension(44, 44));
        JPanel logoWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logoWrap.setOpaque(false);
        logoWrap.add(logoBox);
        addRow(card, logoWrap, 0);

        // Judul dan subjudul
        JLabel title = Theme.label("Selamat Datang!", Font.BOLD, 28, Theme.PRIMARY_DARK);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        addRow(card, title, 14);

        // Pindah baris dibuat manual (<br>) karena Swing tidak membungkus teks HTML secara otomatis
        JLabel subtitle = Theme.label(
                "<html><center>Silakan masuk untuk melanjutkan ke aplikasi Sistem Manajemen<br>Pasien."
                        + "</center></html>",
                Font.PLAIN, 13, Theme.TEXT_MUTED);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        addRow(card, subtitle, 6);

        // Username
        addRow(card, fieldLabel("Username"), 22);
        addRow(card, inputBox(Kind.USER, usernameField, null), 6);

        // Password + tombol lihat/sembunyikan
        addRow(card, fieldLabel("Password"), 14);
        passwordField.setEchoChar('•');
        JToggleButton eye = new JToggleButton(Icons.icon(Kind.EYE, 18, Theme.TEXT_MUTED));
        eye.setSelectedIcon(Icons.icon(Kind.EYE_OFF, 18, Theme.TEXT_MUTED));
        eye.setBorderPainted(false);
        eye.setContentAreaFilled(false);
        eye.setFocusPainted(false);
        eye.setFocusable(false);
        eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eye.addActionListener(e -> passwordField.setEchoChar(eye.isSelected() ? (char) 0 : '•'));
        addRow(card, inputBox(Kind.LOCK, passwordField, eye), 6);

        // Pilih role
        addRow(card, fieldLabel("Masuk sebagai"), 18);
        perawatCard = new RoleCard(ROLE_PERAWAT, "Perawat", Kind.SHIELD_CHECK);
        dokterCard = new RoleCard(ROLE_DOKTER, "Dokter", Kind.STETHOSCOPE);
        JPanel roles = new JPanel(new GridLayout(1, 2, 16, 0));
        roles.setOpaque(false);
        roles.add(perawatCard);
        roles.add(dokterCard);
        roles.setPreferredSize(new Dimension(100, 56));
        addRow(card, roles, 6);
        selectRole(ROLE_PERAWAT);

        // Pesan error + tombol login
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        addRow(card, errorLabel, 8);
        addRow(card, loginButton, 4);

        // Footer
        JPanel line = new JPanel();
        line.setBackground(new Color(0xE2, 0xE8, 0xF0));
        line.setPreferredSize(new Dimension(1, 1));
        addRow(card, line, 18);

        JLabel footer1 = Theme.label("Sistem Informasi Manajemen Rumah Sakit", Font.PLAIN, 11, Theme.TEXT_MUTED);
        footer1.setHorizontalAlignment(SwingConstants.CENTER);
        addRow(card, footer1, 12);
        JLabel footer2 = Theme.label("SMP v1.0.0", Font.PLAIN, 11, Theme.TEXT_MUTED);
        footer2.setHorizontalAlignment(SwingConstants.CENTER);
        addRow(card, footer2, 4);

        card.setPreferredSize(new Dimension(540, card.getPreferredSize().height));
        return card;
    }

    /** Menambah komponen ke baris berikutnya (susunan vertikal, selebar kartu). */
    private static void addRow(JPanel parent, Component child, int topGap) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = parent.getComponentCount();
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(topGap, 0, 0, 0);
        parent.add(child, c);
    }

    private static JLabel fieldLabel(String text) {
        return Theme.label(text, Font.BOLD, 12, Theme.TEXT_LABEL);
    }

    /** Kotak input: ikon di kiri, teks di tengah, komponen tambahan (opsional) di kanan. */
    private RoundedPanel inputBox(Kind icon, JTextField field, Component trailing) {
        final RoundedPanel box = new RoundedPanel(10, Color.WHITE, Theme.BORDER, 1f);
        box.setLayout(new BorderLayout(10, 0));
        box.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 10));
        box.setPreferredSize(new Dimension(100, 50));

        box.add(new JLabel(Icons.icon(icon, 18, Theme.TEXT_MUTED)), BorderLayout.WEST);

        field.setBorder(null);
        field.setOpaque(false);
        field.setFont(Theme.font(Font.PLAIN, 14));
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.PRIMARY);
        box.add(field, BorderLayout.CENTER);
        if (trailing != null) {
            box.add(trailing, BorderLayout.EAST);
        }

        // Border berubah biru saat kolom sedang diisi
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                box.setStyle(Color.WHITE, Theme.PRIMARY, 1.5f);
            }

            @Override
            public void focusLost(FocusEvent e) {
                box.setStyle(Color.WHITE, Theme.BORDER, 1f);
            }
        });
        box.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                field.requestFocusInWindow();
            }
        });
        return box;
    }

    // ------------------------------------------------------------------
    // Komponen kecil khusus halaman login
    // ------------------------------------------------------------------

    /** Latar belakang gradasi biru muda. */
    private static class GradientBackground extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(0xDB, 0xEA, 0xFE),
                    getWidth(), getHeight(), new Color(0xF8, 0xFA, 0xFF)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Kartu pilihan role (Perawat / Dokter). */
    private class RoleCard extends RoundedPanel {
        private final Kind kind;
        private final JLabel label;
        private final Indicator indicator = new Indicator();
        private boolean selected;

        RoleCard(String role, String text, Kind kind) {
            super(10, Color.WHITE, Theme.BORDER, 1f);
            this.kind = kind;
            setLayout(new BorderLayout(8, 0));
            setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            label = new JLabel(text);
            label.setFont(Theme.font(Font.BOLD, 14));
            label.setIconTextGap(12);
            add(label, BorderLayout.CENTER);
            add(indicator, BorderLayout.EAST);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    selectRole(role);
                }
            });
        }

        void setSelected(boolean value) {
            selected = value;
            if (value) {
                setStyle(Theme.PRIMARY_SOFT, Theme.PRIMARY, 2f);
                label.setForeground(Theme.PRIMARY_DARK);
                label.setIcon(Icons.icon(kind, 20, Theme.PRIMARY));
            } else {
                setStyle(Color.WHITE, Theme.BORDER, 1f);
                label.setForeground(Theme.TEXT_LABEL);
                label.setIcon(Icons.icon(kind, 20, Theme.TEXT_MUTED));
            }
            indicator.repaint();
        }

        /** Lingkaran di kanan: terisi dengan centang jika dipilih. */
        private class Indicator extends JComponent {
            Indicator() {
                setPreferredSize(new Dimension(20, 20));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int d = 18;
                int x = (getWidth() - d) / 2;
                int y = (getHeight() - d) / 2;
                if (selected) {
                    g2.setColor(Theme.PRIMARY);
                    g2.fill(new Ellipse2D.Double(x, y, d, d));
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND,
                            java.awt.BasicStroke.JOIN_ROUND));
                    Path2D tick = new Path2D.Double();
                    tick.moveTo(x + 5, y + 9.5);
                    tick.lineTo(x + 8, y + 12.5);
                    tick.lineTo(x + 13, y + 6.5);
                    g2.draw(tick);
                } else {
                    g2.setColor(Theme.BORDER);
                    g2.setStroke(new java.awt.BasicStroke(1.5f));
                    g2.draw(new Ellipse2D.Double(x + 0.75, y + 0.75, d - 1.5, d - 1.5));
                }
                g2.dispose();
            }
        }
    }

    /** Tombol biru membulat. */
    private static class PrimaryButton extends JButton {
        private boolean hover;

        PrimaryButton(String text) {
            super(text);
            setFont(Theme.font(Font.BOLD, 14));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setIcon(Icons.icon(Kind.ARROW_RIGHT, 18, Color.WHITE));
            setHorizontalTextPosition(SwingConstants.LEFT);
            setIconTextGap(10);
            setPreferredSize(new Dimension(100, 50));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? Theme.PRIMARY_DARK : Theme.PRIMARY);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Kolom teks yang menampilkan petunjuk (placeholder) saat masih kosong. */
    private static class HintTextField extends JTextField {
        private final String hint;

        HintTextField(String hint) {
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintHint(this, g, hint, getText().isEmpty());
        }
    }

    private static class HintPasswordField extends JPasswordField {
        private final String hint;

        HintPasswordField(String hint) {
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintHint(this, g, hint, getPassword().length == 0);
        }
    }

    private static void paintHint(JTextComponent c, Graphics g, String hint, boolean empty) {
        if (!empty) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Theme.TEXT_MUTED);
        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        int y = (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(hint, c.getInsets().left, y);
        g2.dispose();
    }
}
