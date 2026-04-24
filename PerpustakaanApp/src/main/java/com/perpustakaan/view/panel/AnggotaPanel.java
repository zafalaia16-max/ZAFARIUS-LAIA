package com.perpustakaan.view.panel;

import com.perpustakaan.controller.AnggotaController;
import com.perpustakaan.model.Anggota;
import com.perpustakaan.util.DemoModeUtil;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Panel Kelola Anggota - CRUD lengkap dengan tabel, form, dan validasi keamanan
 */
public class AnggotaPanel extends JPanel {
    private final boolean readOnly;
    private AnggotaController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    // Form fields
    private JTextField namaField, nimField, alamatField, teleponField, emailField;
    private JButton tambahBtn, editBtn, hapusBtn, clearBtn;
    private int selectedId = -1;

    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-() ]{8,15}$");
    private static final Pattern NIM_PATTERN = Pattern.compile("^[A-Za-z0-9]{3,20}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z .'-]{2,100}$");
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_NIM_LENGTH = 20;
    private static final int MAX_ALAMAT_LENGTH = 200;
    private static final int MAX_TELEPON_LENGTH = 15;
    private static final int MAX_EMAIL_LENGTH = 100;

    private static final Color BG_COLOR = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color DANGER = new Color(239, 68, 68);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Color FIELD_BORDER = new Color(203, 213, 225);
    private static final Color FIELD_ERROR = new Color(239, 68, 68);
    private static final Color TABLE_HEADER_BG = new Color(248, 250, 252);
    private static final Color TABLE_STRIPE = new Color(249, 250, 251);
    private static final Color TABLE_HOVER = new Color(238, 242, 255);

    public AnggotaPanel(boolean readOnly) {
        this.readOnly = readOnly;
        controller = new AnggotaController();
        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        // Top section: header + form (fixed height)
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headerTitle = new JLabel("👥 Kelola Anggota");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(TEXT_PRIMARY);
        headerPanel.add(headerTitle, BorderLayout.WEST);

        JLabel headerSubtitle = new JLabel("Manajemen data anggota perpustakaan");
        headerSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSubtitle.setForeground(TEXT_SECONDARY);
        headerSubtitle.setHorizontalAlignment(SwingConstants.RIGHT);
        headerPanel.add(headerSubtitle, BorderLayout.EAST);

        topSection.add(headerPanel);
        topSection.add(Box.createVerticalStrut(20));

        // Form card
        JPanel formCard = createFormCard();
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.add(formCard);
        topSection.add(Box.createVerticalStrut(20));

        add(topSection, BorderLayout.NORTH);

        // Table card - fills remaining space (responsive)
        JPanel tableCard = createTableCard();
        add(tableCard, BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fill(new RoundRectangle2D.Float(2, 3, getWidth() - 2, getHeight() - 2, 16, 16));
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 16, 16));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, readOnly ? 310 : 280));
        card.setPreferredSize(new Dimension(0, readOnly ? 290 : 260));

        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setOpaque(false);

        JLabel formTitle = new JLabel("Form Input Anggota");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitle.setForeground(TEXT_PRIMARY);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContent.add(formTitle);
        if (readOnly) {
            formContent.add(Box.createVerticalStrut(6));
            JLabel readOnlyLabel = new JLabel("Mode demo aktif: data anggota hanya bisa dilihat.");
            readOnlyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            readOnlyLabel.setForeground(WARNING.darker());
            readOnlyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            formContent.add(readOnlyLabel);
        }
        formContent.add(Box.createVerticalStrut(14));

        // Row 1: Nama, NIM, Email
        JPanel row1 = new JPanel(new GridLayout(1, 3, 12, 0));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        namaField = createLimitedField(MAX_NAME_LENGTH);
        nimField = createLimitedField(MAX_NIM_LENGTH);
        emailField = createLimitedField(MAX_EMAIL_LENGTH);

        row1.add(createFieldGroup("Nama Lengkap *", namaField));
        row1.add(createFieldGroup("NIM / ID *", nimField));
        row1.add(createFieldGroup("Email *", emailField));
        formContent.add(row1);
        formContent.add(Box.createVerticalStrut(12));

        // Row 2: Alamat, Telepon
        JPanel row2 = new JPanel(new GridLayout(1, 2, 12, 0));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);

        alamatField = createLimitedField(MAX_ALAMAT_LENGTH);
        teleponField = createLimitedField(MAX_TELEPON_LENGTH);

        row2.add(createFieldGroup("Alamat", alamatField));
        row2.add(createFieldGroup("No. Telepon", teleponField));
        formContent.add(row2);
        formContent.add(Box.createVerticalStrut(14));

        // Buttons row
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        tambahBtn = createStyledButton("＋ Tambah Anggota", PRIMARY, Color.WHITE);
        editBtn = createStyledButton("✎ Edit Anggota", WARNING, Color.WHITE);
        hapusBtn = createStyledButton("✕ Hapus", DANGER, Color.WHITE);
        clearBtn = createStyledButton("↺ Bersihkan", new Color(100, 116, 139), Color.WHITE);

        editBtn.setEnabled(false);
        hapusBtn.setEnabled(false);

        tambahBtn.addActionListener(e -> doTambah());
        editBtn.addActionListener(e -> doEdit());
        hapusBtn.addActionListener(e -> doHapus());
        clearBtn.addActionListener(e -> clearForm());

        buttonRow.add(tambahBtn);
        buttonRow.add(editBtn);
        buttonRow.add(hapusBtn);
        buttonRow.add(clearBtn);
        formContent.add(buttonRow);
        formContent.add(Box.createVerticalStrut(8));

        // Validation info
        JLabel infoLabel = new JLabel("* Wajib diisi | NIM harus unik | Email harus valid");
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        infoLabel.setForeground(TEXT_SECONDARY);
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContent.add(infoLabel);

        if (readOnly) {
            applyReadOnlyMode();
        }

        card.add(formContent, BorderLayout.CENTER);
        return card;
    }

    /**
     * Membuat JTextField dengan batas karakter maksimum
     */
    private JTextField createLimitedField(int maxLength) {
        JTextField field = new JTextField();
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                String sanitized = sanitizeInput(string);
                if ((fb.getDocument().getLength() + sanitized.length()) <= maxLength) {
                    super.insertString(fb, offset, sanitized, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) {
                    super.replace(fb, offset, length, text, attrs);
                    return;
                }
                String sanitized = sanitizeInput(text);
                if ((fb.getDocument().getLength() - length + sanitized.length()) <= maxLength) {
                    super.replace(fb, offset, length, sanitized, attrs);
                }
            }
        });
        return field;
    }

    /**
     * Sanitasi input - hapus karakter berbahaya (XSS, SQL injection tokens)
     */
    private String sanitizeInput(String input) {
        if (input == null) return "";
        // Hapus karakter kontrol
        String s = input.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]", "");
        // Hapus tag HTML/script
        s = s.replaceAll("<[^>]*>", "");
        // Hapus karakter SQL injection umum
        s = s.replace("--", "");
        s = s.replace(";", "");
        s = s.replace("\"", "");
        return s;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fill(new RoundRectangle2D.Float(2, 3, getWidth() - 2, getHeight() - 2, 16, 16));
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 16, 16));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Search bar
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JLabel tableTitle = new JLabel("Daftar Anggota");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableTitle.setForeground(TEXT_PRIMARY);
        searchPanel.add(tableTitle, BorderLayout.WEST);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBackground(FIELD_BG);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        searchField.setPreferredSize(new Dimension(260, 34));
        searchField.setToolTipText("Cari nama, NIM, email, atau telepon...");

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY, 2, true),
                    BorderFactory.createEmptyBorder(5, 11, 5, 11)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
                ));
            }
        });

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String keyword = searchField.getText().trim();
                if (keyword.isEmpty()) {
                    loadTableData(controller.getAllAnggota());
                } else {
                    loadTableData(controller.searchAnggota(keyword));
                }
            }
        });

        JPanel searchRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchRight.setOpaque(false);
        JLabel searchIcon = new JLabel("🔍 ");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        searchRight.add(searchIcon);
        searchRight.add(searchField);
        searchPanel.add(searchRight, BorderLayout.EAST);

        card.add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Nama", "NIM", "Alamat", "Telepon", "Email", "Tgl Daftar"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        styleTable();

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    namaField.setText(tableModel.getValueAt(row, 1).toString());
                    nimField.setText(tableModel.getValueAt(row, 2).toString());
                    alamatField.setText(tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "");
                    teleponField.setText(tableModel.getValueAt(row, 4) != null ? tableModel.getValueAt(row, 4).toString() : "");
                    emailField.setText(tableModel.getValueAt(row, 5) != null ? tableModel.getValueAt(row, 5).toString() : "");

                    if (!readOnly) {
                        editBtn.setEnabled(true);
                        hapusBtn.setEnabled(true);
                    }
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));
        tableScroll.getViewport().setBackground(Color.WHITE);

        card.add(tableScroll, BorderLayout.CENTER);
        return card;
    }

    private void styleTable() {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(TABLE_HOVER);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        header.setPreferredSize(new Dimension(0, 40));

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_STRIPE);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    private JPanel createFieldGroup(String label, JTextField field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(label.endsWith("*") ? TEXT_PRIMARY : TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(lbl);
        group.add(Box.createVerticalStrut(4));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(FIELD_BG);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY, 2, true),
                    BorderFactory.createEmptyBorder(5, 9, 5, 9)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
            }
        });

        group.add(field);
        return group;
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override
                    public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isEnabled() ? (hovered ? bgColor.darker() : bgColor) : new Color(203, 213, 225);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(isEnabled() ? fgColor : Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(140, 34));
        return btn;
    }

    private void setFieldError(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_ERROR, 2, true),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)
        ));
    }

    private void applyReadOnlyMode() {
        setReadOnlyField(namaField);
        setReadOnlyField(nimField);
        setReadOnlyField(alamatField);
        setReadOnlyField(teleponField);
        setReadOnlyField(emailField);
        tambahBtn.setEnabled(false);
        editBtn.setEnabled(false);
        hapusBtn.setEnabled(false);
    }

    private void setReadOnlyField(JTextField field) {
        field.setEnabled(false);
        field.setDisabledTextColor(TEXT_PRIMARY);
        field.setBackground(new Color(241, 245, 249));
    }

    private boolean ensureWritable() {
        if (!readOnly) {
            return true;
        }
        DemoModeUtil.showReadOnlyMessage(this);
        return false;
    }

    private void doTambah() {
        if (!ensureWritable()) return;
        if (!validateForm(false)) return;
        Anggota anggota = getAnggotaFromForm();

        // Cek duplikat NIM
        if (controller.isNimExists(anggota.getNim(), -1)) {
            JOptionPane.showMessageDialog(this,
                "⚠️ NIM/ID \"" + anggota.getNim() + "\" sudah terdaftar!\nGunakan NIM/ID yang berbeda.",
                "NIM Duplikat", JOptionPane.WARNING_MESSAGE);
            setFieldError(nimField);
            nimField.requestFocus();
            return;
        }

        if (controller.tambahAnggota(anggota)) {
            JOptionPane.showMessageDialog(this,
                "✅ Anggota berhasil ditambahkan!\n\n" +
                "Nama: " + anggota.getNama() + "\n" +
                "NIM: " + anggota.getNim() + "\n" +
                "Email: " + anggota.getEmail(),
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan anggota.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doEdit() {
        if (!ensureWritable()) return;
        if (selectedId == -1) return;
        if (!validateForm(true)) return;
        Anggota anggota = getAnggotaFromForm();
        anggota.setId(selectedId);

        // Cek duplikat NIM (kecuali anggota yang sedang diedit)
        if (controller.isNimExists(anggota.getNim(), selectedId)) {
            JOptionPane.showMessageDialog(this,
                "⚠️ NIM/ID \"" + anggota.getNim() + "\" sudah digunakan anggota lain!",
                "NIM Duplikat", JOptionPane.WARNING_MESSAGE);
            setFieldError(nimField);
            nimField.requestFocus();
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Konfirmasi perubahan data anggota:\n\n" +
            "Nama: " + anggota.getNama() + "\n" +
            "NIM: " + anggota.getNim() + "\n" +
            "Email: " + anggota.getEmail() + "\n\n" +
            "Simpan perubahan?",
            "Konfirmasi Edit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (controller.updateAnggota(anggota)) {
                JOptionPane.showMessageDialog(this, "Anggota berhasil diperbarui! ✅", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui anggota.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doHapus() {
        if (!ensureWritable()) return;
        if (selectedId == -1) return;
        String nama = namaField.getText();
        String nim = nimField.getText();

        int confirm = JOptionPane.showConfirmDialog(this,
            "⚠️ PERINGATAN: Data yang dihapus tidak dapat dikembalikan!\n\n" +
            "Apakah Anda yakin ingin menghapus anggota:\n" +
            "Nama: " + nama + "\n" +
            "NIM: " + nim,
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (controller.hapusAnggota(selectedId, nama)) {
                JOptionPane.showMessageDialog(this, "Anggota berhasil dihapus! 🗑️", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Gagal menghapus anggota.\n\n" +
                    "Kemungkinan penyebab:\n" +
                    "• Anggota masih memiliki peminjaman aktif\n" +
                    "• Kembalikan semua buku terlebih dahulu",
                    "Gagal Hapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Validasi form dengan keamanan lengkap
     */
    private boolean validateForm(boolean isEdit) {
        String nama = namaField.getText().trim();
        String nim = nimField.getText().trim();
        String email = emailField.getText().trim();
        String telepon = teleponField.getText().trim();

        // 1. Validasi Nama (wajib)
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Nama lengkap harus diisi!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(namaField);
            namaField.requestFocus();
            return false;
        }
        if (nama.length() < 2) {
            JOptionPane.showMessageDialog(this, "⚠️ Nama minimal 2 karakter!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(namaField);
            namaField.requestFocus();
            return false;
        }
        if (!NAME_PATTERN.matcher(nama).matches()) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Nama hanya boleh mengandung huruf, spasi, titik, apostrof, dan tanda hubung!",
                "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(namaField);
            namaField.requestFocus();
            return false;
        }

        // 2. Validasi NIM (wajib, unik)
        if (nim.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ NIM/ID harus diisi!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(nimField);
            nimField.requestFocus();
            return false;
        }
        if (!NIM_PATTERN.matcher(nim).matches()) {
            JOptionPane.showMessageDialog(this,
                "⚠️ NIM/ID hanya boleh mengandung huruf dan angka (3-20 karakter)!",
                "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(nimField);
            nimField.requestFocus();
            return false;
        }

        // 3. Validasi Email (wajib, harus format valid)
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Email harus diisi!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(emailField);
            emailField.requestFocus();
            return false;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Format email tidak valid!\nContoh: nama@email.com",
                "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(emailField);
            emailField.requestFocus();
            return false;
        }

        // 4. Validasi Telepon (opsional, tapi jika diisi harus valid)
        if (!telepon.isEmpty() && !PHONE_PATTERN.matcher(telepon).matches()) {
            JOptionPane.showMessageDialog(this,
                "⚠️ Format nomor telepon tidak valid!\nContoh: 081234567890",
                "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            setFieldError(teleponField);
            teleponField.requestFocus();
            return false;
        }

        return true;
    }

    private Anggota getAnggotaFromForm() {
        Anggota a = new Anggota();
        a.setNama(namaField.getText().trim());
        a.setNim(nimField.getText().trim());
        a.setAlamat(alamatField.getText().trim());
        a.setTelepon(teleponField.getText().trim());
        a.setEmail(emailField.getText().trim());
        return a;
    }

    private void clearForm() {
        namaField.setText("");
        nimField.setText("");
        alamatField.setText("");
        teleponField.setText("");
        emailField.setText("");
        selectedId = -1;
        editBtn.setEnabled(false);
        hapusBtn.setEnabled(false);
        table.clearSelection();
        if (!readOnly) {
            namaField.requestFocus();
        }
    }

    public void refreshData() {
        loadTableData(controller.getAllAnggota());
    }

    private void loadTableData(List<Anggota> anggotaList) {
        tableModel.setRowCount(0);
        for (Anggota a : anggotaList) {
            tableModel.addRow(new Object[]{
                a.getId(), a.getNama(), a.getNim(), a.getAlamat(),
                a.getTelepon(), a.getEmail(), a.getTanggalDaftar()
            });
        }
    }
}
