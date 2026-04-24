package com.perpustakaan.view;

import com.perpustakaan.model.UserSession;
import com.perpustakaan.view.panel.AnggotaPanel;
import com.perpustakaan.view.panel.BukuPanel;
import com.perpustakaan.view.panel.DashboardPanel;
import com.perpustakaan.view.panel.HubungiKamiPanel;
import com.perpustakaan.view.panel.PeminjamanPanel;
import com.perpustakaan.view.panel.RiwayatPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Frame utama aplikasi dengan dukungan akun admin dan demo.
 */
public class MainFrame extends JFrame {
    private static final Color SIDEBAR_BG = new Color(30, 41, 59);
    private static final Color SIDEBAR_HOVER = new Color(51, 65, 85);
    private static final Color SIDEBAR_ACTIVE = new Color(99, 102, 241);
    private static final Color CONTENT_BG = new Color(248, 250, 252);
    private static final Color TEXT_WHITE = new Color(248, 250, 252);
    private static final Color TEXT_GRAY = new Color(148, 163, 184);

    private final UserSession session;

    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JPanel sidebarPanel;
    private String activeMenu = "dashboard";

    private DashboardPanel dashboardPanel;
    private BukuPanel bukuPanel;
    private AnggotaPanel anggotaPanel;
    private PeminjamanPanel peminjamanPanel;
    private RiwayatPanel riwayatPanel;
    private HubungiKamiPanel hubungiKamiPanel;

    public MainFrame(UserSession session) {
        this.session = session;

        setTitle(session.isDemoMode()
                ? "Perpustakaan Zafarius Laia - Mode Demo"
                : "Perpustakaan Zafarius Laia - Sistem Manajemen");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(CONTENT_BG);

        dashboardPanel = new DashboardPanel(session);
        bukuPanel = new BukuPanel(session.isDemoMode());
        anggotaPanel = new AnggotaPanel(session.isDemoMode());
        peminjamanPanel = new PeminjamanPanel(session.isDemoMode());
        riwayatPanel = new RiwayatPanel();
        hubungiKamiPanel = new HubungiKamiPanel(session);

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(bukuPanel, "buku");
        contentPanel.add(anggotaPanel, "anggota");
        contentPanel.add(peminjamanPanel, "peminjaman");
        contentPanel.add(riwayatPanel, "riwayat");
        contentPanel.add(hubungiKamiPanel, "hubungi");

        sidebarPanel = createSidebar();

        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        showCard("dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(260, 0));

        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(51, 65, 85));
                g2.drawLine(20, getHeight() - 1, getWidth() - 20, getHeight() - 1);
                g2.dispose();
            }
        };
        headerPanel.setBackground(SIDEBAR_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel logoContent = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoContent.setOpaque(false);

        JLabel emojiLabel = new JLabel("\uD83D\uDCDA");
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        logoContent.add(emojiLabel);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Perpustakaan");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(TEXT_WHITE);
        textPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Zafarius Laia");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(TEXT_GRAY);
        textPanel.add(subtitleLabel);

        logoContent.add(textPanel);
        headerPanel.add(logoContent, BorderLayout.WEST);
        sidebar.add(headerPanel);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(createSectionLabel("MENU UTAMA"));
        sidebar.add(createMenuItem("\uD83D\uDCCA", "Dashboard", "dashboard"));
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(createMenuItem("\uD83D\uDCD6", "Kelola Buku", "buku"));
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(createMenuItem("\uD83D\uDC65", "Kelola Anggota", "anggota"));

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createSectionLabel("LAYANAN"));
        sidebar.add(createMenuItem("\uD83D\uDCDD", "Peminjaman", "peminjaman"));
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(createMenuItem("\uD83D\uDCCB", "Riwayat", "riwayat"));

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createSectionLabel("BANTUAN"));
        sidebar.add(createMenuItem("\u2709", "Hubungi Kami", "hubungi"));

        if (session.isDemoMode()) {
            sidebar.add(Box.createVerticalStrut(14));
            sidebar.add(createSidebarNotice(
                    "Mode demo aktif",
                    "Data perpustakaan hanya bisa dilihat."
            ));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(createUserPanel());

        return sidebar;
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel("  " + text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(TEXT_GRAY);
        label.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return label;
    }

    private JPanel createSidebarNotice(String title, String description) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(51, 65, 85));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 0, 20),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)
                )
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(TEXT_WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(4));

        JLabel descLabel = new JLabel("<html>" + description + "</html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(TEXT_GRAY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(descLabel);

        return card;
    }

    private JPanel createUserPanel() {
        JPanel userPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(51, 65, 85));
                g2.drawLine(20, 0, getWidth() - 20, 0);
                g2.dispose();
            }
        };
        userPanel.setBackground(SIDEBAR_BG);
        userPanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        userPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        userInfo.setOpaque(false);

        JLabel avatarLabel = new JLabel(session.getAvatarInitial()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SIDEBAR_ACTIVE);
                g2.fillOval(0, 0, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                String text = session.getAvatarInitial();
                g2.drawString(text, (36 - fm.stringWidth(text)) / 2, (36 + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(36, 36);
            }
        };
        userInfo.add(avatarLabel);

        JPanel userTextPanel = new JPanel();
        userTextPanel.setLayout(new BoxLayout(userTextPanel, BoxLayout.Y_AXIS));
        userTextPanel.setOpaque(false);

        JLabel userName = new JLabel(session.getDisplayName());
        userName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userName.setForeground(TEXT_WHITE);
        userTextPanel.add(userName);

        JLabel userRole = new JLabel(session.getRoleLabel());
        userRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        userRole.setForeground(TEXT_GRAY);
        userTextPanel.add(userRole);

        userInfo.add(userTextPanel);
        userPanel.add(userInfo, BorderLayout.WEST);

        JButton logoutBtn = new JButton("\u21A9") {
            private boolean hovered = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setToolTipText("Logout");
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hovered) {
                    g2.setColor(SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                }
                g2.setColor(TEXT_GRAY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("\u21A9", (getWidth() - fm.stringWidth("\u21A9")) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(36, 36);
            }
        };

        logoutBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    "Apakah Anda yakin ingin keluar dari sesi " + session.getDisplayName() + "?",
                    "Konfirmasi Logout",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (result == JOptionPane.YES_OPTION) {
                dispose();
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });

        userPanel.add(logoutBtn, BorderLayout.EAST);
        return userPanel;
    }

    private JPanel createMenuItem(String icon, String text, String cardName) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0)) {
            private boolean hovered = false;

            {
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        showCard(cardName);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean isActive = activeMenu.equals(cardName);
                if (isActive) {
                    g2.setColor(SIDEBAR_ACTIVE);
                    g2.fill(new RoundRectangle2D.Float(12, 2, getWidth() - 24, getHeight() - 4, 10, 10));
                } else if (hovered) {
                    g2.setColor(SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Float(12, 2, getWidth() - 24, getHeight() - 4, 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        item.setOpaque(false);
        item.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        item.add(iconLabel);

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textLabel.setForeground(TEXT_WHITE);
        item.add(textLabel);

        return item;
    }

    private void showCard(String cardName) {
        activeMenu = cardName;
        cardLayout.show(contentPanel, cardName);

        switch (cardName) {
            case "dashboard":
                dashboardPanel.refreshData();
                break;
            case "buku":
                bukuPanel.refreshData();
                break;
            case "anggota":
                anggotaPanel.refreshData();
                break;
            case "peminjaman":
                peminjamanPanel.refreshData();
                break;
            case "riwayat":
                riwayatPanel.refreshData();
                break;
            case "hubungi":
                hubungiKamiPanel.refreshData();
                break;
            default:
                break;
        }

        if (sidebarPanel != null) {
            sidebarPanel.repaint();
        }
    }
}
