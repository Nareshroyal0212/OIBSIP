package com.oasis.reservation.ui;

import com.oasis.reservation.db.UserDAO;
import com.oasis.reservation.model.User;
import com.oasis.reservation.util.UiTheme;
import com.oasis.reservation.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Optional;

public class LoginFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame() {
        super("Online Reservation System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        buildUi();
        pack();
        setMinimumSize(new Dimension(440, 410));
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(new EmptyBorder(22, 28, 22, 28));

        JLabel title = new JLabel("RailReserve");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Online Train Reservation System");
        subtitle.setFont(UiTheme.SUBTITLE_FONT);
        subtitle.setForeground(new Color(214, 232, 245));

        header.add(title);
        header.add(subtitle);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiTheme.BG);
        wrapper.setBorder(new EmptyBorder(20, 24, 22, 24));

        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel heading = new JLabel("Sign in to your account");
        heading.setFont(UiTheme.SECTION_FONT);
        heading.setForeground(UiTheme.TEXT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 4, 12, 4);
        card.add(heading, gbc);

        gbc.insets = new Insets(4, 4, 2, 4);
        gbc.gridy++;
        card.add(UiTheme.createLabel("Username"), gbc);

        UiTheme.styleInput(usernameField);
        gbc.gridy++;
        gbc.insets = new Insets(0, 4, 10, 4);
        card.add(usernameField, gbc);

        gbc.insets = new Insets(4, 4, 2, 4);
        gbc.gridy++;
        card.add(UiTheme.createLabel("Password"), gbc);

        UiTheme.styleInput(passwordField);
        gbc.gridy++;
        gbc.insets = new Insets(0, 4, 6, 4);
        card.add(passwordField, gbc);

        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(UiTheme.DANGER);
        gbc.gridy++;
        gbc.insets = new Insets(0, 4, 10, 4);
        card.add(errorLabel, gbc);

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        JButton loginButton = UiTheme.createPrimaryButton("Login");
        JButton registerButton = UiTheme.createSecondaryButton("Create Account");
        actions.add(loginButton);
        actions.add(registerButton);

        gbc.gridy++;
        gbc.insets = new Insets(2, 4, 10, 4);
        card.add(actions, gbc);

        JLabel hintLabel = new JLabel("Demo login: demo / demo123  or  admin / admin123");
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLabel.setForeground(UiTheme.MUTED);
        hintLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy++;
        gbc.insets = new Insets(4, 4, 0, 4);
        card.add(hintLabel, gbc);

        loginButton.addActionListener(e -> attemptLogin());
        registerButton.addActionListener(e -> openRegisterDialog());
        getRootPane().setDefaultButton(loginButton);

        wrapper.add(card, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);
        root.add(wrapper, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            Optional<User> user = userDAO.authenticate(username, password);
            if (user.isPresent()) {
                errorLabel.setText(" ");
                MainFrame mainFrame = new MainFrame(user.get());
                mainFrame.setVisible(true);
                dispose();
            } else {
                errorLabel.setText("Invalid username or password. Access denied.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error while verifying credentials:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void openRegisterDialog() {
        RegisterDialog dialog = new RegisterDialog(this, userDAO);
        dialog.setVisible(true);
        if (dialog.getCreatedUsername() != null) {
            usernameField.setText(dialog.getCreatedUsername());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            errorLabel.setText(" ");
        }
    }
}
