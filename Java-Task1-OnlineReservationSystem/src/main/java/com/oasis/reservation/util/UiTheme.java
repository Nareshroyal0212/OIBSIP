package com.oasis.reservation.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UiTheme {
    public static final Color PRIMARY = new Color(24, 78, 119);
    public static final Color PRIMARY_HOVER = new Color(20, 66, 102);
    public static final Color PRIMARY_DARK = new Color(18, 59, 90);
    public static final Color DANGER = new Color(185, 28, 28);
    public static final Color DANGER_HOVER = new Color(153, 27, 27);
    public static final Color SUCCESS = new Color(21, 128, 61);
    public static final Color SECONDARY_BG = new Color(226, 232, 240);
    public static final Color SECONDARY_HOVER = new Color(203, 213, 225);
    public static final Color BG = new Color(244, 247, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(214, 222, 232);
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font MONO_FONT = new Font("Consolas", Font.BOLD, 14);

    private UiTheme() {
    }

    public static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing L&F if system L&F fails to load.
        }
        UIManager.put("OptionPane.messageFont", BODY_FONT);
        UIManager.put("OptionPane.buttonFont", LABEL_FONT);
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, new EmptyBorder(9, 18, 9, 18));
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, SECONDARY_BG, SECONDARY_HOVER, TEXT, new EmptyBorder(9, 16, 9, 16));
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER, DANGER_HOVER, Color.WHITE, new EmptyBorder(9, 18, 9, 18));
    }

    private static JButton createStyledButton(String text, Color base, Color hover,
                                              Color fg, EmptyBorder padding) {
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
        button.setFont(LABEL_FONT);
        button.setForeground(fg);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(padding);
        return button;
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(20, 24, 20, 24)
        ));
        return card;
    }

    public static void styleInput(JComponent component) {
        component.setFont(BODY_FONT);
        if (component instanceof JTextField || component instanceof JPasswordField) {
            component.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    new EmptyBorder(6, 9, 6, 9)
            ));
        }
    }

    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT);
        return label;
    }
}
