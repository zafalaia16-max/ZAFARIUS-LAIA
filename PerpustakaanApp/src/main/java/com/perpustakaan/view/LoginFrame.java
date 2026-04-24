package com.perpustakaan.view;

import com.perpustakaan.model.UserSession;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Frame login aplikasi perpustakaan.
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton demoAccessButton;
    private JLabel statusLabel;
    private float animationAlpha = 0f;
    private Timer fadeInTimer;

    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color PRIMARY_DARK = new Color(79, 70, 229);
    private static final Color BG_GRADIENT_TOP = new Color(238, 242, 255);
    private static final Color BG_GRADIENT_BOTTOM = new Color(224, 231, 255);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color ERROR_COLOR = new Color(239, 68, 68);
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Color FIELD_BORDER = new Color(203, 213, 225);

    public LoginFrame() {
        setTitle("Perpustakaan - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 640);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        startFadeIn();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, BG_GRADIENT_TOP,
                        getWidth(), getHeight(), BG_GRADIENT_BOTTOM
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                g2d.setColor(PRIMARY);
                g2d.fillOval(-80, -80, 300, 300);
                g2d.fillOval(getWidth() - 150, getHeight() - 200, 350, 350);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                g2d.fillOval(getWidth() / 2 - 100, -50, 250, 250);

                g2d.dispose();
            }
        };
        setContentPane(mainPanel);

        JPanel cardPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, animationAlpha));

                g2d.setColor(new Color(0, 0, 0, 20));
                g2d.fill(new RoundRectangle2D.Float(4, 4, getWidth() - 4, getHeight() - 4, 30, 30));
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 2, getHeight() - 2, 30, 30));

                g2d.setColor(CARD_BG);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 6, getHeight() - 6, 24, 24));
                g2d.dispose();
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setPreferredSize(new Dimension(450, 600));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 45, 40, 50));

        JLabel iconLabel = new JLabel("\uD83D\uDCDA") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(238, 242, 255));
                g2d.fillOval(0, 0, 64, 64);
                g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
                FontMetrics fm = g2d.getFontMetrics();
                String text = "\uD83D\uDCDA";
                int x = (64 - fm.stringWidth(text)) / 2;
                int y = (64 + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(text, x, y);
                g2d.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(64, 64);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(iconLabel);
        contentPanel.add(Box.createVerticalStrut(20));

        JLabel titleLabel = new JLabel("Selamat Datang");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(4));

        JLabel subtitleLabel = new JLabel("Masuk ke Sistem Perpustakaan");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(subtitleLabel);
        contentPanel.add(Box.createVerticalStrut(14));

        JPanel heroPanel = createHeroPanel();
        heroPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(heroPanel);
        contentPanel.add(Box.createVerticalStrut(26));

        contentPanel.add(createFieldTitle("Username"));
        contentPanel.add(Box.createVerticalStrut(6));
        usernameField = createStyledTextField("Masukkan username");
        contentPanel.add(usernameField);
        contentPanel.add(Box.createVerticalStrut(18));

        contentPanel.add(createFieldTitle("Password"));
        contentPanel.add(Box.createVerticalStrut(6));
        passwordField = createStyledPasswordField("Masukkan password");
        contentPanel.add(passwordField);
        contentPanel.add(Box.createVerticalStrut(14));

        contentPanel.add(createLoginInfoPanel());
        contentPanel.add(Box.createVerticalStrut(10));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(ERROR_COLOR);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createVerticalStrut(10));

        loginButton = createLoginButton();
        loginButton.addActionListener(e -> doLogin());
        contentPanel.add(loginButton);
        contentPanel.add(Box.createVerticalStrut(10));

        demoAccessButton = createSecondaryButton("Masuk Demo Sekarang");
        demoAccessButton.addActionListener(e -> loginWithPreset("demo", "demo123"));
        contentPanel.add(demoAccessButton);
        contentPanel.add(Box.createVerticalStrut(16));

        JLabel footerLabel = new JLabel("\u00A9 2026 Perpustakaan Zafarius Laia");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(148, 163, 184));
        footerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(footerLabel);

        cardPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(cardPanel);

        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel createHeroPanel() {
        JPanel heroPanel = new JPanel();
        heroPanel.setLayout(new BoxLayout(heroPanel, BoxLayout.Y_AXIS));
        heroPanel.setBackground(new Color(238, 242, 255));
        heroPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(199, 210, 254), 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        heroPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JLabel title = new JLabel("Demo siap dibuka");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroPanel.add(title);
        heroPanel.add(Box.createVerticalStrut(4));

        JLabel desc = new JLabel("<html>Gunakan akun demo untuk melihat tampilan aplikasi dengan cepat. " +
                "Setelah masuk, menu <b>Hubungi Kami</b> tetap aktif jika Anda ingin bertanya atau mengirim masukan.</html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(TEXT_SECONDARY);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroPanel.add(desc);

        return heroPanel;
    }

    private JLabel createFieldTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton createLoginButton() {
        JButton button = new JButton("Masuk") {
            private boolean hovered = false;
            private boolean pressed = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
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
                        pressed = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        pressed = true;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressed = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bgColor = pressed ? new Color(67, 56, 202) : (hovered ? PRIMARY_DARK : PRIMARY);
                g2d.setColor(bgColor);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));

                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        button.setPreferredSize(new Dimension(320, 44));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text) {
            private boolean hovered = false;
            private boolean pressed = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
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
                        pressed = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        pressed = true;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressed = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bgColor = pressed
                        ? new Color(224, 231, 255)
                        : (hovered ? new Color(238, 242, 255) : Color.WHITE);
                g2d.setColor(bgColor);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2d.setColor(new Color(199, 210, 254));
                g2d.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12));

                g2d.setColor(PRIMARY_DARK);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        button.setPreferredSize(new Dimension(320, 42));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private JPanel createLoginInfoPanel() {
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(248, 250, 252));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));

        JLabel titleLabel = new JLabel("Akun Tersedia");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(4));

        JLabel adminLabel = new JLabel("Admin: zafarius / zafarius123");
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        adminLabel.setForeground(TEXT_SECONDARY);
        adminLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(adminLabel);

        JLabel demoLabel = new JLabel("Demo: demo / demo123 (hanya lihat data)");
        demoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        demoLabel.setForeground(TEXT_SECONDARY);
        demoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(demoLabel);
        infoPanel.add(Box.createVerticalStrut(6));

        JLabel tipLabel = new JLabel("<html>Tip: klik <b>Masuk Demo Sekarang</b> jika Anda hanya ingin membuka tampilan demo.</html>");
        tipLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tipLabel.setForeground(TEXT_SECONDARY);
        tipLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(tipLabel);

        return infoPanel;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(148, 163, 184));
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    g2.drawString(placeholder, getInsets().left, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleTextField(field);
        return field;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(148, 163, 184));
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    g2.drawString(placeholder, getInsets().left, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleTextField(field);
        return field;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        field.setPreferredSize(new Dimension(320, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY, 2, true),
                        BorderFactory.createEmptyBorder(9, 13, 9, 13)
                ));
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
                field.repaint();
            }
        });
    }

    private UserSession authenticate(String username, String password) {
        if ("zafarius".equals(username) && "zafarius123".equals(password)) {
            return new UserSession("zafarius", "Admin Zafarius", "Administrator", false);
        }

        if ("demo".equals(username) && "demo123".equals(password)) {
            return new UserSession("demo", "Pengguna Demo", "Demo / Read Only", true);
        }

        return null;
    }

    private void loginWithPreset(String username, String password) {
        usernameField.setText(username);
        passwordField.setText(password);
        doLogin();
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setForeground(ERROR_COLOR);
            statusLabel.setText("Username dan password harus diisi.");
            shakeComponent(loginButton);
            return;
        }

        UserSession session = authenticate(username, password);
        if (session != null) {
            statusLabel.setForeground(SUCCESS_COLOR);
            statusLabel.setText(session.isDemoMode()
                    ? "Login demo berhasil. Membuka demo interaktif..."
                    : "Login berhasil. Membuka aplikasi...");
            loginButton.setEnabled(false);
            if (demoAccessButton != null) {
                demoAccessButton.setEnabled(false);
            }

            Timer timer = new Timer(800, e -> {
                dispose();
                MainFrame mainFrame = new MainFrame(session);
                mainFrame.setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            statusLabel.setForeground(ERROR_COLOR);
            statusLabel.setText("Username atau password salah.");
            shakeComponent(loginButton);
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    private void shakeComponent(JComponent comp) {
        final Point originalLocation = comp.getLocation();
        final int[] shakeOffset = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        final int[] index = {0};
        Timer shakeTimer = new Timer(40, null);
        shakeTimer.addActionListener(e -> {
            if (index[0] < shakeOffset.length) {
                comp.setLocation(originalLocation.x + shakeOffset[index[0]], originalLocation.y);
                index[0]++;
            } else {
                comp.setLocation(originalLocation);
                shakeTimer.stop();
            }
        });
        shakeTimer.start();
    }

    private void startFadeIn() {
        fadeInTimer = new Timer(16, e -> {
            animationAlpha += 0.05f;
            if (animationAlpha >= 1f) {
                animationAlpha = 1f;
                fadeInTimer.stop();
            }
            repaint();
        });
        fadeInTimer.start();
    }
}
