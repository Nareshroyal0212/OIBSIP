package com.oasis.reservation.ui;

import com.oasis.reservation.db.UserDAO;
import com.oasis.reservation.util.UiTheme;
import com.oasis.reservation.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class RegisterDialog extends JDialog {
    private final UserDAO userDAO;
    private final JTextField fullNameField = new JTextField(18);
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmField = new JPasswordField(18);
    private String createdUsername;

    public RegisterDialog(Frame owner, UserDAO userDAO) {
        super(owner, "Create Account", true);
        this.userDAO = userDAO;
        setResizable(false);
        buildUi();
        pack();
        setLocationRelativeTo(owner);
    }

    public String getCreatedUsername() {
        return createdUsername;
    }

    private void buildUi() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiTheme.CARD_BG);
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel title = new JLabel("Register New User");
        title.setFont(UiTheme.SECTION_FONT);
        title.setForeground(UiTheme.TEXT);
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(title, gbc);

        addField(panel, gbc, "Full Name", fullNameField);
        addField(panel, gbc, "Username", usernameField);
        addField(panel, gbc, "Password (min 6 characters)", passwordField);
        addField(panel, gbc, "Confirm Password", confirmField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton cancelButton = UiTheme.createSecondaryButton("Cancel");
        JButton createButton = UiTheme.createPrimaryButton("Register");
        buttons.add(cancelButton);
        buttons.add(createButton);

        gbc.gridy++;
        gbc.insets = new Insets(10, 0, 0, 0);
        panel.add(buttons, gbc);

        cancelButton.addActionListener(e -> dispose());
        createButton.addActionListener(e -> handleRegister());
        getRootPane().setDefaultButton(createButton);

        setContentPane(panel);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field) {
        gbc.gridy++;
        gbc.insets = new Insets(4, 0, 2, 0);
        panel.add(UiTheme.createLabel(labelText), gbc);

        UiTheme.styleInput(field);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(field, gbc);
    }

    private void handleRegister() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (ValidationUtil.isBlank(fullName) || ValidationUtil.isBlank(username)
                || ValidationUtil.isBlank(password) || ValidationUtil.isBlank(confirm)) {
            showWarning("All fields are required.");
            return;
        }
        if (username.contains(" ") || username.length() < 3) {
            showWarning("Username must be at least 3 characters with no spaces.");
            return;
        }
        if (password.length() < 6) {
            showWarning("Password must be at least 6 characters long.");
            return;
        }
        if (!password.equals(confirm)) {
            showWarning("Passwords do not match.");
            return;
        }

        try {
            if (userDAO.usernameExists(username)) {
                showWarning("That username is already taken. Please choose another.");
                return;
            }
            userDAO.register(username, password, fullName);
            createdUsername = username;
            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully! You can now log in.",
                    "Registration Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not create account:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }
}
