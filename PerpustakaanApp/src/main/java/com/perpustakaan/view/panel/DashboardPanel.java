package com.perpustakaan.view.panel;

import com.perpustakaan.controller.AnggotaController;
import com.perpustakaan.controller.BukuController;
import com.perpustakaan.controller.PeminjamanController;
import com.perpustakaan.model.UserSession;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

/**
 * Panel dashboard dengan statistik utama aplikasi.
 */
public class DashboardPanel extends JPanel {
    private static final Color BG_COLOR = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color BLUE_ACCENT = new Color(59, 130, 246);
    private static final Color PURPLE_ACCENT = new Color(139, 92, 246);
    private static final Color EMERALD_ACCENT = new Color(16, 185, 129);
    private static final Color AMBER_ACCENT = new Color(245, 158, 11);
    private static final Color ROSE_ACCENT = new Color(244, 63, 94);
    private static final Color CYAN_ACCENT = new Color(6, 182, 212);

    private final UserSession session;
    private final BukuController bukuController;
    private final AnggotaController anggotaController;
    private final PeminjamanController peminjamanController;

    private JLabel totalBukuValue;
    private JLabel totalStokValue;
    private JLabel totalKategoriValue;
    private JLabel totalAnggotaValue;
    private JLabel peminjamanAktifValue;
    private JLabel terlambatValue;
    private JPanel chartContainer;

    public DashboardPanel(UserSession session) {
        this.session = session;
        this.bukuController = new BukuController();
        this.anggotaController = new AnggotaController();
        this.peminjamanController = new PeminjamanController();

        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headerTitle = new JLabel("Dashboard");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(TEXT_PRIMARY);
        headerPanel.add(headerTitle, BorderLayout.WEST);

        JLabel headerSubtitle = new JLabel("Selamat datang, " + session.getDisplayName() + "!");
        headerSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        headerSubtitle.setForeground(TEXT_SECONDARY);
        headerSubtitle.setHorizontalAlignment(SwingConstants.RIGHT);
        headerPanel.add(headerSubtitle, BorderLayout.EAST);

        mainContent.add(headerPanel);
        mainContent.add(Box.createVerticalStrut(16));

        mainContent.add(createNoticeCard(
                session.isDemoMode() ? "Mode demo aktif" : "Mode admin aktif",
                session.isDemoMode()
                        ? "Anda bisa melihat seluruh data, tetapi tombol ubah data dinonaktifkan. Jika ingin bertanya, menu Hubungi Kami tetap aktif."
                        : "Anda dapat mengelola buku, anggota, peminjaman, dan menerima pesan dari menu Hubungi Kami."
        ));
        mainContent.add(Box.createVerticalStrut(16));

        JPanel statsPanel1 = new JPanel(new GridLayout(1, 3, 16, 0));
        statsPanel1.setOpaque(false);
        statsPanel1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        statsPanel1.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalBukuValue = new JLabel("0");
        totalStokValue = new JLabel("0");
        totalKategoriValue = new JLabel("0");

        statsPanel1.add(createStatCard("Total Judul", totalBukuValue, "\uD83D\uDCDA", BLUE_ACCENT));
        statsPanel1.add(createStatCard("Total Stok", totalStokValue, "\uD83D\uDCE6", PURPLE_ACCENT));
        statsPanel1.add(createStatCard("Kategori", totalKategoriValue, "\uD83C\uDFF7", EMERALD_ACCENT));

        mainContent.add(statsPanel1);
        mainContent.add(Box.createVerticalStrut(16));

        JPanel statsPanel2 = new JPanel(new GridLayout(1, 3, 16, 0));
        statsPanel2.setOpaque(false);
        statsPanel2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        statsPanel2.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalAnggotaValue = new JLabel("0");
        peminjamanAktifValue = new JLabel("0");
        terlambatValue = new JLabel("0");

        statsPanel2.add(createStatCard("Total Anggota", totalAnggotaValue, "\uD83D\uDC65", CYAN_ACCENT));
        statsPanel2.add(createStatCard("Peminjaman Aktif", peminjamanAktifValue, "\uD83D\uDCDD", AMBER_ACCENT));
        statsPanel2.add(createStatCard("Terlambat", terlambatValue, "\u26A0", ROSE_ACCENT));

        mainContent.add(statsPanel2);
        mainContent.add(Box.createVerticalStrut(24));

        chartContainer = new JPanel(new GridLayout(1, 2, 16, 0));
        chartContainer.setOpaque(false);
        chartContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        chartContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContent.add(chartContainer);
        mainContent.add(Box.createVerticalStrut(24));

        JPanel bottomChartContainer = new JPanel(new BorderLayout());
        bottomChartContainer.setOpaque(false);
        bottomChartContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        bottomChartContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomChartContainer.setName("bottomChart");
        mainContent.add(bottomChartContainer);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(BG_COLOR);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createNoticeCard(String title, String description) {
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
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(4));

        JLabel descLabel = new JLabel("<html>" + description + "</html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(descLabel);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String emoji, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fill(new RoundRectangle2D.Float(2, 3, getWidth() - 2, getHeight() - 2, 16, 16));
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 16, 16));
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth() - 4, 4, 16, 16);
                g2.fillRect(0, 4, getWidth() - 4, 2);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(TEXT_SECONDARY);
        topRow.add(titleLabel, BorderLayout.WEST);

        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        topRow.add(emojiLabel, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        centerPanel.setOpaque(false);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(TEXT_PRIMARY);
        centerPanel.add(valueLabel);

        card.add(centerPanel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        int totalBuku = bukuController.getTotalBuku();
        int totalStok = bukuController.getTotalStok();
        int totalKategori = bukuController.getTotalKategori();
        int totalAnggota = anggotaController.getTotalAnggota();
        int peminjamanAktif = peminjamanController.getTotalPeminjamanAktif();
        int terlambat = peminjamanController.getTotalTerlambat();

        totalBukuValue.setText(String.valueOf(totalBuku));
        totalStokValue.setText(String.valueOf(totalStok));
        totalKategoriValue.setText(String.valueOf(totalKategori));
        totalAnggotaValue.setText(String.valueOf(totalAnggota));
        peminjamanAktifValue.setText(String.valueOf(peminjamanAktif));
        terlambatValue.setText(String.valueOf(terlambat));

        chartContainer.removeAll();
        chartContainer.add(createWrapperPanel(createBarChart(), "Jumlah Buku per Kategori"));
        chartContainer.add(createWrapperPanel(createPieChart(), "Distribusi Stok per Kategori"));

        JPanel mainContent = (JPanel) ((JScrollPane) getComponent(0)).getViewport().getView();
        for (Component comp : mainContent.getComponents()) {
            if (comp instanceof JPanel && "bottomChart".equals(comp.getName())) {
                JPanel bottomChart = (JPanel) comp;
                bottomChart.removeAll();
                bottomChart.add(createWrapperPanel(createLineChart(), "Buku Masuk per Bulan"), BorderLayout.CENTER);
                break;
            }
        }

        revalidate();
        repaint();
    }

    private JPanel createWrapperPanel(ChartPanel chartPanel, String title) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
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
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 10, 0));
        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(chartPanel, BorderLayout.CENTER);

        return wrapper;
    }

    private ChartPanel createBarChart() {
        Map<String, Integer> data = bukuController.getBukuPerKategori();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), "Jumlah", entry.getKey());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                null, null, "Jumlah", dataset,
                PlotOrientation.VERTICAL, false, true, false
        );

        styleChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, BLUE_ACCENT);
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.08);
        plot.getDomainAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 10));
        plot.getRangeAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 10));

        ChartPanel cp = new ChartPanel(chart);
        cp.setOpaque(false);
        return cp;
    }

    private ChartPanel createPieChart() {
        Map<String, Integer> data = bukuController.getStokPerKategori();
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(null, dataset, true, true, false);
        styleChart(chart);

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 10));
        plot.setLabelBackgroundPaint(new Color(255, 255, 255, 200));
        plot.setLabelShadowPaint(null);
        plot.setLabelOutlinePaint(null);

        Color[] pieColors = {
                BLUE_ACCENT, PURPLE_ACCENT, EMERALD_ACCENT, AMBER_ACCENT,
                new Color(236, 72, 153), new Color(14, 165, 233), new Color(168, 85, 247)
        };
        int i = 0;
        for (Object key : dataset.getKeys()) {
            plot.setSectionPaint((Comparable<?>) key, pieColors[i % pieColors.length]);
            i++;
        }

        ChartPanel cp = new ChartPanel(chart);
        cp.setOpaque(false);
        return cp;
    }

    private ChartPanel createLineChart() {
        Map<String, Integer> data = bukuController.getBukuPerBulan();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String[] bulanLabel = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            String key = entry.getKey();
            try {
                int monthIndex = Integer.parseInt(key.substring(5, 7)) - 1;
                String label = bulanLabel[monthIndex] + " " + key.substring(0, 4);
                dataset.addValue(entry.getValue(), "Buku Masuk", label);
            } catch (Exception e) {
                dataset.addValue(entry.getValue(), "Buku Masuk", key);
            }
        }

        JFreeChart chart = ChartFactory.createLineChart(
                null, null, "Jumlah", dataset,
                PlotOrientation.VERTICAL, false, true, false
        );

        styleChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, EMERALD_ACCENT);
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-4, -4, 8, 8));
        renderer.setSeriesShapesFilled(0, true);
        plot.getDomainAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 10));
        plot.getRangeAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 10));

        ChartPanel cp = new ChartPanel(chart);
        cp.setOpaque(false);
        return cp;
    }

    private void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.setBorderVisible(false);
        if (chart.getPlot() instanceof CategoryPlot) {
            CategoryPlot plot = (CategoryPlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setDomainGridlinesVisible(false);
            plot.setRangeGridlinePaint(new Color(226, 232, 240));
        }
    }
}
