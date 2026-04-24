package com.perpustakaan.view.panel;

import com.perpustakaan.controller.BukuController;
import com.perpustakaan.model.Buku;
import com.perpustakaan.util.DemoModeUtil;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Panel Kelola Buku - CRUD lengkap dengan tabel dan form
 */
public class BukuPanel extends JPanel {
    private final boolean readOnly;
    private BukuController controller;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    // Form fields
    private JTextField judulField, pengarangField, penerbitField, tahunField, stokField, deskripsiField;
    private JComboBox<String> kategoriBox;
    private JButton tambahBtn, editBtn, hapusBtn, clearBtn;
    private int selectedId = -1;

    private static final Color BG_COLOR = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color PRIMARY_DARK = new Color(79, 70, 229);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color DANGER = new Color(239, 68, 68);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Color FIELD_BORDER = new Color(203, 213, 225);
    private static final Color TABLE_HEADER_BG = new Color(248, 250, 252);
    private static final Color TABLE_STRIPE = new Color(249, 250, 251);
    private static final Color TABLE_HOVER = new Color(238, 242, 255);

    public BukuPanel(boolean readOnly) {
        this.readOnly = readOnly;
        controller = new BukuController();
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

        JLabel headerTitle = new JLabel("📖 Kelola Buku");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(TEXT_PRIMARY);
        headerPanel.add(headerTitle, BorderLayout.WEST);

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
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, readOnly ? 250 : 220));

        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setOpaque(false);

        // Form title
        JLabel formTitle = new JLabel("Form Input Buku");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitle.setForeground(TEXT_PRIMARY);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContent.add(formTitle);
        if (readOnly) {
            formContent.add(Box.createVerticalStrut(6));
            JLabel readOnlyLabel = new JLabel("Mode demo aktif: data buku hanya bisa dilihat.");
            readOnlyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            readOnlyLabel.setForeground(WARNING.darker());
            readOnlyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            formContent.add(readOnlyLabel);
        }
        formContent.add(Box.createVerticalStrut(14));

        // Row 1: Judul, Pengarang, Penerbit
        JPanel row1 = new JPanel(new GridLayout(1, 3, 12, 0));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        judulField = new JTextField();
        pengarangField = new JTextField();
        penerbitField = new JTextField();

        row1.add(createFieldGroup("Judul Buku", judulField));
        row1.add(createFieldGroup("Pengarang", pengarangField));
        row1.add(createFieldGroup("Penerbit", penerbitField));
        formContent.add(row1);
        formContent.add(Box.createVerticalStrut(12));

        // Row 2: Tahun, Kategori, Stok, Deskripsi
        JPanel row2 = new JPanel(new GridLayout(1, 4, 12, 0));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);

        tahunField = new JTextField();
        stokField = new JTextField();
        deskripsiField = new JTextField();
        kategoriBox = new JComboBox<>(new String[]{
            "Novel", "Filsafat", "Self-Help", "Sejarah", "Teknologi", "Pendidikan", "Sains", "Agama", "Lainnya"
        });
        styleComboBox(kategoriBox);

        row2.add(createFieldGroup("Tahun Terbit", tahunField));
        row2.add(createFieldGroupCombo("Kategori", kategoriBox));
        row2.add(createFieldGroup("Jumlah Stok", stokField));
        row2.add(createFieldGroup("Deskripsi", deskripsiField));
        formContent.add(row2);
        formContent.add(Box.createVerticalStrut(14));

        // Buttons row
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        tambahBtn = createStyledButton("＋ Tambah Buku", PRIMARY, Color.WHITE);
        editBtn = createStyledButton("✎ Edit Buku", WARNING, Color.WHITE);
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

        if (readOnly) {
            applyReadOnlyMode();
        }

        card.add(formContent, BorderLayout.CENTER);
        return card;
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

        JLabel tableTitle = new JLabel("Daftar Buku");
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
        searchField.setToolTipText("Cari judul, pengarang, penerbit, atau kategori...");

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

        // Real-time search
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String keyword = searchField.getText().trim();
                if (keyword.isEmpty()) {
                    loadTableData(controller.getAllBuku());
                } else {
                    loadTableData(controller.searchBuku(keyword));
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
        String[] columns = {"ID", "Judul", "Pengarang", "Penerbit", "Tahun", "Kategori", "Stok", "Tgl Masuk"};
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
                    judulField.setText(tableModel.getValueAt(row, 1).toString());
                    pengarangField.setText(tableModel.getValueAt(row, 2).toString());
                    penerbitField.setText(tableModel.getValueAt(row, 3).toString());
                    tahunField.setText(tableModel.getValueAt(row, 4).toString());
                    kategoriBox.setSelectedItem(tableModel.getValueAt(row, 5).toString());
                    stokField.setText(tableModel.getValueAt(row, 6).toString());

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

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        header.setPreferredSize(new Dimension(0, 40));

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(50);
        table.getColumnModel().getColumn(7).setPreferredWidth(90);

        // Alternate row colors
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
        lbl.setForeground(TEXT_SECONDARY);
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

    private JPanel createFieldGroupCombo(String label, JComboBox<String> combo) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(lbl);
        group.add(Box.createVerticalStrut(4));

        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        group.add(combo);
        return group;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(FIELD_BG);
        combo.setBorder(BorderFactory.createLineBorder(FIELD_BORDER, 1, true));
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
        btn.setPreferredSize(new Dimension(130, 34));
        return btn;
    }

    private void applyReadOnlyMode() {
        setReadOnlyField(judulField);
        setReadOnlyField(pengarangField);
        setReadOnlyField(penerbitField);
        setReadOnlyField(tahunField);
        setReadOnlyField(stokField);
        setReadOnlyField(deskripsiField);
        kategoriBox.setEnabled(false);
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
        if (!validateForm()) return;

        Buku buku = getBukuFromForm();
        if (controller.tambahBuku(buku)) {
            showMessage("Buku berhasil ditambahkan! 🎉", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        } else {
            showMessage("Gagal menambahkan buku.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doEdit() {
        if (!ensureWritable()) return;
        if (selectedId == -1) return;
        if (!validateForm()) return;

        Buku buku = getBukuFromForm();
        buku.setId(selectedId);
        if (controller.updateBuku(buku)) {
            showMessage("Buku berhasil diperbarui! ✅", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        } else {
            showMessage("Gagal memperbarui buku.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doHapus() {
        if (!ensureWritable()) return;
        if (selectedId == -1) return;
        String judul = judulField.getText();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus buku:\n\"" + judul + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (controller.hapusBuku(selectedId, judul)) {
                showMessage("Buku berhasil dihapus! 🗑️", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshData();
            } else {
                showMessage("Gagal menghapus buku.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validateForm() {
        if (judulField.getText().trim().isEmpty()) {
            showMessage("Judul buku harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            judulField.requestFocus();
            return false;
        }
        if (pengarangField.getText().trim().isEmpty()) {
            showMessage("Pengarang harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            pengarangField.requestFocus();
            return false;
        }
        if (penerbitField.getText().trim().isEmpty()) {
            showMessage("Penerbit harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            penerbitField.requestFocus();
            return false;
        }
        try {
            Integer.parseInt(tahunField.getText().trim());
        } catch (NumberFormatException e) {
            showMessage("Tahun terbit harus berupa angka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            tahunField.requestFocus();
            return false;
        }
        try {
            int stok = Integer.parseInt(stokField.getText().trim());
            if (stok < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showMessage("Jumlah stok harus berupa angka positif!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            stokField.requestFocus();
            return false;
        }
        return true;
    }

    private Buku getBukuFromForm() {
        Buku b = new Buku();
        b.setJudul(judulField.getText().trim());
        b.setPengarang(pengarangField.getText().trim());
        b.setPenerbit(penerbitField.getText().trim());
        b.setTahunTerbit(Integer.parseInt(tahunField.getText().trim()));
        b.setKategori(kategoriBox.getSelectedItem().toString());
        b.setJumlahStok(Integer.parseInt(stokField.getText().trim()));
        b.setDeskripsi(deskripsiField.getText().trim());
        return b;
    }

    private void clearForm() {
        judulField.setText("");
        pengarangField.setText("");
        penerbitField.setText("");
        tahunField.setText("");
        stokField.setText("");
        deskripsiField.setText("");
        kategoriBox.setSelectedIndex(0);
        selectedId = -1;
        editBtn.setEnabled(false);
        hapusBtn.setEnabled(false);
        table.clearSelection();
        if (!readOnly) {
            judulField.requestFocus();
        }
    }

    public void refreshData() {
        loadTableData(controller.getAllBuku());
    }

    private void loadTableData(List<Buku> bukuList) {
        tableModel.setRowCount(0);
        for (Buku b : bukuList) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getJudul(), b.getPengarang(), b.getPenerbit(),
                b.getTahunTerbit(), b.getKategori(), b.getJumlahStok(), b.getTanggalMasuk()
            });
        }
    }

    private void showMessage(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }
}
