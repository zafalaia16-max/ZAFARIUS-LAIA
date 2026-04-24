package com.perpustakaan.view.panel;

import com.perpustakaan.controller.BukuController;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Panel Riwayat Aktivitas
 */
public class RiwayatPanel extends JPanel {
    private BukuController controller;
    private DefaultTableModel tableModel;
    private JTable table;

    private static final Color BG_COLOR = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color TABLE_STRIPE = new Color(249, 250, 251);
    private static final Color TABLE_HOVER = new Color(238, 242, 255);

    // Badge colors
    private static final Color BADGE_TAMBAH = new Color(16, 185, 129);
    private static final Color BADGE_EDIT = new Color(245, 158, 11);
    private static final Color BADGE_HAPUS = new Color(239, 68, 68);
    private static final Color BADGE_PINJAM = new Color(59, 130, 246);
    private static final Color BADGE_KEMBALI = new Color(139, 92, 246);

    public RiwayatPanel() {
        controller = new BukuController();
        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        // Top section: header + badges (fixed height)
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headerTitle = new JLabel("📋 Riwayat Aktivitas");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(TEXT_PRIMARY);
        headerPanel.add(headerTitle, BorderLayout.WEST);

        JLabel headerSubtitle = new JLabel("Catatan semua perubahan data");
        headerSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSubtitle.setForeground(TEXT_SECONDARY);
        headerSubtitle.setHorizontalAlignment(SwingConstants.RIGHT);
        headerPanel.add(headerSubtitle, BorderLayout.EAST);

        topSection.add(headerPanel);
        topSection.add(Box.createVerticalStrut(20));

        // Summary cards
        JPanel summaryPanel = new JPanel(new GridLayout(1, 5, 12, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        summaryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryPanel.add(createBadgeInfo("TAMBAH", "Data Ditambahkan", BADGE_TAMBAH));
        summaryPanel.add(createBadgeInfo("EDIT", "Data Diperbarui", BADGE_EDIT));
        summaryPanel.add(createBadgeInfo("HAPUS", "Data Dihapus", BADGE_HAPUS));
        summaryPanel.add(createBadgeInfo("PINJAM", "Buku Dipinjam", BADGE_PINJAM));
        summaryPanel.add(createBadgeInfo("KEMBALI", "Buku Dikembalikan", BADGE_KEMBALI));

        topSection.add(summaryPanel);
        topSection.add(Box.createVerticalStrut(20));

        add(topSection, BorderLayout.NORTH);

        // Table card - fills remaining space (responsive)
        JPanel tableCard = new JPanel(new BorderLayout()) {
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
        tableCard.setOpaque(false);
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel tableTitle = new JLabel("Log Aktivitas Terbaru");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableTitle.setForeground(TEXT_PRIMARY);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        tableCard.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"Aksi", "Detail", "Tanggal & Waktu"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(TABLE_HOVER);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Header style
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        header.setPreferredSize(new Dimension(0, 40));

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(0).setMaxWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(350);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);

        // Custom renderer for Aksi column (badges)
        table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setOpaque(true);

                String aksi = value != null ? value.toString() : "";
                switch (aksi) {
                    case "TAMBAH":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(220, 252, 231));
                        label.setForeground(new Color(22, 101, 52));
                        break;
                    case "EDIT":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(254, 249, 195));
                        label.setForeground(new Color(133, 77, 14));
                        break;
                    case "HAPUS":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(254, 226, 226));
                        label.setForeground(new Color(153, 27, 27));
                        break;
                    case "PINJAM":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(219, 234, 254));
                        label.setForeground(new Color(30, 64, 175));
                        break;
                    case "KEMBALI":
                        label.setBackground(isSelected ? TABLE_HOVER : new Color(237, 233, 254));
                        label.setForeground(new Color(91, 33, 182));
                        break;
                    default:
                        label.setBackground(isSelected ? TABLE_HOVER : Color.WHITE);
                        label.setForeground(TEXT_PRIMARY);
                }
                label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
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
        table.getColumnModel().getColumn(1).setCellRenderer(defaultRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(defaultRenderer);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));
        tableScroll.getViewport().setBackground(Color.WHITE);

        tableCard.add(tableScroll, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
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
                // Left color bar
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 4, getHeight() - 4, 12, 12);
                g2.fillRect(4, 0, 4, getHeight() - 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Dot indicator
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

    public void refreshData() {
        tableModel.setRowCount(0);
        List<String[]> riwayatList = controller.getRiwayat();
        for (String[] r : riwayatList) {
            tableModel.addRow(r);
        }
    }
}
