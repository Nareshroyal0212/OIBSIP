package com.oasis.exam;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing L&F if system theme is unavailable.
        }
        SwingUtilities.invokeLater(() -> new ExamFrame().setVisible(true));
    }
}
