package com.oasis.reservation;

import com.oasis.reservation.db.DatabaseManager;
import com.oasis.reservation.ui.LoginFrame;
import com.oasis.reservation.util.UiTheme;

import javax.swing.*;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        UiTheme.installLookAndFeel();
        try {
            DatabaseManager.initializeDatabase();
        } catch (SQLException ex) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Failed to initialize the SQLite database:\n" + ex.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
