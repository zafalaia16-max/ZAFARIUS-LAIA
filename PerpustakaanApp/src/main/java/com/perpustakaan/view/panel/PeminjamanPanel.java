package com.perpustakaan.view.panel;

import com.perpustakaan.controller.AnggotaController;
import com.perpustakaan.controller.BukuController;
import com.perpustakaan.controller.PeminjamanController;
import com.perpustakaan.model.Anggota;
import com.perpustakaan.model.Buku;
import com.perpustakaan.model.Peminjaman;
import com.perpustakaan.util.DemoModeUtil;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Panel Peminjaman & Pengembalian Buku
 */
public class PeminjamanPanel extends JPanel {
    private final boolean readOnly;
    private PeminjamanController peminjamanController;
    private AnggotaController anggotaController;
    private BukuController bukuController;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    // Form fields
    private JComboBox<String> anggotaCombo;
    private JComboBox<String> bukuCombo;
    private JButton pinjamBtn, kembalikanBtn;
    private JComboBox<String> filterCombo;

    // Data lists for combos
    private List<Anggota> anggotaList;
    private List<Buku> bukuList;

    private static final Color BG_COLOR = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color DANGER = new Color(239, 68, 68);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color INFO_BLUE = new Color(59, 130, 246);
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Color FIELD_BORDER = new Color(203, 213, 225);
    private static final Color TABLE_STRIPE = new Color(249, 250, 251);
    private static final Color TABLE_HOVER = new Color(238, 242, 255);

    public PeminjamanPanel(boolean readOnly) {
        this.readOnly = readOnly;
        peminjamanController = new PeminjamanController();
        anggotaController = new AnggotaController();
        bukuController = new BukuController();

        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        // Top section: header + badges + form (fixed height)
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headerTitle = new JLabel("📝 Peminjaman & Pengembalian");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(TEXT_PRIMARY);
        headerPanel.add(headerTitle, BorderLayout.WEST);

        JLabel headerSubtitle = new JLabel("Kelola peminjaman dan pengembalian buku");
        headerSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSubtitle.setForeground(TEXT_SECONDARY);
        headerSubtitle.setHorizontalAlignment(SwingConstants.RIGHT);
        headerPanel.add(headerSubtitle, BorderLayout.EAST);

        topSection.add(headerPanel);
        topSection.add(Box.createVerticalStrut(20));

        // Summary cards
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        summaryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryPanel.add(createBadgeInfo("DIPINJAM", "Sedang dipinjam", INFO_BLUE));
        summaryPanel.add(createBadgeInfo("DIKEMBALIKAN", "Sudah kembali", SUCCESS));
        summaryPanel.add(createBadgeInfo("TERLAMBAT", "Terlambat mengembalikan", DANGER));
        summaryPanel.add(createBadgeInfo("DENDA", "Durasi pinjam: 7 hari", WARNING));

        topSection.add(summaryPanel);
        topSection.add(Box.createVerticalStrut(20));

        // Form card - Pinjam buku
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
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, readOnly ? 180 : 150));

        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setOpaque(false);

        JLabel formTitle = new JLabel("Form Peminjaman Buku");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitle.setForeground(TEXT_PRIMARY);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContent.add(formTitle);
        if (readOnly) {
            formContent.add(Box.createVerticalStrut(6));
            JLabel readOnlyLabel = new JLabel("Mode demo aktif: peminjaman dan pengembalian dinonaktifkan.");
            readOnlyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            readOnlyLabel.setForeground(WARNING.darker());
            readOnlyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            formContent.add(readOnlyLabel);
        }
        formContent.add(Box.createVerticalStrut(14));

        // Row: Anggota, Buku, Button
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        anggotaCombo = new JComboBox<>();
        anggotaCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        anggotaCombo.setBackground(FIELD_BG);

        bukuCombo = new JComboBox<>();
        bukuCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bukuCombo.setBackground(FIELD_BG);

        row.add(createFieldGroupCombo("Pilih Anggota", anggotaCombo));
        row.add(createFieldGroupCombo("Pilih Buku (Tersedia)", bukuCombo));

        // Button panel
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setOpaque(false);

        JLabel spacer = new JLabel(" ");
        spacer.setFont(new Font("Segoe UI", Font.BOLD, 11));
        spacer.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPanel.add(spacer);
        btnPanel.add(Box.createVerticalStrut(4));

        pinjamBtn = createStyledButton("📖 Pinjam Buku", PRIMARY, Color.WHITE);
        pinjamBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        pinjamBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        pinjamBtn.addActionListener(e -> doPinjam());
        btnPanel.add(pinjamBtn);

        row.add(btnPanel);
        formContent.add(row);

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

        // Top section with 2 rows
        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.setOpaque(false);
        topWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        // Row 1: Title + Search + Filter
        JPanel row1 = new JPanel(new BorderLayout(10, 0));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tableTitle = new JLabel("Daftar Peminjaman");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableTitle.setForeground(TEXT_PRIMARY);
        row1.add(tableTitle, BorderLayout.WEST);

        JPanel searchFilterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchFilterPanel.setOpaque(false);

        // Filter combo
        filterCombo = new JComboBox<>(new String[]{"Semua", "Dipinjam", "Dikembalikan", "Terlambat"});
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterCombo.setBackground(FIELD_BG);
        filterCombo.setPreferredSize(new Dimension(120, 34));
        filterCombo.addActionListener(e -> applyFilter());
        searchFilterPanel.add(filterCombo);

        // Search
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBackground(FIELD_BG);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        searchField.setPreferredSize(new Dimension(200, 34));
        searchField.setToolTipText("Cari nama anggota atau judul buku...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilter();
            }
        });

        JLabel searchIcon = new JLabel("🔍 ");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        searchFilterPanel.add(searchIcon);
        searchFilterPanel.add(searchField);

        row1.add(searchFilterPanel, BorderLayout.EAST);
        topWrapper.add(row1);
        topWrapper.add(Box.createVerticalStrut(8));

        // Row 2: Action buttons
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);

        // View Rules button
        JButton aturanBtn = createStyledButton("📋 Lihat Aturan Denda", WARNING, Color.WHITE);
        aturanBtn.setPreferredSize(new Dimension(180, 34));
        aturanBtn.addActionListener(e -> showAturanDenda());
        row2.add(aturanBtn);

        // Return button
        kembalikanBtn = createStyledButton("🔄 Kembalikan Buku", SUCCESS, Color.WHITE);
        kembalikanBtn.setPreferredSize(new Dimension(170, 34));
        kembalikanBtn.setEnabled(false);
        kembalikanBtn.addActionListener(e -> doKembalikan());
        row2.add(kembalikanBtn);

        topWrapper.add(row2);

        card.add(topWrapper, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Anggota", "Buku", "Tgl Pinjam", "Tgl Kembali", "Tgl Dikembalikan", "Status", "Denda (Rp)"};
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
                    String status = tableModel.getValueAt(row, 6).toString();
                    kembalikanBtn.setEnabled(!readOnly && ("DIPINJAM".equals(status) || "TERLAMBAT".equals(status)));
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
        table.setRowHeight(38);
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
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        header.setPreferredSize(new Dimension(0, 40));

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setPreferredWidth(90);

        // Status column renderer with badges
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setOpaque(true);

                String status = value != null ? value.toString() : "";
                switch (status) {
                    case "DIPINJAM":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(219, 234, 254));
                        label.setForeground(new Color(30, 64, 175));
                        break;
                    case "DIKEMBALIKAN":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(220, 252, 231));
                        label.setForeground(new Color(22, 101, 52));
                        break;
                    case "TERLAMBAT":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(254, 226, 226));
                        label.setForeground(new Color(153, 27, 27));
                        break;
                    default:
                        label.setBackground(isSelected ? TABLE_HOVER : Color.WHITE);
                        label.setForeground(TEXT_PRIMARY);
                }
                label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return label;
            }
        });

        // Denda column renderer (colorized amounts)
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? "Rp " + value.toString() : "Rp 0");
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.RIGHT);
                label.setOpaque(true);

                String val = value != null ? value.toString().replace(",", "") : "0";
                try {
                    int amount = Integer.parseInt(val);
                    if (amount > 0) {
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(254, 243, 199));
                        label.setForeground(new Color(146, 64, 14));
                    } else {
                        label.setBackground(isSelected ? TABLE_HOVER : (row % 2 == 0 ? Color.WHITE : TABLE_STRIPE));
                        label.setForeground(TEXT_SECONDARY);
                    }
                } catch (NumberFormatException e) {
                    label.setBackground(isSelected ? TABLE_HOVER : Color.WHITE);
                    label.setForeground(TEXT_PRIMARY);
                }
                label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
                return label;
            }
        });

        // Default renderer for other columns
        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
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
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 6 && i != 7) {
                table.getColumnModel().getColumn(i).setCellRenderer(defaultRenderer);
            }
        }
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
        combo.setBorder(BorderFactory.createLineBorder(FIELD_BORDER, 1, true));
        group.add(combo);
        return group;
    }

    private JPanel createBadgeInfo(String type, String description, Color color) {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fill(new RoundRectangle2D.Float(2, 3, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 12, 12));
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 4, getHeight() - 4, 12, 12);
                g2.fillRect(4, 0, 4, getHeight() - 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        dot.setForeground(color);
        card.add(dot);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel typeLabel = new JLabel(type);
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        typeLabel.setForeground(TEXT_PRIMARY);
        textPanel.add(typeLabel);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(TEXT_SECONDARY);
        textPanel.add(descLabel);

        card.add(textPanel);
        return card;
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
        btn.setPreferredSize(new Dimension(160, 34));
        return btn;
    }

    private void applyReadOnlyMode() {
        anggotaCombo.setEnabled(false);
        bukuCombo.setEnabled(false);
        pinjamBtn.setEnabled(false);
        kembalikanBtn.setEnabled(false);
    }

    private boolean ensureWritable() {
        if (!readOnly) {
            return true;
        }
        DemoModeUtil.showReadOnlyMessage(this);
        return false;
    }

    private void showAturanDenda() {
        String rules = "\n" +
            "╔══════════════════════════════════════════════╗\n" +
            "║     ATURAN DENDA KETERLAMBATAN BUKU          ║\n" +
            "╠══════════════════════════════════════════════╣\n" +
            "║                                              ║\n" +
            "║  Durasi Peminjaman : 7 hari                  ║\n" +
            "║                                              ║\n" +
            "║  Denda Berjenjang:                           ║\n" +
            "║  • Hari ke 1-3   : Rp 1.000 / hari           ║\n" +
            "║  • Hari ke 4-7   : Rp 2.000 / hari           ║\n" +
            "║  • Hari ke 8-14  : Rp 3.000 / hari           ║\n" +
            "║  • Hari ke 15-30 : Rp 5.000 / hari           ║\n" +
            "║  • Hari ke 31+   : Rp 10.000 / hari          ║\n" +
            "║                                              ║\n" +
            "║  Denda Maksimal  : Rp 500.000                ║\n" +
            "║                                              ║\n" +
            "║  Contoh:                                     ║\n" +
            "║  • 3 hari telat  = Rp 3.000                  ║\n" +
            "║  • 7 hari telat  = Rp 11.000                 ║\n" +
            "║  • 14 hari telat = Rp 32.000                 ║\n" +
            "║  • 30 hari telat = Rp 112.000                ║\n" +
            "╚══════════════════════════════════════════════╝";

        JTextArea textArea = new JTextArea(rules);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(new Color(248, 250, 252));
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(420, 380));
        JOptionPane.showMessageDialog(this, scroll, "📋 Aturan Denda Perpustakaan", JOptionPane.INFORMATION_MESSAGE);
    }

    private void doPinjam() {
        if (!ensureWritable()) return;
        if (anggotaCombo.getSelectedIndex() < 0 || bukuCombo.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih anggota dan buku terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int anggotaIdx = anggotaCombo.getSelectedIndex();
        int bukuIdx = bukuCombo.getSelectedIndex();

        if (anggotaIdx >= anggotaList.size() || bukuIdx >= bukuList.size()) {
            JOptionPane.showMessageDialog(this, "Data tidak valid, silakan refresh.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Anggota selectedAnggota = anggotaList.get(anggotaIdx);
        Buku selectedBuku = bukuList.get(bukuIdx);

        LocalDate today = LocalDate.now();
        LocalDate tglKembali = today.plusDays(peminjamanController.getLamaPinjamHari());

        int confirm = JOptionPane.showConfirmDialog(this,
            "📖 Konfirmasi Peminjaman Buku\n" +
            "══════════════════════════════\n\n" +
            "Anggota     : " + selectedAnggota.getNama() + " (" + selectedAnggota.getNim() + ")\n" +
            "Buku        : " + selectedBuku.getJudul() + "\n" +
            "Stok tersisa: " + (selectedBuku.getJumlahStok() - 1) + "\n\n" +
            "Tgl Pinjam  : " + today + "\n" +
            "Tgl Kembali : " + tglKembali + " (7 hari)\n\n" +
            "⚠️ PERHATIAN:\n" +
            "Keterlambatan akan dikenakan denda berjenjang\n" +
            "mulai Rp 1.000/hari hingga Rp 10.000/hari.\n" +
            "Denda maksimal: Rp 500.000\n\n" +
            "Lanjutkan peminjaman?",
            "Konfirmasi Peminjaman", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (peminjamanController.tambahPeminjaman(selectedAnggota.getId(), selectedBuku.getId())) {
                JOptionPane.showMessageDialog(this,
                    "✅ Peminjaman Berhasil!\n\n" +
                    "Anggota : " + selectedAnggota.getNama() + "\n" +
                    "Buku    : " + selectedBuku.getJudul() + "\n" +
                    "Kembali : " + tglKembali + "\n\n" +
                    "Harap kembalikan tepat waktu untuk\nmenghindari denda keterlambatan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Gagal meminjam buku.\nStok mungkin sudah habis.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doKembalikan() {
        if (!ensureWritable()) return;
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih peminjaman yang ingin dikembalikan!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = tableModel.getValueAt(row, 6).toString();
        if (!"DIPINJAM".equals(status) && !"TERLAMBAT".equals(status)) {
            JOptionPane.showMessageDialog(this, "Buku ini sudah dikembalikan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int idPeminjaman = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String namaAnggota = tableModel.getValueAt(row, 1).toString();
        String judulBuku = tableModel.getValueAt(row, 2).toString();
        String tglKembaliStr = tableModel.getValueAt(row, 4).toString();
        String tglPinjamStr = tableModel.getValueAt(row, 3).toString();

        LocalDate batasKembali = LocalDate.parse(tglKembaliStr);

        // === Buat dialog custom dengan date picker ===
        JPanel dialogPanel = new JPanel();
        dialogPanel.setLayout(new BoxLayout(dialogPanel, BoxLayout.Y_AXIS));
        dialogPanel.setPreferredSize(new Dimension(420, 400));

        // Info peminjaman
        JPanel infoPanel = new JPanel(new GridLayout(5, 2, 6, 4));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            "📖 Info Peminjaman", 0, 0,
            new Font("Segoe UI", Font.BOLD, 12), TEXT_PRIMARY));

        infoPanel.add(createInfoLabel("Anggota:"));
        infoPanel.add(createValueLabel(namaAnggota));
        infoPanel.add(createInfoLabel("Buku:"));
        infoPanel.add(createValueLabel(judulBuku));
        infoPanel.add(createInfoLabel("Tgl Pinjam:"));
        infoPanel.add(createValueLabel(tglPinjamStr));
        infoPanel.add(createInfoLabel("Batas Kembali:"));
        infoPanel.add(createValueLabel(tglKembaliStr));
        infoPanel.add(createInfoLabel("Status:"));
        JLabel statusLabel = createValueLabel(status);
        statusLabel.setForeground("TERLAMBAT".equals(status) ? DANGER : INFO_BLUE);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoPanel.add(statusLabel);

        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dialogPanel.add(infoPanel);
        dialogPanel.add(Box.createVerticalStrut(12));

        // === Date picker section ===
        JPanel datePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        datePanel.setOpaque(false);
        datePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            "📅 Tanggal Pengembalian", 0, 0,
            new Font("Segoe UI", Font.BOLD, 12), TEXT_PRIMARY));

        // Date spinner (hari)
        JPanel dayPanel = new JPanel();
        dayPanel.setLayout(new BoxLayout(dayPanel, BoxLayout.Y_AXIS));
        dayPanel.setOpaque(false);

        JLabel dayLabel = new JLabel("Pilih Tanggal:");
        dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        dayLabel.setForeground(TEXT_SECONDARY);
        dayLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dayPanel.add(dayLabel);
        dayPanel.add(Box.createVerticalStrut(4));

        // Use SpinnerDateModel
        java.util.Calendar cal = java.util.Calendar.getInstance();
        java.util.Date initDate = cal.getTime();
        // Allow dates from loan start date
        java.util.Calendar startCal = java.util.Calendar.getInstance();
        try {
            LocalDate pinjamDate = LocalDate.parse(tglPinjamStr);
            startCal.set(pinjamDate.getYear(), pinjamDate.getMonthValue() - 1, pinjamDate.getDayOfMonth());
        } catch (Exception ex) {
            startCal.add(java.util.Calendar.MONTH, -3);
        }

        javax.swing.SpinnerDateModel dateModel = new javax.swing.SpinnerDateModel(
            initDate, startCal.getTime(), null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        dayPanel.add(dateSpinner);
        datePanel.add(dayPanel);

        // Right side: info about selected date
        JPanel previewRight = new JPanel();
        previewRight.setLayout(new BoxLayout(previewRight, BoxLayout.Y_AXIS));
        previewRight.setOpaque(false);

        JLabel previewTitle = new JLabel("Hari Ini:");
        previewTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        previewTitle.setForeground(TEXT_SECONDARY);
        previewTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewRight.add(previewTitle);
        previewRight.add(Box.createVerticalStrut(4));

        JLabel todayLabel = new JLabel(LocalDate.now().toString());
        todayLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        todayLabel.setForeground(TEXT_PRIMARY);
        todayLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewRight.add(todayLabel);
        datePanel.add(previewRight);

        datePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dialogPanel.add(datePanel);
        dialogPanel.add(Box.createVerticalStrut(12));

        // === Fine preview section ===
        JTextArea dendaPreview = new JTextArea();
        dendaPreview.setFont(new Font("Consolas", Font.PLAIN, 11));
        dendaPreview.setEditable(false);
        dendaPreview.setBackground(new Color(248, 250, 252));
        dendaPreview.setRows(8);

        JScrollPane dendaScroll = new JScrollPane(dendaPreview);
        dendaScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            "💰 Kalkulasi Denda", 0, 0,
            new Font("Segoe UI", Font.BOLD, 12), TEXT_PRIMARY));
        dendaScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Update preview function
        Runnable updatePreview = () -> {
            java.util.Date selectedDate = dateModel.getDate();
            java.util.Calendar selCal = java.util.Calendar.getInstance();
            selCal.setTime(selectedDate);
            LocalDate tglDikembalikan = LocalDate.of(
                selCal.get(java.util.Calendar.YEAR),
                selCal.get(java.util.Calendar.MONTH) + 1,
                selCal.get(java.util.Calendar.DAY_OF_MONTH));

            StringBuilder sb = new StringBuilder();
            sb.append("Tanggal Pengembalian: ").append(tglDikembalikan).append("\n");
            sb.append("Batas Kembali       : ").append(batasKembali).append("\n\n");

            if (tglDikembalikan.isAfter(batasKembali)) {
                long hari = ChronoUnit.DAYS.between(batasKembali, tglDikembalikan);
                int est = PeminjamanController.hitungDenda(hari);
                sb.append("⚠️ TERLAMBAT ").append(hari).append(" HARI\n");
                sb.append("Kategori: ").append(PeminjamanController.getTierLabel(hari)).append("\n\n");
                sb.append(PeminjamanController.getInfoDenda(hari));
            } else if (tglDikembalikan.isEqual(batasKembali)) {
                sb.append("✅ TEPAT WAKTU - Tidak ada denda");
            } else {
                long sisa = ChronoUnit.DAYS.between(tglDikembalikan, batasKembali);
                sb.append("✅ LEBIH AWAL ").append(sisa).append(" hari - Tidak ada denda");
            }
            dendaPreview.setText(sb.toString());
            dendaPreview.setCaretPosition(0);
        };

        // Initial preview
        updatePreview.run();

        // Listen for date changes
        dateSpinner.addChangeListener(e -> updatePreview.run());

        dialogPanel.add(dendaScroll);

        // Show dialog
        int result = JOptionPane.showConfirmDialog(this, dialogPanel,
            "🔄 Pengembalian Buku", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            // Get selected date
            java.util.Date selectedDate = dateModel.getDate();
            java.util.Calendar selCal = java.util.Calendar.getInstance();
            selCal.setTime(selectedDate);
            LocalDate tglDikembalikan = LocalDate.of(
                selCal.get(java.util.Calendar.YEAR),
                selCal.get(java.util.Calendar.MONTH) + 1,
                selCal.get(java.util.Calendar.DAY_OF_MONTH));

            // Validasi tanggal tidak sebelum tanggal pinjam
            LocalDate tglPinjam = LocalDate.parse(tglPinjamStr);
            if (tglDikembalikan.isBefore(tglPinjam)) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ Tanggal pengembalian tidak boleh sebelum tanggal peminjaman!",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Process return with selected date
            int denda = peminjamanController.kembalikanBuku(idPeminjaman, tglDikembalikan);
            if (denda >= 0) {
                long hariTerlambat = 0;
                if (tglDikembalikan.isAfter(batasKembali)) {
                    hariTerlambat = ChronoUnit.DAYS.between(batasKembali, tglDikembalikan);
                }

                StringBuilder successMsg = new StringBuilder();
                successMsg.append("✅ Buku Berhasil Dikembalikan!\n\n");
                successMsg.append("Anggota     : ").append(namaAnggota).append("\n");
                successMsg.append("Buku        : ").append(judulBuku).append("\n");
                successMsg.append("Dikembalikan: ").append(tglDikembalikan).append("\n\n");

                if (denda > 0) {
                    successMsg.append("──────────────────────────\n");
                    successMsg.append("💰 DENDA KETERLAMBATAN\n");
                    successMsg.append("Terlambat  : ").append(hariTerlambat).append(" hari\n");
                    successMsg.append("Total Denda: Rp ").append(String.format("%,d", denda)).append("\n");
                    successMsg.append("──────────────────────────\n");
                    successMsg.append("\nSilakan bayar denda di kasir.");
                } else {
                    successMsg.append("✨ Tidak ada denda (tepat waktu)");
                    successMsg.append("\nTerima kasih telah mengembalikan tepat waktu!");
                }
                JOptionPane.showMessageDialog(this, successMsg.toString(),
                    denda > 0 ? "Pengembalian + Denda" : "Berhasil",
                    denda > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mengembalikan buku.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JLabel createInfoLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private void applyFilter() {
        String keyword = searchField.getText().trim();
        String filter = (String) filterCombo.getSelectedItem();

        List<Peminjaman> list;
        if (!keyword.isEmpty()) {
            list = peminjamanController.searchPeminjaman(keyword);
        } else {
            list = peminjamanController.getAllPeminjaman();
        }

        // Apply filter
        if (!"Semua".equals(filter)) {
            String statusFilter;
            switch (filter) {
                case "Dipinjam": statusFilter = "DIPINJAM"; break;
                case "Dikembalikan": statusFilter = "DIKEMBALIKAN"; break;
                case "Terlambat": statusFilter = "TERLAMBAT"; break;
                default: statusFilter = ""; break;
            }
            list.removeIf(p -> !p.getStatus().equals(statusFilter));
        }

        loadTableData(list);
    }

    public void refreshData() {
        refreshCombos();
        loadTableData(peminjamanController.getAllPeminjaman());
        kembalikanBtn.setEnabled(false);
    }

    private void refreshCombos() {
        anggotaCombo.removeAllItems();
        bukuCombo.removeAllItems();

        anggotaList = anggotaController.getAllAnggota();
        bukuList = bukuController.getBukuTersedia();

        for (Anggota a : anggotaList) {
            anggotaCombo.addItem(a.getNim() + " - " + a.getNama());
        }
        for (Buku b : bukuList) {
            bukuCombo.addItem(b.getJudul() + " (Stok: " + b.getJumlahStok() + ")");
        }
    }

    private void loadTableData(List<Peminjaman> peminjamanList) {
        tableModel.setRowCount(0);
        for (Peminjaman p : peminjamanList) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getNamaAnggota(),
                p.getJudulBuku(),
                p.getTanggalPinjam(),
                p.getTanggalKembali(),
                p.getTanggalDikembalikan() != null ? p.getTanggalDikembalikan() : "-",
                p.getStatus(),
                p.getDenda() > 0 ? String.format("%,d", p.getDenda()) : "0"
            });
        }
    }
}
