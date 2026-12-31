package com.oasis.reservation.ui;

import com.oasis.reservation.db.ReservationDAO;
import com.oasis.reservation.db.TrainDAO;
import com.oasis.reservation.model.Reservation;
import com.oasis.reservation.model.Train;
import com.oasis.reservation.model.User;
import com.oasis.reservation.util.UiTheme;
import com.oasis.reservation.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ReservationPanel extends JPanel {
    private static final String[] CLASS_TYPES = {
            "Sleeper (SL)",
            "AC 3 Tier (3A)",
            "AC 2 Tier (2A)",
            "AC First Class (1A)",
            "Chair Car (CC)",
            "Second Sitting (2S)"
    };

    private final User currentUser;
    private final TrainDAO trainDAO;
    private final ReservationDAO reservationDAO;
    private final Runnable onBookingChanged;

    private final JTextField passengerNameField = new JTextField(22);
    private final JTextField trainNumberField = new JTextField(12);
    private final JTextField trainNameField = new JTextField(22);
    private final JComboBox<String> classTypeBox = new JComboBox<>(CLASS_TYPES);
    private final JTextField journeyDateField = new JTextField(14);
    private final JTextField sourceField = new JTextField(22);
    private final JTextField destinationField = new JTextField(22);
    private final JLabel trainStatusLabel = new JLabel("Enter a train number or pick from the directory.");

    private Train matchedTrain;

    public ReservationPanel(User currentUser, TrainDAO trainDAO,
                            ReservationDAO reservationDAO, Runnable onBookingChanged) {
        this.currentUser = currentUser;
        this.trainDAO = trainDAO;
        this.reservationDAO = reservationDAO;
        this.onBookingChanged = onBookingChanged;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(18, 22, 18, 22));
        buildUi();
        attachTrainLookup();
    }

    private void buildUi() {
        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Book a New Ticket");
        title.setFont(UiTheme.SECTION_FONT);
        title.setForeground(UiTheme.TEXT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 8, 2, 8);
        card.add(title, gbc);

        JLabel helper = new JLabel("Fill in passenger and journey details. Train name auto-populates from train number.");
        helper.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        helper.setForeground(UiTheme.MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 8, 14, 8);
        card.add(helper, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 8, 6, 8);

        UiTheme.styleInput(passengerNameField);
        UiTheme.styleInput(trainNumberField);
        UiTheme.styleInput(trainNameField);
        trainNameField.setEditable(false);
        trainNameField.setBackground(new Color(241, 245, 249));
        UiTheme.styleInput(classTypeBox);
        UiTheme.styleInput(journeyDateField);
        journeyDateField.setText(LocalDate.now().plusDays(1).format(ValidationUtil.DATE_FORMAT));
        UiTheme.styleInput(sourceField);
        UiTheme.styleInput(destinationField);

        addRow(card, gbc, 2, "Passenger Name *", passengerNameField);

        JPanel trainNumberRow = new JPanel(new BorderLayout(8, 0));
        trainNumberRow.setOpaque(false);
        trainNumberRow.add(trainNumberField, BorderLayout.CENTER);
        JButton browseTrainsButton = UiTheme.createSecondaryButton("Browse Trains");
        browseTrainsButton.setBorder(new EmptyBorder(6, 12, 6, 12));
        browseTrainsButton.addActionListener(e -> showTrainPicker());
        trainNumberRow.add(browseTrainsButton, BorderLayout.EAST);
        addRow(card, gbc, 3, "Train Number *", trainNumberRow);

        trainStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        trainStatusLabel.setForeground(UiTheme.MUTED);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.insets = new Insets(-4, 8, 4, 8);
        card.add(trainStatusLabel, gbc);

        gbc.insets = new Insets(6, 8, 6, 8);
        addRow(card, gbc, 5, "Train Name (Auto)", trainNameField);
        addRow(card, gbc, 6, "Class Type *", classTypeBox);
        addRow(card, gbc, 7, "Date of Journey (YYYY-MM-DD) *", journeyDateField);
        addRow(card, gbc, 8, "Source Station *", sourceField);
        addRow(card, gbc, 9, "Destination Station *", destinationField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton clearButton = UiTheme.createSecondaryButton("Clear Form");
        JButton bookButton = UiTheme.createPrimaryButton("Book Ticket");
        actions.add(clearButton);
        actions.add(bookButton);

        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 0, 8);
        card.add(actions, gbc);

        clearButton.addActionListener(e -> clearForm());
        bookButton.addActionListener(e -> handleBooking());

        JPanel topAnchor = new JPanel(new BorderLayout());
        topAnchor.setOpaque(false);
        topAnchor.add(card, BorderLayout.NORTH);
        add(topAnchor, BorderLayout.CENTER);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(UiTheme.createLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(input, gbc);
    }

    private void attachTrainLookup() {
        trainNumberField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                lookupTrain();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                lookupTrain();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                lookupTrain();
            }
        });
    }

    private void lookupTrain() {
        String raw = trainNumberField.getText().trim();
        if (raw.isEmpty()) {
            matchedTrain = null;
            trainNameField.setText("");
            trainStatusLabel.setText("Enter a train number or pick from the directory.");
            trainStatusLabel.setForeground(UiTheme.MUTED);
            return;
        }
        if (!raw.matches("\\d+")) {
            matchedTrain = null;
            trainNameField.setText("");
            trainStatusLabel.setText("Train number must contain digits only.");
            trainStatusLabel.setForeground(UiTheme.DANGER);
            return;
        }
        Integer trainNo = ValidationUtil.parseTrainNumber(raw);
        if (trainNo == null) {
            matchedTrain = null;
            trainNameField.setText("");
            trainStatusLabel.setText("Keep typing (4-6 digit train number)...");
            trainStatusLabel.setForeground(UiTheme.MUTED);
            return;
        }

        try {
            Optional<Train> result = trainDAO.findByNumber(trainNo);
            if (result.isPresent()) {
                matchedTrain = result.get();
                trainNameField.setText(matchedTrain.getTrainName());
                if (ValidationUtil.isBlank(sourceField.getText())) {
                    sourceField.setText(matchedTrain.getSourceStation());
                }
                if (ValidationUtil.isBlank(destinationField.getText())) {
                    destinationField.setText(matchedTrain.getDestinationStation());
                }
                trainStatusLabel.setText("Matched: " + matchedTrain.getSourceStation()
                        + " -> " + matchedTrain.getDestinationStation());
                trainStatusLabel.setForeground(UiTheme.SUCCESS);
            } else {
                matchedTrain = null;
                trainNameField.setText("");
                trainStatusLabel.setText("No train found with number " + trainNo + ". Click Browse Trains.");
                trainStatusLabel.setForeground(UiTheme.DANGER);
            }
        } catch (SQLException ex) {
            matchedTrain = null;
            trainStatusLabel.setText("Error looking up train.");
            trainStatusLabel.setForeground(UiTheme.DANGER);
        }
    }

    private void showTrainPicker() {
        try {
            List<Train> trains = trainDAO.findAll();
            if (trains.isEmpty()) {
                showWarning("No trains are currently available.");
                return;
            }
            Train selected = (Train) JOptionPane.showInputDialog(
                    this,
                    "Select a train to auto-fill its number, name, and default route:",
                    "Available Trains",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    trains.toArray(new Train[0]),
                    trains.get(0)
            );
            if (selected != null) {
                sourceField.setText("");
                destinationField.setText("");
                trainNumberField.setText(String.valueOf(selected.getTrainNumber()));
                sourceField.setText(selected.getSourceStation());
                destinationField.setText(selected.getDestinationStation());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load train directory:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleBooking() {
        String passenger = passengerNameField.getText().trim();
        String trainNoText = trainNumberField.getText().trim();
        String dateText = journeyDateField.getText().trim();
        String source = sourceField.getText().trim();
        String destination = destinationField.getText().trim();
        String classType = String.valueOf(classTypeBox.getSelectedItem());

        if (ValidationUtil.isBlank(passenger) || ValidationUtil.isBlank(trainNoText)
                || ValidationUtil.isBlank(dateText) || ValidationUtil.isBlank(source)
                || ValidationUtil.isBlank(destination)) {
            showWarning("Please fill in all required fields.");
            return;
        }

        Integer trainNo = ValidationUtil.parseTrainNumber(trainNoText);
        if (trainNo == null) {
            showWarning("Train number must be a valid 4-6 digit numeric value.");
            trainNumberField.requestFocusInWindow();
            return;
        }

        try {
            Optional<Train> trainOpt = trainDAO.findByNumber(trainNo);
            if (trainOpt.isEmpty()) {
                showWarning("Train number " + trainNo + " was not found. Use Browse Trains to select a valid train.");
                trainNumberField.requestFocusInWindow();
                return;
            }
            matchedTrain = trainOpt.get();
            trainNameField.setText(matchedTrain.getTrainName());

            LocalDate journeyDate = ValidationUtil.parseValidDate(dateText);
            if (journeyDate == null) {
                showWarning("Invalid date format. Please use YYYY-MM-DD (for example, "
                        + LocalDate.now().plusDays(2).format(ValidationUtil.DATE_FORMAT) + ").");
                journeyDateField.requestFocusInWindow();
                return;
            }
            if (journeyDate.isBefore(LocalDate.now())) {
                showWarning("Date of journey cannot be in the past.");
                journeyDateField.requestFocusInWindow();
                return;
            }
            if (source.equalsIgnoreCase(destination)) {
                showWarning("Source and destination stations cannot be the same.");
                destinationField.requestFocusInWindow();
                return;
            }

            Reservation saved = reservationDAO.createReservation(
                    passenger,
                    matchedTrain.getTrainNumber(),
                    matchedTrain.getTrainName(),
                    classType,
                    journeyDate.format(ValidationUtil.DATE_FORMAT),
                    source,
                    destination,
                    currentUser.getUsername()
            );

            showConfirmationDialog(saved);
            clearForm();
            if (onBookingChanged != null) {
                onBookingChanged.run();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save reservation:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showConfirmationDialog(Reservation r) {
        String message = String.format(
                "<html><div style='font-family:Segoe UI;font-size:12px;width:320px;'>"
                        + "<b style='color:#15803d;font-size:14px;'>Reservation Confirmed!</b><br><br>"
                        + "<table cellpadding='3'>"
                        + "<tr><td><b>PNR Number:</b></td><td><b style='color:#184e77;'>%s</b></td></tr>"
                        + "<tr><td><b>Passenger:</b></td><td>%s</td></tr>"
                        + "<tr><td><b>Train:</b></td><td>%d — %s</td></tr>"
                        + "<tr><td><b>Class:</b></td><td>%s</td></tr>"
                        + "<tr><td><b>Journey Date:</b></td><td>%s</td></tr>"
                        + "<tr><td><b>Route:</b></td><td>%s &rarr; %s</td></tr>"
                        + "<tr><td><b>Booked By:</b></td><td>%s</td></tr>"
                        + "</table><br>"
                        + "<span style='color:#64748b;'>Please save your PNR for future lookup or cancellation.</span>"
                        + "</div></html>",
                escapeHtml(r.getPnr()),
                escapeHtml(r.getPassengerName()),
                r.getTrainNumber(),
                escapeHtml(r.getTrainName()),
                escapeHtml(r.getClassType()),
                escapeHtml(r.getJourneyDate()),
                escapeHtml(r.getSourceStation()),
                escapeHtml(r.getDestinationStation()),
                escapeHtml(r.getBookedBy())
        );

        JOptionPane.showMessageDialog(this, message, "Booking Confirmation", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearForm() {
        passengerNameField.setText("");
        trainNumberField.setText("");
        trainNameField.setText("");
        classTypeBox.setSelectedIndex(0);
        journeyDateField.setText(LocalDate.now().plusDays(1).format(ValidationUtil.DATE_FORMAT));
        sourceField.setText("");
        destinationField.setText("");
        matchedTrain = null;
        passengerNameField.requestFocusInWindow();
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
