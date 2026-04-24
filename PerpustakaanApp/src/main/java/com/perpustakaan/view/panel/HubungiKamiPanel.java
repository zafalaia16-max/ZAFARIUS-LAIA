package com.perpustakaan.view.panel;

import com.perpustakaan.controller.PesanKontakController;
import com.perpustakaan.model.PesanKontak;
import com.perpustakaan.model.UserSession;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.geom.RoundRectangle2D;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Panel form Hubungi Kami.
 */
public class HubungiKamiPanel extends JPanel {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final String SUPPORT_EMAIL = "zafalaia16@gmail.com";
    private static final String SUPPORT_PHONE = "081363397818";
    private static final String SUPPORT_HOURS = "Senin - Jumat, 08.00 - 17.00 WIB";
    private static final String SUPPORT_RESPONSE = "Respons awal maksimal 1 x 24 jam kerja";

    private static final Color BG_COLOR = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PRIMARY = new Color(99, 102, 241);
    private static final Color PRIMARY_SOFT = new Color(238, 242, 255);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Color FIELD_BORDER = new Color(203, 213, 225);
    private static final Color SOFT_BORDER = new Color(226, 232, 240);

    private final UserSession session;
    private final PesanKontakController controller;

    private JTextField namaField;
    private JTextField emailField;
    private JTextField subjekField;
    private JTextArea pesanArea;
    private JLabel statusInfoLabel;
    private JLabel counterLabel;
    private JButton kirimBtn;
    private JButton resetBtn;
    private boolean counterListenerAttached;

    public HubungiKamiPanel(UserSession session) {
        this.session = session;
        this.controller = new PesanKontakController();

        setBackground(BG_COLOR);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        initComponents();
        resetForm();
    }

    private void initComponents() {
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel("Hubungi Kami");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel subtitleLabel = new JLabel("Kirim pertanyaan, saran, atau laporan kendala");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        headerPanel.add(subtitleLabel, BorderLayout.EAST);

        mainContent.add(headerPanel);
        mainContent.add(Box.createVerticalStrut(18));
        mainContent.add(createHeroCard());
        mainContent.add(Box.createVerticalStrut(18));

        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        contentGrid.setOpaque(false);
        contentGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 560));

        contentGrid.add(createInfoCard());
        contentGrid.add(createFormCard());

        mainContent.add(contentGrid);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeroCard() {
        JPanel card = createCardPanel();
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel title = new JLabel(session.isDemoMode()
                ? "Demo tetap bisa dibuka dan tetap bisa menghubungi admin"
                : "Tim support siap menerima pesan dari aplikasi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(6));

        JLabel desc = new JLabel("<html>" +
                (session.isDemoMode()
                        ? "Mode demo tetap aman untuk dilihat karena data tidak dapat diubah, tetapi pertanyaan, saran, dan permintaan demo lanjutan masih bisa dikirim lewat tombol cepat maupun form."
                        : "Gunakan panel ini untuk menerima pertanyaan pengguna, mencatat kebutuhan support, atau menampung saran pengembangan berikutnya.") +
                "</html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(TEXT_SECONDARY);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(desc);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createInfoCard() {
        JPanel card = createCardPanel();
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel title = new JLabel("Bantuan dan Dukungan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(8));

        JLabel desc = new JLabel("<html>Kami siap membantu jika ada pertanyaan soal aplikasi, " +
                "kendala penggunaan, atau masukan untuk pengembangan berikutnya.</html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setForeground(TEXT_SECONDARY);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(desc);
        content.add(Box.createVerticalStrut(18));

        content.add(createInfoRow("Email", SUPPORT_EMAIL));
        content.add(Box.createVerticalStrut(12));
        content.add(createInfoRow("Telepon", SUPPORT_PHONE));
        content.add(Box.createVerticalStrut(12));
        content.add(createInfoRow("Jam Layanan", SUPPORT_HOURS));
        content.add(Box.createVerticalStrut(18));

        JPanel notice = new JPanel();
        notice.setLayout(new BoxLayout(notice, BoxLayout.Y_AXIS));
        notice.setBackground(PRIMARY_SOFT);
        notice.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(199, 210, 254), 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        notice.setAlignmentX(Component.LEFT_ALIGNMENT);
        notice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel noticeTitle = new JLabel(session.isDemoMode() ? "Mode demo tetap bisa kirim pesan" : "Pesan akan tersimpan di sistem");
        noticeTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        noticeTitle.setForeground(TEXT_PRIMARY);
        noticeTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        notice.add(noticeTitle);
        notice.add(Box.createVerticalStrut(6));

        JLabel noticeBody = new JLabel("<html>" +
                (session.isDemoMode()
                        ? "Akun demo tidak bisa mengubah data perpustakaan, tetapi masih bisa mengirim pertanyaan lewat form ini."
                        : "Gunakan form ini untuk mencatat kebutuhan support atau masukan dari pengguna.") +
                "</html>");
        noticeBody.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        noticeBody.setForeground(TEXT_SECONDARY);
        noticeBody.setAlignmentX(Component.LEFT_ALIGNMENT);
        notice.add(noticeBody);

        content.add(notice);
        content.add(Box.createVerticalStrut(18));

        JLabel actionTitle = new JLabel("Aksi Cepat");
        actionTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        actionTitle.setForeground(TEXT_PRIMARY);
        actionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(actionTitle);
        content.add(Box.createVerticalStrut(10));

        JPanel actionGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        actionGrid.setOpaque(false);
        actionGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        actionGrid.add(createQuickActionButton(
                "Buka Email",
                PRIMARY,
                Color.WHITE,
                PRIMARY,
                this::openSupportMail
        ));
        actionGrid.add(createQuickActionButton(
                "Salin Email",
                Color.WHITE,
                PRIMARY,
                new Color(199, 210, 254),
                () -> copyToClipboard("Email support", SUPPORT_EMAIL)
        ));
        actionGrid.add(createQuickActionButton(
                "Salin Telepon",
                Color.WHITE,
                TEXT_PRIMARY,
                SOFT_BORDER,
                () -> copyToClipboard("Nomor telepon", SUPPORT_PHONE)
        ));
        actionGrid.add(createQuickActionButton(
                "Isi Template Demo",
                new Color(236, 253, 245),
                new Color(4, 120, 87),
                new Color(167, 243, 208),
                this::applyDemoTemplate
        ));
        content.add(actionGrid);
        content.add(Box.createVerticalStrut(14));

        statusInfoLabel = new JLabel(" ");
        statusInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(statusInfoLabel);
        content.add(Box.createVerticalStrut(14));

        JPanel responseCard = new JPanel();
        responseCard.setLayout(new BoxLayout(responseCard, BoxLayout.Y_AXIS));
        responseCard.setBackground(new Color(248, 250, 252));
        responseCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_BORDER, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        responseCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        responseCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JLabel responseTitle = new JLabel("Komitmen Tindak Lanjut");
        responseTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        responseTitle.setForeground(TEXT_PRIMARY);
        responseTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        responseCard.add(responseTitle);
        responseCard.add(Box.createVerticalStrut(6));

        JLabel responseBody = new JLabel("<html>" + SUPPORT_RESPONSE +
                "<br>Gunakan subjek yang jelas agar admin lebih cepat menindaklanjuti.</html>");
        responseBody.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        responseBody.setForeground(TEXT_SECONDARY);
        responseBody.setAlignmentX(Component.LEFT_ALIGNMENT);
        responseCard.add(responseBody);
        content.add(responseCard);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFormCard() {
        JPanel card = createCardPanel();
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel formTitle = new JLabel("Form Hubungi Kami");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(TEXT_PRIMARY);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(formTitle);
        content.add(Box.createVerticalStrut(6));

        JLabel formDesc = new JLabel("<html>Pilih template cepat jika Anda ingin mengirim pertanyaan demo, " +
                "laporan kendala, atau saran fitur tanpa mengetik dari nol.</html>");
        formDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formDesc.setForeground(TEXT_SECONDARY);
        formDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(formDesc);
        content.add(Box.createVerticalStrut(14));
        content.add(createTemplatePanel());
        content.add(Box.createVerticalStrut(14));

        JPanel row1 = new JPanel(new GridLayout(1, 2, 12, 0));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        namaField = createLimitedField(100);
        emailField = createLimitedField(100);

        row1.add(createFieldGroup("Nama", namaField));
        row1.add(createFieldGroup("Email", emailField));
        content.add(row1);
        content.add(Box.createVerticalStrut(12));

        subjekField = createLimitedField(120);
        JPanel subjectGroup = createFieldGroup("Subjek", subjekField);
        subjectGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
        subjectGroup.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        content.add(subjectGroup);
        content.add(Box.createVerticalStrut(12));

        pesanArea = new JTextArea(8, 20);
        pesanArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pesanArea.setLineWrap(true);
        pesanArea.setWrapStyleWord(true);
        pesanArea.setBackground(FIELD_BG);
        pesanArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        ((AbstractDocument) pesanArea.getDocument()).setDocumentFilter(createLengthFilter(1000));
        attachCounterListener();

        JScrollPane pesanScroll = new JScrollPane(pesanArea);
        pesanScroll.setBorder(BorderFactory.createLineBorder(FIELD_BORDER, 1, true));
        pesanScroll.setBackground(FIELD_BG);
        pesanScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        pesanScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        pesanScroll.setPreferredSize(new Dimension(0, 180));

        JPanel pesanGroup = new JPanel();
        pesanGroup.setLayout(new BoxLayout(pesanGroup, BoxLayout.Y_AXIS));
        pesanGroup.setOpaque(false);
        pesanGroup.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pesanLabel = new JLabel("Pesan");
        pesanLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        pesanLabel.setForeground(TEXT_SECONDARY);
        pesanLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pesanGroup.add(pesanLabel);
        pesanGroup.add(Box.createVerticalStrut(4));
        pesanGroup.add(pesanScroll);

        content.add(pesanGroup);
        content.add(Box.createVerticalStrut(10));

        JPanel metaRow = new JPanel(new BorderLayout(8, 0));
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JLabel helperLabel = new JLabel("Pesan minimal 10 karakter agar detail kebutuhan Anda lebih jelas.");
        helperLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        helperLabel.setForeground(TEXT_SECONDARY);
        metaRow.add(helperLabel, BorderLayout.WEST);

        counterLabel = new JLabel("0/1000 karakter");
        counterLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        counterLabel.setForeground(TEXT_SECONDARY);
        metaRow.add(counterLabel, BorderLayout.EAST);

        content.add(metaRow);
        content.add(Box.createVerticalStrut(14));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        kirimBtn = createStyledButton("Kirim Pesan", PRIMARY, Color.WHITE);
        resetBtn = createStyledButton("Reset Form", new Color(100, 116, 139), Color.WHITE);

        kirimBtn.addActionListener(e -> doKirim());
        resetBtn.addActionListener(e -> resetForm());

        buttonRow.add(kirimBtn);
        buttonRow.add(resetBtn);
        content.add(buttonRow);
        content.add(Box.createVerticalStrut(8));

        JLabel footerLabel = new JLabel("Form ini menyimpan pesan ke sistem lokal agar mudah ditindaklanjuti.");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(TEXT_SECONDARY);
        footerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(footerLabel);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTemplatePanel() {
        JPanel templatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        templatePanel.setOpaque(false);
        templatePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        templatePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        templatePanel.add(createTemplateButton("Minta Demo", this::applyDemoTemplate));
        templatePanel.add(createTemplateButton("Lapor Kendala", () -> applyTemplate(
                "Laporan kendala aplikasi perpustakaan",
                "Halo tim support,\n\nSaya menemukan kendala berikut saat menggunakan aplikasi:\n- Halaman/menu:\n- Langkah yang dilakukan:\n- Hasil yang muncul:\n\nMohon bantu tindak lanjutnya."
        )));
        templatePanel.add(createTemplateButton("Saran Fitur", () -> applyTemplate(
                "Saran pengembangan fitur perpustakaan",
                "Halo tim support,\n\nSaya memiliki usulan pengembangan fitur berikut:\n- Kebutuhan:\n- Manfaat:\n- Catatan tambahan:\n\nTerima kasih."
        )));

        return templatePanel;
    }

    private JPanel createCardPanel() {
        return new JPanel(new BorderLayout()) {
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
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 11));
        labelComp.setForeground(TEXT_SECONDARY);
        labelComp.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(labelComp);

        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        valueComp.setForeground(TEXT_PRIMARY);
        valueComp.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(valueComp);

        return row;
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

        group.add(field);
        return group;
    }

    private JTextField createLimitedField(int maxLength) {
        JTextField field = new JTextField();
        ((AbstractDocument) field.getDocument()).setDocumentFilter(createLengthFilter(maxLength));
        return field;
    }

    private DocumentFilter createLengthFilter(int maxLength) {
        return new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) {
                    return;
                }
                String sanitized = sanitizeInput(string);
                if (fb.getDocument().getLength() + sanitized.length() <= maxLength) {
                    super.insertString(fb, offset, sanitized, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) {
                    super.replace(fb, offset, length, null, attrs);
                    return;
                }
                String sanitized = sanitizeInput(text);
                if (fb.getDocument().getLength() - length + sanitized.length() <= maxLength) {
                    super.replace(fb, offset, length, sanitized, attrs);
                }
            }
        };
    }

    private JButton createQuickActionButton(String text, Color bgColor, Color fgColor, Color borderColor, Runnable action) {
        JButton button = new JButton(text) {
            private boolean hovered = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fillColor = bgColor;
                if (hovered) {
                    fillColor = Color.WHITE.equals(bgColor) ? new Color(248, 250, 252) : bgColor.darker();
                }

                g2.setColor(fillColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12));

                g2.setColor(fgColor);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        button.setPreferredSize(new Dimension(150, 38));
        button.addActionListener(e -> action.run());
        return button;
    }

    private JButton createTemplateButton(String text, Runnable action) {
        JButton button = createQuickActionButton(
                text,
                new Color(248, 250, 252),
                TEXT_PRIMARY,
                SOFT_BORDER,
                action
        );
        button.setPreferredSize(new Dimension(128, 32));
        return button;
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text) {
            private boolean hovered = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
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
        button.setPreferredSize(new Dimension(140, 34));
        return button;
    }

    private void doKirim() {
        if (!validateForm()) {
            return;
        }

        PesanKontak pesanKontak = new PesanKontak();
        pesanKontak.setNama(namaField.getText().trim());
        pesanKontak.setEmail(emailField.getText().trim());
        pesanKontak.setSubjek(subjekField.getText().trim());
        pesanKontak.setPesan(pesanArea.getText().trim());
        pesanKontak.setUsernamePengirim(session.getUsername());
        pesanKontak.setTipeAkun(session.isDemoMode() ? "DEMO" : "ADMIN");

        if (controller.simpanPesan(pesanKontak)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pesan Anda berhasil dikirim dan tersimpan di sistem.\nKami akan menindaklanjuti secepatnya.",
                    "Pesan Terkirim",
                    JOptionPane.INFORMATION_MESSAGE
            );
            resetForm();
            setStatusInfo("Pesan berhasil dikirim. Admin bisa menindaklanjuti dari data yang tersimpan.", SUCCESS);
        } else {
            setStatusInfo("Pesan belum berhasil dikirim. Silakan coba lagi beberapa saat.", WARNING);
            JOptionPane.showMessageDialog(
                    this,
                    "Pesan belum berhasil dikirim. Silakan coba lagi.",
                    "Gagal Mengirim",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private boolean validateForm() {
        String nama = namaField.getText().trim();
        String email = emailField.getText().trim();
        String subjek = subjekField.getText().trim();
        String pesan = pesanArea.getText().trim();

        if (nama.length() < 2) {
            JOptionPane.showMessageDialog(this, "Nama minimal 2 karakter.", "Validasi", JOptionPane.WARNING_MESSAGE);
            namaField.requestFocus();
            return false;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            JOptionPane.showMessageDialog(this, "Format email belum valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return false;
        }
        if (subjek.length() < 3) {
            JOptionPane.showMessageDialog(this, "Subjek minimal 3 karakter.", "Validasi", JOptionPane.WARNING_MESSAGE);
            subjekField.requestFocus();
            return false;
        }
        if (pesan.length() < 10) {
            JOptionPane.showMessageDialog(this, "Pesan minimal 10 karakter.", "Validasi", JOptionPane.WARNING_MESSAGE);
            pesanArea.requestFocus();
            return false;
        }
        return true;
    }

    private void resetForm() {
        namaField.setText(session.getDisplayName());
        emailField.setText("");
        subjekField.setText("");
        pesanArea.setText("");
        updateCounter();
        setStatusInfo(
                session.isDemoMode()
                        ? "Mode demo tetap dapat menghubungi admin. Pilih aksi cepat atau isi form di kanan."
                        : "Kontak aktif. Gunakan aksi cepat atau isi form untuk menyimpan kebutuhan support.",
                PRIMARY
        );
        subjekField.requestFocus();
    }

    private void applyDemoTemplate() {
        applyTemplate(
                "Permintaan demo aplikasi perpustakaan",
                "Halo tim support,\n\nSaya ingin meminta penjelasan atau demo lanjutan untuk aplikasi perpustakaan.\n" +
                        "Bagian yang ingin saya lihat lebih detail:\n- Login / dashboard\n- Pengelolaan buku dan anggota\n- Peminjaman / pengembalian\n- Kebutuhan lainnya\n\nTerima kasih."
        );
    }

    private void applyTemplate(String subject, String body) {
        subjekField.setText(subject);
        pesanArea.setText(body);
        updateCounter();
        setStatusInfo("Template pesan sudah diisikan. Silakan sesuaikan detailnya sebelum dikirim.", PRIMARY);
        if (emailField.getText().trim().isEmpty()) {
            emailField.requestFocus();
        } else {
            pesanArea.requestFocus();
            pesanArea.setCaretPosition(pesanArea.getText().length());
        }
    }

    private void openSupportMail() {
        if (!EMAIL_PATTERN.matcher(SUPPORT_EMAIL).matches()) {
            copyToClipboard("Kontak support", SUPPORT_EMAIL);
            JOptionPane.showMessageDialog(
                    this,
                    "Kontak support tidak menggunakan format email lengkap.\n" +
                            "Nilai kontak sudah disalin:\n" + SUPPORT_EMAIL,
                    "Info Kontak",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String subject = subjekField.getText().trim().isEmpty()
                ? "Pertanyaan Aplikasi Perpustakaan"
                : subjekField.getText().trim();
        String body = pesanArea.getText().trim().isEmpty()
                ? "Halo tim support,\n\nSaya ingin bertanya terkait aplikasi perpustakaan."
                : pesanArea.getText().trim();

        try {
            String mailto = "mailto:" + SUPPORT_EMAIL +
                    "?subject=" + encodeMailComponent(subject) +
                    "&body=" + encodeMailComponent(body);

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.MAIL)) {
                Desktop.getDesktop().mail(new URI(mailto));
                setStatusInfo("Aplikasi email berhasil dibuka untuk menghubungi support.", SUCCESS);
                return;
            }
        } catch (Exception e) {
            // Fallback ke salin email jika mail client tidak tersedia.
        }

        copyToClipboard("Email support", SUPPORT_EMAIL);
        JOptionPane.showMessageDialog(
                this,
                "Aplikasi email tidak tersedia. Alamat email support sudah disalin:\n" + SUPPORT_EMAIL,
                "Info Kontak",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void copyToClipboard(String label, String value) {
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(value), null);
            setStatusInfo(label + " berhasil disalin ke clipboard.", SUCCESS);
        } catch (IllegalStateException e) {
            setStatusInfo("Clipboard sedang digunakan aplikasi lain. Silakan coba lagi.", WARNING);
        }
    }

    private String encodeMailComponent(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private void setStatusInfo(String message, Color color) {
        if (statusInfoLabel != null) {
            statusInfoLabel.setForeground(color);
            statusInfoLabel.setText(message);
        }
    }

    private void updateCounter() {
        if (counterLabel != null && pesanArea != null) {
            int length = pesanArea.getText().length();
            counterLabel.setText(length + "/1000 karakter");
            counterLabel.setForeground(length >= 900 ? WARNING : TEXT_SECONDARY);
        }
    }

    private void attachCounterListener() {
        if (pesanArea == null || counterListenerAttached) {
            return;
        }

        pesanArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateCounter();
            }
        });
        counterListenerAttached = true;
    }

    private String sanitizeInput(String input) {
        String sanitized = input.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]", "");
        sanitized = sanitized.replaceAll("<[^>]*>", "");
        sanitized = sanitized.replace(";", "");
        return sanitized;
    }

    public void refreshData() {
        if (pesanArea != null && counterLabel != null) {
            updateCounter();
        }
        repaint();
    }
}
