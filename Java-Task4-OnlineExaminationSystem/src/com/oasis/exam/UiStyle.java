package com.oasis.exam;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UiStyle {
    public static final Color PRIMARY = new Color(30, 64, 175);
    public static final Color PRIMARY_HOVER = new Color(29, 53, 145);
    public static final Color HEADER_BG = new Color(15, 23, 42);
    public static final Color SUCCESS = new Color(21, 128, 61);
    public static final Color SUCCESS_HOVER = new Color(22, 101, 52);
    public static final Color DANGER = new Color(185, 28, 28);
    public static final Color DANGER_HOVER = new Color(153, 27, 27);
    public static final Color AMBER = new Color(180, 83, 9);
    public static final Color SECONDARY_BG = new Color(226, 232, 240);
    public static final Color SECONDARY_HOVER = new Color(203, 213, 225);
    public static final Color BG = new Color(241, 245, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(203, 213, 225);
    public static final Color TEXT = new Color(15, 23, 42);
    public static final Color MUTED = new Color(100, 116, 139);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font TIMER_FONT = new Font("Consolas", Font.BOLD, 18);

    private UiStyle() {
    }

    public static JButton primaryButton(String text) {
        return roundedButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, new EmptyBorder(9, 20, 9, 20));
    }

    public static JButton successButton(String text) {
        return roundedButton(text, SUCCESS, SUCCESS_HOVER, Color.WHITE, new EmptyBorder(9, 20, 9, 20));
    }

    public static JButton dangerButton(String text) {
        return roundedButton(text, DANGER, DANGER_HOVER, Color.WHITE, new EmptyBorder(9, 18, 9, 18));
    }

    public static JButton secondaryButton(String text) {
        return roundedButton(text, SECONDARY_BG, SECONDARY_HOVER, TEXT, new EmptyBorder(9, 18, 9, 18));
    }

    public static JButton roundedButton(String text, Color base, Color hover,
                                        Color fg, EmptyBorder padding) {
        JButton btn = new JButton(text) {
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
        btn.setFont(LABEL_FONT);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(padding);
        return btn;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(20, 24, 20, 24)
        ));
        return p;
    }

    public static void styleField(JComponent field) {
        field.setFont(BODY_FONT);
        if (field instanceof JTextField || field instanceof JPasswordField) {
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    new EmptyBorder(6, 10, 6, 10)
            ));
        }
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL_FONT);
        l.setForeground(TEXT);
        return l;
    }
}
