package com.oasis.reservation.ui;

import com.oasis.reservation.db.ReservationDAO;
import com.oasis.reservation.model.Reservation;
import com.oasis.reservation.util.UiTheme;
import com.oasis.reservation.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Optional;

public class CancellationPanel extends JPanel {
    private final ReservationDAO reservationDAO;
    private final Runnable onBookingChanged;

    private final JTextField pnrField = new JTextField(16);
    private final JLabel statusLabel = new JLabel("Enter a PNR number to retrieve booking details.");
    private final JButton cancelBookingButton = UiTheme.createDangerButton("Confirm Cancellation");

    private final JLabel pnrValue = createValueLabel();
    private final JLabel passengerValue = createValueLabel();
    private final JLabel trainValue = createValueLabel();
    private final JLabel classValue = createValueLabel();
    private final JLabel dateValue = createValueLabel();
    private final JLabel routeValue = createValueLabel();
    private final JLabel bookedByValue = createValueLabel();
    private final JLabel bookedAtValue = createValueLabel();

    private Reservation fetchedReservation;

    public CancellationPanel(ReservationDAO reservationDAO, Runnable onBookingChanged) {
        this.reservationDAO = reservationDAO;
        this.onBookingChanged = onBookingChanged;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(18, 22, 18, 22));
        buildUi();
        clearDetails();
    }

    public void loadPnr(String pnr) {
        pnrField.setText(ValidationUtil.normalizePnr(pnr));
        fetchBooking();
    }

    private void buildUi() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);

        JPanel searchCard = UiTheme.createCardPanel();
        searchCard.setLayout(new BorderLayout(0, 10));
        searchCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("Cancel Reservation");
        title.setFont(UiTheme.SECTION_FONT);
        title.setForeground(UiTheme.TEXT);

        JLabel subtitle = new JLabel("Look up a reservation using its PNR number before cancelling.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(UiTheme.MUTED);

        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(subtitle);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        searchRow.add(UiTheme.createLabel("PNR Number:"));
        UiTheme.styleInput(pnrField);
        pnrField.setFont(UiTheme.MONO_FONT);
        searchRow.add(pnrField);
        JButton fetchButton = UiTheme.createPrimaryButton("Fetch Booking");
        searchRow.add(fetchButton);

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(UiTheme.MUTED);

        searchCard.add(titleGroup, BorderLayout.NORTH);
        searchCard.add(searchRow, BorderLayout.CENTER);
        searchCard.add(statusLabel, BorderLayout.SOUTH);

        JPanel detailsCard = UiTheme.createCardPanel();
        detailsCard.setLayout(new BorderLayout(0, 14));
        detailsCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detailsTitle = new JLabel("Booking Details");
        detailsTitle.setFont(UiTheme.SECTION_FONT);
        detailsTitle.setForeground(UiTheme.TEXT);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 10));
        grid.setOpaque(false);
        addDetailRow(grid, "PNR Number", pnrValue);
        addDetailRow(grid, "Passenger Name", passengerValue);
        addDetailRow(grid, "Train", trainValue);
        addDetailRow(grid, "Class Type", classValue);
        addDetailRow(grid, "Date of Journey", dateValue);
        addDetailRow(grid, "Route", routeValue);
        addDetailRow(grid, "Booked By", bookedByValue);
        addDetailRow(grid, "Booked At", bookedAtValue);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton clearButton = UiTheme.createSecondaryButton("Clear");
        footer.add(clearButton);
        footer.add(cancelBookingButton);

        detailsCard.add(detailsTitle, BorderLayout.NORTH);
        detailsCard.add(grid, BorderLayout.CENTER);
        detailsCard.add(footer, BorderLayout.SOUTH);

        wrapper.add(searchCard);
        wrapper.add(Box.createVerticalStrut(14));
        wrapper.add(detailsCard);

        fetchButton.addActionListener(e -> fetchBooking());
        pnrField.addActionListener(e -> fetchBooking());
        clearButton.addActionListener(e -> {
            pnrField.setText("");
            clearDetails();
            statusLabel.setText("Enter a PNR number to retrieve booking details.");
            statusLabel.setForeground(UiTheme.MUTED);
        });
        cancelBookingButton.addActionListener(e -> confirmCancellation());

        add(wrapper, BorderLayout.NORTH);
    }

    private void addDetailRow(JPanel grid, String label, JLabel value) {
        JPanel cell = new JPanel(new BorderLayout(0, 2));
        cell.setOpaque(false);
        JLabel key = new JLabel(label);
        key.setFont(new Font("Segoe UI", Font.BOLD, 11));
        key.setForeground(UiTheme.MUTED);
        cell.add(key, BorderLayout.NORTH);
        cell.add(value, BorderLayout.CENTER);
        grid.add(cell);
    }

    private static JLabel createValueLabel() {
        JLabel label = new JLabel("—");
        label.setFont(UiTheme.BODY_FONT);
        label.setForeground(UiTheme.TEXT);
        return label;
    }

    private void fetchBooking() {
        String pnr = ValidationUtil.normalizePnr(pnrField.getText());
        if (ValidationUtil.isBlank(pnr)) {
            JOptionPane.showMessageDialog(this, "Please enter a PNR number.", "Validation", JOptionPane.WARNING_MESSAGE);
            pnrField.requestFocusInWindow();
            return;
        }
        pnrField.setText(pnr);

        try {
            Optional<Reservation> result = reservationDAO.findByPnr(pnr);
            if (result.isPresent()) {
                fetchedReservation = result.get();
                displayReservation(fetchedReservation);
                statusLabel.setText("Booking found. Review details below and click Confirm Cancellation if needed.");
                statusLabel.setForeground(UiTheme.SUCCESS);
                cancelBookingButton.setEnabled(true);
            } else {
                clearDetails();
                statusLabel.setText("No booking found for PNR: " + pnr);
                statusLabel.setForeground(UiTheme.DANGER);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error fetching booking:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void displayReservation(Reservation r) {
        pnrValue.setText(r.getPnr());
        pnrValue.setFont(UiTheme.MONO_FONT);
        pnrValue.setForeground(UiTheme.PRIMARY);
        passengerValue.setText(r.getPassengerName());
        trainValue.setText(r.getTrainNumber() + " — " + r.getTrainName());
        classValue.setText(r.getClassType());
        dateValue.setText(r.getJourneyDate());
        routeValue.setText(r.getSourceStation() + " -> " + r.getDestinationStation());
        bookedByValue.setText(r.getBookedBy());
        bookedAtValue.setText(r.getBookedAt());
    }

    private void clearDetails() {
        fetchedReservation = null;
        pnrValue.setText("—");
        pnrValue.setFont(UiTheme.BODY_FONT);
        pnrValue.setForeground(UiTheme.TEXT);
        passengerValue.setText("—");
        trainValue.setText("—");
        classValue.setText("—");
        dateValue.setText("—");
        routeValue.setText("—");
        bookedByValue.setText("—");
        bookedAtValue.setText("—");
        cancelBookingButton.setEnabled(false);
    }

    private void confirmCancellation() {
        if (fetchedReservation == null) {
            return;
        }
        String pnr = fetchedReservation.getPnr();
        String passenger = fetchedReservation.getPassengerName();
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel booking " + pnr + " for " + passenger + "?\n"
                        + "This action cannot be undone.",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean deleted = reservationDAO.deleteByPnr(pnr);
            if (deleted) {
                JOptionPane.showMessageDialog(
                        this,
                        "Booking " + pnr + " has been cancelled and removed from the system.",
                        "Cancellation Complete",
                        JOptionPane.INFORMATION_MESSAGE
                );
                pnrField.setText("");
                clearDetails();
                statusLabel.setText("Last action: Booking " + pnr + " was cancelled.");
                statusLabel.setForeground(UiTheme.SUCCESS);
                if (onBookingChanged != null) {
                    onBookingChanged.run();
                }
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Booking " + pnr + " could not be found (it may have already been cancelled).",
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE
                );
                clearDetails();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error cancelling booking:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
