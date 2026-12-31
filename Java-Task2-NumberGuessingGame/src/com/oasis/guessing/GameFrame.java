package com.oasis.guessing;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class GameFrame extends JFrame {
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    private static final Color SECONDARY = new Color(226, 232, 240);
    private static final Color SECONDARY_HOVER = new Color(203, 213, 225);
    private static final Color BG = new Color(243, 246, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER = new Color(214, 222, 232);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color SUCCESS = new Color(21, 128, 61);
    private static final Color DANGER = new Color(185, 28, 28);
    private static final Color AMBER = new Color(180, 83, 9);

    private final GameEngine engine = new GameEngine();

    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
    private final JLabel roundLabel = new JLabel();
    private final JLabel rangeLabel = new JLabel();
    private final JLabel attemptsLabel = new JLabel();
    private final JProgressBar attemptsBar = new JProgressBar();
    private final JLabel feedbackLabel = new JLabel("Enter your first guess to begin!");
    private final JLabel previousGuessesLabel = new JLabel("Previous guesses: —");
    private final JTextField guessField = new JTextField(10);
    private final JButton guessButton = createButton("Guess", PRIMARY, PRIMARY_HOVER, Color.WHITE);
    private final JButton playAgainButton = createButton("Play Again", SECONDARY, SECONDARY_HOVER, TEXT);

    private final JLabel winsStatLabel = new JLabel("0");
    private final JLabel roundsStatLabel = new JLabel("0");
    private final JLabel bestStatLabel = new JLabel("—");
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();

    public GameFrame() {
        super("Number Guessing Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 620));
        setSize(590, 650);
        buildUi();
        difficultyBox.setSelectedItem(Difficulty.MEDIUM);
        syncRoundView();
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Number Guessing Game");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Guess the secret number before you run out of attempts");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(203, 213, 225));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(18, 22, 18, 22));

        body.add(buildGameCard());
        body.add(Box.createVerticalStrut(14));
        body.add(buildScoreCard());

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildGameCard() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel diffGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        diffGroup.setOpaque(false);
        JLabel diffLabel = new JLabel("Difficulty:");
        diffLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        diffLabel.setForeground(TEXT);
        difficultyBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        diffGroup.add(diffLabel);
        diffGroup.add(difficultyBox);

        roundLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        roundLabel.setForeground(PRIMARY);
        roundLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        topRow.add(diffGroup, BorderLayout.WEST);
        topRow.add(roundLabel, BorderLayout.EAST);

        rangeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rangeLabel.setForeground(MUTED);
        rangeLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        rangeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel attemptHeader = new JPanel(new BorderLayout());
        attemptHeader.setOpaque(false);
        attemptHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        attemptsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        attemptsLabel.setForeground(TEXT);
        attemptHeader.add(attemptsLabel, BorderLayout.CENTER);

        attemptsBar.setPreferredSize(new Dimension(200, 10));
        attemptsBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        attemptsBar.setStringPainted(false);
        attemptsBar.setForeground(PRIMARY);
        attemptsBar.setBackground(new Color(226, 232, 240));
        attemptsBar.setBorderPainted(false);
        attemptsBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputRow.setOpaque(false);
        inputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel promptLabel = new JLabel("Your Guess:");
        promptLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        promptLabel.setForeground(TEXT);

        guessField.setFont(new Font("Consolas", Font.BOLD, 18));
        guessField.setHorizontalAlignment(JTextField.CENTER);
        guessField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));

        inputRow.add(promptLabel);
        inputRow.add(guessField);
        inputRow.add(guessButton);
        inputRow.add(playAgainButton);

        feedbackLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        feedbackLabel.setForeground(MUTED);
        feedbackLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        previousGuessesLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        previousGuessesLabel.setForeground(MUTED);
        previousGuessesLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        previousGuessesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(topRow);
        card.add(Box.createVerticalStrut(10));
        card.add(rangeLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(attemptHeader);
        card.add(Box.createVerticalStrut(5));
        card.add(attemptsBar);
        card.add(Box.createVerticalStrut(18));
        card.add(inputRow);
        card.add(Box.createVerticalStrut(16));
        card.add(feedbackLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(previousGuessesLabel);

        guessButton.addActionListener(e -> handleGuess());
        guessField.addActionListener(e -> {
            if (engine.isRoundActive()) {
                handleGuess();
            } else {
                startNextRound();
            }
        });
        playAgainButton.addActionListener(e -> startNextRound());
        difficultyBox.addActionListener(e -> {
            Difficulty chosen = (Difficulty) difficultyBox.getSelectedItem();
            if (chosen != null && chosen != engine.getDifficulty()) {
                if (engine.getAttemptsUsed() > 0 && engine.isRoundActive()) {
                    int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Switch to " + chosen.getLabel() + " and start a new round?",
                            "Change Difficulty",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (confirm != JOptionPane.YES_OPTION) {
                        difficultyBox.setSelectedItem(engine.getDifficulty());
                        return;
                    }
                }
                engine.startNewRound(chosen);
                syncRoundView();
            }
        });

        return card;
    }

    private JPanel buildScoreCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Scoreboard & Round History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 10, 0));
        statsRow.setOpaque(false);
        statsRow.add(createStatBox("Rounds Played", roundsStatLabel));
        statsRow.add(createStatBox("Rounds Won", winsStatLabel));
        statsRow.add(createStatBox("Best Score (Attempts)", bestStatLabel));

        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyList.setForeground(TEXT);
        historyList.setFixedCellHeight(24);
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(480, 145));
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title);
        top.add(Box.createVerticalStrut(10));
        top.add(statsRow);

        card.add(top, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatBox(String labelText, JLabel valueLabel) {
        JPanel box = new JPanel(new BorderLayout(0, 2));
        box.setBackground(new Color(248, 250, 252));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(TEXT);
        box.add(label, BorderLayout.NORTH);
        box.add(valueLabel, BorderLayout.CENTER);
        return box;
    }

    private void handleGuess() {
        String raw = guessField.getText().trim();
        if (raw.isEmpty()) {
            setFeedback("Please enter a number first.", AMBER);
            guessField.requestFocusInWindow();
            return;
        }

        int guess;
        try {
            guess = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            setFeedback("Enter a valid whole number.", DANGER);
            guessField.selectAll();
            guessField.requestFocusInWindow();
            return;
        }

        Difficulty diff = engine.getDifficulty();
        if (guess < diff.getMin() || guess > diff.getMax()) {
            setFeedback("Stay within " + diff.getMin() + " to " + diff.getMax() + ".", AMBER);
            guessField.selectAll();
            guessField.requestFocusInWindow();
            return;
        }

        GameEngine.GuessOutcome outcome = engine.submitGuess(guess);
        updateAttemptsDisplay();
        updatePreviousGuesses();

        switch (outcome.getStatus()) {
            case TOO_HIGH -> {
                setFeedback("Too High! Try a smaller number.", AMBER);
                guessField.selectAll();
                guessField.requestFocusInWindow();
            }
            case TOO_LOW -> {
                setFeedback("Too Low! Try a larger number.", PRIMARY);
                guessField.selectAll();
                guessField.requestFocusInWindow();
            }
            case CORRECT -> {
                int used = engine.getAttemptsUsed();
                String unit = used == 1 ? "attempt" : "attempts";
                setFeedback("Correct! You guessed it in " + used + " " + unit + ".", SUCCESS);
                finishRound();
            }
            case LOST -> {
                setFeedback(outcome.getMessage(), DANGER);
                finishRound();
            }
        }
    }

    private void finishRound() {
        guessField.setEnabled(false);
        guessButton.setEnabled(false);
        playAgainButton.setEnabled(true);
        playAgainButton.requestFocusInWindow();
        refreshScoreboard();
    }

    private void startNextRound() {
        Difficulty chosen = (Difficulty) difficultyBox.getSelectedItem();
        if (chosen == null) {
            chosen = Difficulty.MEDIUM;
        }
        engine.startNewRound(chosen);
        syncRoundView();
    }

    private void syncRoundView() {
        Difficulty diff = engine.getDifficulty();
        roundLabel.setText("Round " + engine.getRoundNumber());
        rangeLabel.setText("Pick a number between " + diff.getMin() + " and " + diff.getMax()
                + " (" + diff.getMaxAttempts() + " attempts allowed).");
        attemptsBar.setMaximum(diff.getMaxAttempts());
        updateAttemptsDisplay();
        updatePreviousGuesses();
        setFeedback("Enter your guess to start!", MUTED);
        guessField.setText("");
        guessField.setEnabled(true);
        guessButton.setEnabled(true);
        playAgainButton.setEnabled(true);
        guessField.requestFocusInWindow();
    }

    private void updateAttemptsDisplay() {
        int used = engine.getAttemptsUsed();
        int max = engine.getMaxAttempts();
        int remaining = engine.getRemainingAttempts();
        attemptsLabel.setText("Attempts: " + used + " / " + max + "   (" + remaining + " left)");
        attemptsBar.setValue(used);
        if (remaining <= 1) {
            attemptsBar.setForeground(DANGER);
        } else if (remaining <= 2) {
            attemptsBar.setForeground(AMBER);
        } else {
            attemptsBar.setForeground(PRIMARY);
        }
    }

    private void updatePreviousGuesses() {
        List<Integer> guesses = engine.getCurrentGuesses();
        if (guesses.isEmpty()) {
            previousGuessesLabel.setText("Previous guesses: —");
            return;
        }
        StringBuilder sb = new StringBuilder("Previous guesses: ");
        for (int i = 0; i < guesses.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(guesses.get(i));
        }
        previousGuessesLabel.setText(sb.toString());
    }

    private void refreshScoreboard() {
        List<RoundResult> history = engine.getHistory();
        roundsStatLabel.setText(String.valueOf(history.size()));
        winsStatLabel.setText(String.valueOf(engine.getWins()));
        Integer best = engine.getBestAttempts();
        bestStatLabel.setText(best == null ? "—" : String.valueOf(best));

        historyModel.clear();
        for (int i = history.size() - 1; i >= 0; i--) {
            historyModel.addElement(history.get(i).toSummary());
        }
    }

    private void setFeedback(String message, Color color) {
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(color);
    }

    private static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(18, 22, 18, 22)
        ));
        return card;
    }

    private static JButton createButton(String text, Color base, Color hover, Color fg) {
        JButton button = new JButton(text) {
            private boolean hovered;

            {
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
                if (!isEnabled()) {
                    g2.setColor(new Color(203, 213, 225));
                } else if (hovered) {
                    g2.setColor(hover);
                } else {
                    g2.setColor(base);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(fg);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 18, 9, 18));
        return button;
    }
}
