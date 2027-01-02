package com.oasis.exam;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExamFrame extends JFrame {
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_PROFILE = "PROFILE";
    private static final String CARD_EXAM = "EXAM";
    private static final String CARD_RESULT = "RESULT";

    private static final String[] DURATION_LABELS = {
            "30 minutes (Standard)",
            "10 minutes",
            "1 minute (Quick Demo)"
    };
    private static final int[] DURATION_MINUTES = {30, 10, 1};

    private final Map<String, Student> students = new LinkedHashMap<>();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);

    private Student currentStudent;
    private ExamSession session;
    private int currentQuestionIndex;
    private String currentCard = CARD_LOGIN;
    private Timer countdownTimer;

    // Login widgets
    private final JTextField loginUserField = new JTextField(20);
    private final JPasswordField loginPassField = new JPasswordField(20);
    private final JLabel loginErrorLabel = new JLabel(" ");

    // Profile widgets
    private final JLabel profileWelcomeLabel = new JLabel();
    private final JTextField displayNameField = new JTextField(22);
    private final JPasswordField newPassField = new JPasswordField(22);
    private final JPasswordField confirmPassField = new JPasswordField(22);
    private final JComboBox<String> durationBox = new JComboBox<>(DURATION_LABELS);
    private final JLabel profileStatusLabel = new JLabel(" ");

    // Exam widgets
    private final JLabel examStudentLabel = new JLabel();
    private final JLabel examProgressLabel = new JLabel();
    private final JLabel timerLabel = new JLabel("30:00");
    private final JLabel topicBadgeLabel = new JLabel();
    private final JTextArea questionTextArea = new JTextArea();
    private final ButtonGroup optionsGroup = new ButtonGroup();
    private final JRadioButton[] optionButtons = new JRadioButton[4];
    private final JButton prevButton = UiStyle.secondaryButton("Previous");
    private final JButton nextButton = UiStyle.primaryButton("Next");
    private final JButton submitButton = UiStyle.successButton("Submit Exam");
    private final JPanel palettePanel = new JPanel(new GridLayout(1, 10, 6, 0));
    private JButton[] paletteButtons;

    // Result widgets
    private final JLabel resultBannerLabel = new JLabel();
    private final JLabel resultSubtitleLabel = new JLabel();
    private final JLabel scoreStatLabel = new JLabel();
    private final JLabel percentStatLabel = new JLabel();
    private final JLabel breakdownStatLabel = new JLabel();
    private final JLabel timeTakenStatLabel = new JLabel();
    private final DefaultTableModel resultTableModel;

    public ExamFrame() {
        super("Online Examination System");
        seedStudents();

        this.resultTableModel = new DefaultTableModel(
                new String[]{"Q#", "Question", "Your Answer", "Correct Answer", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();
            }
        });

        cardContainer.add(buildLoginPanel(), CARD_LOGIN);
        cardContainer.add(buildProfilePanel(), CARD_PROFILE);
        cardContainer.add(buildExamPanel(), CARD_EXAM);
        cardContainer.add(buildResultPanel(), CARD_RESULT);

        setContentPane(cardContainer);
        setSize(900, 660);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);
        showCard(CARD_LOGIN);
    }

    private void seedStudents() {
        students.put("student", new Student("student", "Demo Student", "pass123"));
        students.put("naresh", new Student("naresh", "Pusa Naresh Kumar Reddy", "java2026"));
    }

    private JPanel buildLoginPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(UiStyle.HEADER_BG);
        header.setBorder(new EmptyBorder(24, 32, 24, 32));
        JLabel title = new JLabel("Online Examination Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Timed Java Fundamentals Assessment — Multiple Choice");
        subtitle.setFont(UiStyle.BODY_FONT);
        subtitle.setForeground(new Color(203, 213, 225));
        header.add(title);
        header.add(subtitle);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(UiStyle.BG);

        JPanel card = UiStyle.card();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(430, 340));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel heading = new JLabel("Student Login");
        heading.setFont(UiStyle.SECTION_FONT);
        heading.setForeground(UiStyle.TEXT);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 4, 14, 4);
        card.add(heading, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 4, 3, 4);
        card.add(UiStyle.label("Username"), gbc);

        UiStyle.styleField(loginUserField);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 4, 12, 4);
        card.add(loginUserField, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(4, 4, 3, 4);
        card.add(UiStyle.label("Password"), gbc);

        UiStyle.styleField(loginPassField);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 4, 6, 4);
        card.add(loginPassField, gbc);

        loginErrorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        loginErrorLabel.setForeground(UiStyle.DANGER);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 4, 10, 4);
        card.add(loginErrorLabel, gbc);

        JButton loginBtn = UiStyle.primaryButton("Sign In");
        loginBtn.addActionListener(e -> handleLogin());
        gbc.gridy = 6;
        gbc.insets = new Insets(2, 4, 12, 4);
        card.add(loginBtn, gbc);

        JLabel hint = new JLabel("Demo login: student / pass123  or  naresh / java2026");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(UiStyle.MUTED);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 7;
        gbc.insets = new Insets(2, 4, 0, 4);
        card.add(hint, gbc);

        loginPassField.addActionListener(e -> handleLogin());
        loginUserField.addActionListener(e -> loginPassField.requestFocusInWindow());

        center.add(card);
        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildProfilePanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(UiStyle.HEADER_BG);
        header.setBorder(new EmptyBorder(16, 28, 16, 28));

        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 2));
        brand.setOpaque(false);
        JLabel title = new JLabel("Profile & Exam Setup");
        title.setFont(UiStyle.TITLE_FONT);
        title.setForeground(Color.WHITE);
        profileWelcomeLabel.setFont(UiStyle.BODY_FONT);
        profileWelcomeLabel.setForeground(new Color(203, 213, 225));
        brand.add(title);
        brand.add(profileWelcomeLabel);

        JButton logoutBtn = UiStyle.roundedButton("Logout", new Color(51, 65, 85),
                new Color(71, 85, 105), Color.WHITE, new EmptyBorder(8, 16, 8, 16));
        logoutBtn.addActionListener(e -> logout());
        JPanel logoutWrap = new JPanel(new GridBagLayout());
        logoutWrap.setOpaque(false);
        logoutWrap.add(logoutBtn);

        header.add(brand, BorderLayout.CENTER);
        header.add(logoutWrap, BorderLayout.EAST);

        JPanel body = new JPanel(new GridLayout(1, 2, 18, 0));
        body.setBackground(UiStyle.BG);
        body.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Left: profile update card
        JPanel profileCard = UiStyle.card();
        profileCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel pTitle = new JLabel("Update Your Profile");
        pTitle.setFont(UiStyle.SECTION_FONT);
        pTitle.setForeground(UiStyle.TEXT);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        profileCard.add(pTitle, gbc);

        JLabel pSub = new JLabel("Change your display name or password before starting.");
        pSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pSub.setForeground(UiStyle.MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        profileCard.add(pSub, gbc);

        UiStyle.styleField(displayNameField);
        UiStyle.styleField(newPassField);
        UiStyle.styleField(confirmPassField);

        addProfileRow(profileCard, gbc, 2, "Display Name", displayNameField);
        addProfileRow(profileCard, gbc, 4, "New Password (leave blank to keep)", newPassField);
        addProfileRow(profileCard, gbc, 6, "Confirm New Password", confirmPassField);

        profileStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        profileStatusLabel.setForeground(UiStyle.SUCCESS);
        gbc.gridy = 8;
        gbc.insets = new Insets(2, 0, 10, 0);
        profileCard.add(profileStatusLabel, gbc);

        JButton saveBtn = UiStyle.secondaryButton("Save Profile Changes");
        saveBtn.addActionListener(e -> handleProfileUpdate());
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 0, 0);
        profileCard.add(saveBtn, gbc);

        // Push contents upward cleanly
        gbc.gridy = 10;
        gbc.weighty = 1.0;
        profileCard.add(Box.createVerticalGlue(), gbc);

        // Right: instructions + start exam card
        JPanel examInfoCard = UiStyle.card();
        examInfoCard.setLayout(new BorderLayout(0, 16));

        JPanel infoTop = new JPanel();
        infoTop.setLayout(new BoxLayout(infoTop, BoxLayout.Y_AXIS));
        infoTop.setOpaque(false);

        JLabel iTitle = new JLabel("Exam Instructions");
        iTitle.setFont(UiStyle.SECTION_FONT);
        iTitle.setForeground(UiStyle.TEXT);
        iTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        iTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea rules = new JTextArea(
                "• Total Questions: 10 Multiple Choice Questions (Java)\n"
                        + "• Options: 4 choices per question (single correct answer)\n"
                        + "• Navigation: Previous / Next or question buttons\n"
                        + "• Timer: Visible at all times; auto-submits when time runs out\n"
                        + "• Scoring: +1 mark for each correct answer (no negative marking)\n"
                        + "• Closing the window mid-exam asks for confirmation"
        );
        rules.setFont(UiStyle.BODY_FONT);
        rules.setForeground(UiStyle.TEXT);
        rules.setEditable(false);
        rules.setOpaque(false);
        rules.setLineWrap(true);
        rules.setWrapStyleWord(true);
        rules.setAlignmentX(Component.LEFT_ALIGNMENT);
        rules.setBorder(new EmptyBorder(10, 0, 14, 0));

        JLabel durLabel = UiStyle.label("Exam Timer Duration");
        durLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        durationBox.setFont(UiStyle.BODY_FONT);
        durationBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        durationBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoTop.add(iTitle);
        infoTop.add(rules);
        infoTop.add(durLabel);
        infoTop.add(Box.createVerticalStrut(6));
        infoTop.add(durationBox);

        JButton startExamBtn = UiStyle.primaryButton("Start Exam");
        startExamBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        startExamBtn.setBorder(new EmptyBorder(12, 24, 12, 24));
        startExamBtn.addActionListener(e -> startExam());

        examInfoCard.add(infoTop, BorderLayout.CENTER);
        examInfoCard.add(startExamBtn, BorderLayout.SOUTH);

        body.add(profileCard);
        body.add(examInfoCard);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        return root;
    }

    private void addProfileRow(JPanel panel, GridBagConstraints gbc, int startRow,
                               String labelText, JComponent field) {
        gbc.gridy = startRow;
        gbc.insets = new Insets(4, 0, 3, 0);
        panel.add(UiStyle.label(labelText), gbc);

        gbc.gridy = startRow + 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(field, gbc);
    }

    private JPanel buildExamPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);

        // Always-visible top bar with timer
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(UiStyle.HEADER_BG);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        examStudentLabel.setFont(UiStyle.LABEL_FONT);
        examStudentLabel.setForeground(Color.WHITE);
        examProgressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        examProgressLabel.setForeground(new Color(203, 213, 225));
        left.add(examStudentLabel);
        left.add(examProgressLabel);

        JPanel timerBox = new JPanel(new BorderLayout(8, 0));
        timerBox.setBackground(new Color(30, 41, 59));
        timerBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                new EmptyBorder(6, 14, 6, 14)
        ));
        JLabel timeCap = new JLabel("TIME LEFT:");
        timeCap.setFont(new Font("Segoe UI", Font.BOLD, 11));
        timeCap.setForeground(new Color(148, 163, 184));
        timerLabel.setFont(UiStyle.TIMER_FONT);
        timerLabel.setForeground(new Color(134, 239, 172));
        timerBox.add(timeCap, BorderLayout.WEST);
        timerBox.add(timerLabel, BorderLayout.CENTER);

        header.add(left, BorderLayout.CENTER);
        header.add(timerBox, BorderLayout.EAST);

        // Content area
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(UiStyle.BG);
        content.setBorder(new EmptyBorder(18, 24, 18, 24));

        // Question card
        JPanel qCard = UiStyle.card();
        qCard.setLayout(new BorderLayout(0, 14));

        JPanel qMeta = new JPanel(new BorderLayout());
        qMeta.setOpaque(false);
        topicBadgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        topicBadgeLabel.setForeground(UiStyle.PRIMARY);
        qMeta.add(topicBadgeLabel, BorderLayout.CENTER);

        questionTextArea.setFont(new Font("Segoe UI", Font.BOLD, 17));
        questionTextArea.setForeground(UiStyle.TEXT);
        questionTextArea.setEditable(false);
        questionTextArea.setOpaque(false);
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setBorder(new EmptyBorder(4, 0, 8, 0));

        JPanel qHeader = new JPanel(new BorderLayout(0, 6));
        qHeader.setOpaque(false);
        qHeader.add(qMeta, BorderLayout.NORTH);
        qHeader.add(questionTextArea, BorderLayout.CENTER);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            final int optionIdx = i;
            JRadioButton rb = new JRadioButton();
            rb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            rb.setForeground(UiStyle.TEXT);
            rb.setBackground(new Color(248, 250, 252));
            rb.setFocusPainted(false);
            rb.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiStyle.BORDER, 1),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            rb.setBorderPainted(true);
            rb.setOpaque(true);
            rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rb.addActionListener(e -> {
                if (session != null) {
                    session.setAnswer(currentQuestionIndex, optionIdx);
                    updatePalette();
                    updateProgressLabel();
                }
            });
            optionsGroup.add(rb);
            optionButtons[i] = rb;
            optionsPanel.add(rb);
        }

        qCard.add(qHeader, BorderLayout.NORTH);
        qCard.add(optionsPanel, BorderLayout.CENTER);

        // Bottom: palette + navigation buttons
        JPanel bottomCard = new JPanel(new BorderLayout(0, 12));
        bottomCard.setBackground(UiStyle.CARD_BG);
        bottomCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel paletteWrap = new JPanel(new BorderLayout(10, 0));
        paletteWrap.setOpaque(false);
        JLabel palLabel = new JLabel("Questions:");
        palLabel.setFont(UiStyle.LABEL_FONT);
        palLabel.setForeground(UiStyle.MUTED);
        paletteWrap.add(palLabel, BorderLayout.WEST);
        paletteWrap.add(palettePanel, BorderLayout.CENTER);

        JPanel navRow = new JPanel(new BorderLayout());
        navRow.setOpaque(false);
        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftNav.setOpaque(false);
        leftNav.add(prevButton);
        leftNav.add(nextButton);
        navRow.add(leftNav, BorderLayout.WEST);
        navRow.add(submitButton, BorderLayout.EAST);

        prevButton.addActionListener(e -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                renderCurrentQuestion();
            }
        });
        nextButton.addActionListener(e -> {
            if (session != null && currentQuestionIndex < session.getQuestionCount() - 1) {
                currentQuestionIndex++;
                renderCurrentQuestion();
            }
        });
        submitButton.addActionListener(e -> confirmManualSubmit());

        bottomCard.add(paletteWrap, BorderLayout.NORTH);
        bottomCard.add(navRow, BorderLayout.SOUTH);

        content.add(qCard, BorderLayout.CENTER);
        content.add(bottomCard, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildResultPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 3));
        header.setBackground(UiStyle.HEADER_BG);
        header.setBorder(new EmptyBorder(18, 28, 18, 28));
        resultBannerLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        resultBannerLabel.setForeground(Color.WHITE);
        resultSubtitleLabel.setFont(UiStyle.BODY_FONT);
        resultSubtitleLabel.setForeground(new Color(203, 213, 225));
        header.add(resultBannerLabel);
        header.add(resultSubtitleLabel);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(UiStyle.BG);
        body.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setOpaque(false);
        statsRow.add(statCard("Score", scoreStatLabel, UiStyle.PRIMARY));
        statsRow.add(statCard("Percentage", percentStatLabel, UiStyle.TEXT));
        statsRow.add(statCard("Correct / Wrong", breakdownStatLabel, UiStyle.SUCCESS));
        statsRow.add(statCard("Time Taken", timeTakenStatLabel, UiStyle.AMBER));

        JPanel tableCard = UiStyle.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = new JLabel("Answer Breakdown");
        tableTitle.setFont(UiStyle.SECTION_FONT);
        tableTitle.setForeground(UiStyle.TEXT);

        JTable table = new JTable(resultTableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(26);
        table.getTableHeader().setFont(UiStyle.LABEL_FONT);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(226, 232, 240));
        table.getColumnModel().getColumn(0).setPreferredWidth(38);
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(310);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setMaxWidth(100);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                String text = String.valueOf(value);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                if ("Correct".equals(text)) {
                    setForeground(UiStyle.SUCCESS);
                } else if ("Incorrect".equals(text)) {
                    setForeground(UiStyle.DANGER);
                } else {
                    setForeground(UiStyle.AMBER);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));

        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton retakeBtn = UiStyle.secondaryButton("Back to Profile / Retake");
        JButton logoutBtn = UiStyle.dangerButton("Logout");
        retakeBtn.addActionListener(e -> {
            loadProfileForm();
            showCard(CARD_PROFILE);
        });
        logoutBtn.addActionListener(e -> logout());
        footer.add(retakeBtn);
        footer.add(logoutBtn);

        body.add(statsRow, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        body.add(footer, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        return root;
    }

    private JPanel statCard(String caption, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(UiStyle.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER, 1),
                new EmptyBorder(12, 16, 12, 16)
        ));
        JLabel cap = new JLabel(caption);
        cap.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cap.setForeground(UiStyle.MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accent);
        card.add(cap);
        card.add(valueLabel);
        return card;
    }

    private void handleLogin() {
        String username = loginUserField.getText().trim().toLowerCase();
        String password = new String(loginPassField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            loginErrorLabel.setText("Please enter both username and password.");
            return;
        }

        Student student = students.get(username);
        if (student == null || !student.verifyPassword(password)) {
            loginErrorLabel.setText("Invalid username or password. Please try again.");
            loginPassField.setText("");
            loginPassField.requestFocusInWindow();
            return;
        }

        currentStudent = student;
        loginErrorLabel.setText(" ");
        loginPassField.setText("");
        loadProfileForm();
        showCard(CARD_PROFILE);
    }

    private void loadProfileForm() {
        profileWelcomeLabel.setText("Signed in as " + currentStudent.getDisplayName()
                + " (" + currentStudent.getUsername() + ")");
        displayNameField.setText(currentStudent.getDisplayName());
        newPassField.setText("");
        confirmPassField.setText("");
        profileStatusLabel.setText(" ");
    }

    private void handleProfileUpdate() {
        String newName = displayNameField.getText().trim();
        String newPass = new String(newPassField.getPassword());
        String confirmPass = new String(confirmPassField.getPassword());

        if (newName.isEmpty()) {
            profileStatusLabel.setForeground(UiStyle.DANGER);
            profileStatusLabel.setText("Display name cannot be empty.");
            return;
        }

        if (!newPass.isEmpty() || !confirmPass.isEmpty()) {
            if (newPass.length() < 6) {
                profileStatusLabel.setForeground(UiStyle.DANGER);
                profileStatusLabel.setText("New password must be at least 6 characters.");
                return;
            }
            if (!newPass.equals(confirmPass)) {
                profileStatusLabel.setForeground(UiStyle.DANGER);
                profileStatusLabel.setText("New passwords do not match.");
                return;
            }
            currentStudent.setPassword(newPass);
        }

        currentStudent.setDisplayName(newName);
        profileWelcomeLabel.setText("Signed in as " + currentStudent.getDisplayName()
                + " (" + currentStudent.getUsername() + ")");
        newPassField.setText("");
        confirmPassField.setText("");
        profileStatusLabel.setForeground(UiStyle.SUCCESS);
        profileStatusLabel.setText("Profile updated successfully!");
    }

    private void startExam() {
        int idx = Math.max(0, durationBox.getSelectedIndex());
        int minutes = DURATION_MINUTES[idx];
        session = new ExamSession(QuestionBank.getJavaExamQuestions(), minutes);
        currentQuestionIndex = 0;

        examStudentLabel.setText("Candidate: " + currentStudent.getDisplayName());
        initPalette(session.getQuestionCount());
        updateTimerLabel();
        renderCurrentQuestion();
        showCard(CARD_EXAM);

        stopTimer();
        countdownTimer = new Timer(1000, e -> {
            if (session == null) {
                stopTimer();
                return;
            }
            boolean expired = session.tickOneSecond();
            updateTimerLabel();
            if (expired) {
                stopTimer();
                session.markAutoSubmitted();
                JOptionPane.showMessageDialog(
                        this,
                        "Time is up! Your exam has been automatically submitted.",
                        "Auto-Submitted",
                        JOptionPane.INFORMATION_MESSAGE
                );
                finishExam();
            }
        });
        countdownTimer.start();
    }

    private void initPalette(int count) {
        palettePanel.removeAll();
        palettePanel.setLayout(new GridLayout(1, count, 6, 0));
        paletteButtons = new JButton[count];
        for (int i = 0; i < count; i++) {
            final int qIdx = i;
            JButton btn = new JButton(String.valueOf(i + 1)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color fill;
                    Color border;
                    if (qIdx == currentQuestionIndex) {
                        fill = UiStyle.PRIMARY;
                        border = UiStyle.PRIMARY_HOVER;
                    } else if (session != null && session.getAnswer(qIdx) >= 0) {
                        fill = new Color(220, 252, 231);
                        border = new Color(134, 239, 172);
                    } else {
                        fill = new Color(248, 250, 252);
                        border = UiStyle.BORDER;
                    }
                    g2.setColor(fill);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                    g2.setColor(border);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(5, 0, 5, 0));
            btn.addActionListener(e -> {
                currentQuestionIndex = qIdx;
                renderCurrentQuestion();
            });
            paletteButtons[i] = btn;
            palettePanel.add(btn);
        }
        palettePanel.revalidate();
        palettePanel.repaint();
    }

    private void renderCurrentQuestion() {
        Question q = session.getQuestions().get(currentQuestionIndex);
        topicBadgeLabel.setText("QUESTION " + q.getNumber() + " OF " + session.getQuestionCount()
                + "   •   " + q.getTopic().toUpperCase());
        questionTextArea.setText(q.getPrompt());

        String[] options = q.getOptions();
        optionsGroup.clearSelection();
        int savedAnswer = session.getAnswer(currentQuestionIndex);
        for (int i = 0; i < 4; i++) {
            char letter = (char) ('A' + i);
            optionButtons[i].setText(letter + ")  " + options[i]);
            if (i == savedAnswer) {
                optionButtons[i].setSelected(true);
            }
        }

        prevButton.setEnabled(currentQuestionIndex > 0);
        nextButton.setEnabled(currentQuestionIndex < session.getQuestionCount() - 1);
        updateProgressLabel();
        updatePalette();
    }

    private void updateProgressLabel() {
        examProgressLabel.setText("Answered: " + session.getAnsweredCount()
                + " / " + session.getQuestionCount()
                + "   |   Remaining: " + session.getUnansweredCount());
    }

    private void updatePalette() {
        if (paletteButtons == null || session == null) {
            return;
        }
        for (int i = 0; i < paletteButtons.length; i++) {
            JButton btn = paletteButtons[i];
            if (i == currentQuestionIndex) {
                btn.setForeground(Color.WHITE);
            } else if (session.getAnswer(i) >= 0) {
                btn.setForeground(UiStyle.SUCCESS);
            } else {
                btn.setForeground(UiStyle.MUTED);
            }
            btn.repaint();
        }
    }

    private void updateTimerLabel() {
        int remaining = session.getRemainingSeconds();
        timerLabel.setText(ExamSession.formatSeconds(remaining));
        if (remaining <= 60) {
            timerLabel.setForeground(new Color(252, 165, 165));
        } else if (remaining <= 300) {
            timerLabel.setForeground(new Color(253, 224, 71));
        } else {
            timerLabel.setForeground(new Color(134, 239, 172));
        }
    }

    private void confirmManualSubmit() {
        int unanswered = session.getUnansweredCount();
        String msg = unanswered > 0
                ? "You have " + unanswered + " unanswered question(s).\nAre you sure you want to submit your exam?"
                : "All questions answered! Are you sure you want to submit your exam?";
        int choice = JOptionPane.showConfirmDialog(
                this,
                msg,
                "Confirm Submission",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            stopTimer();
            finishExam();
        }
    }

    private void finishExam() {
        int total = session.getQuestionCount();
        int correct = session.getCorrectCount();
        int wrong = session.getIncorrectCount();
        int percent = (int) Math.round((correct * 100.0) / total);

        resultBannerLabel.setText(session.isAutoSubmitted()
                ? "Exam Auto-Submitted — Results"
                : "Exam Completed — Results");
        resultSubtitleLabel.setText("Candidate: " + currentStudent.getDisplayName()
                + " (" + currentStudent.getUsername() + ")");

        scoreStatLabel.setText(correct + " out of " + total);
        percentStatLabel.setText(percent + "%");
        breakdownStatLabel.setText(correct + " / " + wrong);
        timeTakenStatLabel.setText(ExamSession.formatSeconds(session.getElapsedSeconds()));

        resultTableModel.setRowCount(0);
        List<Question> questions = session.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int picked = session.getAnswer(i);
            String status;
            if (picked < 0) {
                status = "Skipped";
            } else if (picked == q.getCorrectIndex()) {
                status = "Correct";
            } else {
                status = "Incorrect";
            }
            resultTableModel.addRow(new Object[]{
                    q.getNumber(),
                    q.getPrompt(),
                    q.getOptionText(picked),
                    q.getOptionText(q.getCorrectIndex()),
                    status
            });
        }

        showCard(CARD_RESULT);
    }

    private void logout() {
        stopTimer();
        session = null;
        currentStudent = null;
        loginUserField.setText("");
        loginPassField.setText("");
        loginErrorLabel.setText(" ");
        showCard(CARD_LOGIN);
        loginUserField.requestFocusInWindow();
    }

    private void handleWindowClose() {
        if (CARD_EXAM.equals(currentCard)) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to quit?\nYour current exam progress will be lost.",
                    "Quit Exam",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        stopTimer();
        dispose();
        System.exit(0);
    }

    private void stopTimer() {
        if (countdownTimer != null) {
            countdownTimer.stop();
            countdownTimer = null;
        }
    }

    private void showCard(String name) {
        currentCard = name;
        cardLayout.show(cardContainer, name);
    }
}
