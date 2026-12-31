package com.oasis.guessing;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Use default Swing L&F if system theme is unavailable.
        }
        SwingUtilities.invokeLater(() -> new GameFrame().setVisible(true));
    }
}
