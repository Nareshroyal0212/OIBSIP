package com.oasis.reservation.ui;

import com.oasis.reservation.db.ReservationDAO;
import com.oasis.reservation.db.TrainDAO;
import com.oasis.reservation.model.User;
import com.oasis.reservation.util.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private final User currentUser;
    private final JTabbedPane tabs = new JTabbedPane();
    private final BookingsPanel bookingsPanel;
    private final CancellationPanel cancellationPanel;

    public MainFrame(User currentUser) {
        super("RailReserve — Online Reservation System");
        this.currentUser = currentUser;

        TrainDAO trainDAO = new TrainDAO();
        ReservationDAO reservationDAO = new ReservationDAO();

        this.cancellationPanel = new CancellationPanel(reservationDAO, this::refreshBookingsSafe);
        this.bookingsPanel = new BookingsPanel(currentUser, reservationDAO, this::openInCancelTab);
        ReservationPanel reservationPanel = new ReservationPanel(
                currentUser, trainDAO, reservationDAO, this::refreshBookingsSafe
        );

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(880, 620));
        setSize(940, 650);
        buildUi(reservationPanel);
        setLocationRelativeTo(null);
    }

    private void buildUi(ReservationPanel reservationPanel) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(new EmptyBorder(14, 22, 14, 22));

        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 2));
        brand.setOpaque(false);
        JLabel title = new JLabel("RailReserve");
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Online Train Reservation & PNR Cancellation System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(214, 232, 245));
        brand.add(title);
        brand.add(subtitle);

        JLabel welcomeLabel = new JLabel("Signed in as " + currentUser.getFullName()
                + " (" + currentUser.getUsername() + ")");
        welcomeLabel.setFont(UiTheme.BODY_FONT);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        welcomeLabel.setBorder(new EmptyBorder(0, 12, 0, 14));

        JButton logoutButton = new JButton("Logout") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(14, 46, 72) : UiTheme.PRIMARY_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoutButton.setFont(UiTheme.LABEL_FONT);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setContentAreaFilled(false);
        logoutButton.setOpaque(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setRolloverEnabled(true);
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.setBorder(new EmptyBorder(7, 14, 7, 14));
        logoutButton.addActionListener(e -> logout());

        JPanel logoutWrap = new JPanel(new GridBagLayout());
        logoutWrap.setOpaque(false);
        logoutWrap.add(logoutButton);

        header.add(brand, BorderLayout.WEST);
        header.add(welcomeLabel, BorderLayout.CENTER);
        header.add(logoutWrap, BorderLayout.EAST);

        tabs.setFont(UiTheme.LABEL_FONT);
        tabs.setBorder(new EmptyBorder(10, 14, 0, 14));
        tabs.addTab("  Book Ticket  ", reservationPanel);
        tabs.addTab("  Cancel Ticket  ", cancellationPanel);
        tabs.addTab("  Bookings  ", bookingsPanel);

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void refreshBookingsSafe() {
        bookingsPanel.refreshBookings();
    }

    private void openInCancelTab(String pnr) {
        tabs.setSelectedIndex(1);
        cancellationPanel.loadPnr(pnr);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Log out of " + currentUser.getUsername() + "?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
