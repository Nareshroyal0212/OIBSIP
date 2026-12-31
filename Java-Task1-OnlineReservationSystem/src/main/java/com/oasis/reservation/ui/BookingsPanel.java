package com.oasis.reservation.ui;

import com.oasis.reservation.db.ReservationDAO;
import com.oasis.reservation.model.Reservation;
import com.oasis.reservation.model.User;
import com.oasis.reservation.util.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

public class BookingsPanel extends JPanel {
    private static final String[] COLUMNS = {
            "PNR", "Passenger", "Train No", "Train Name", "Class", "Journey Date", "Route", "Booked By"
    };

    private final User currentUser;
    private final ReservationDAO reservationDAO;
    private final Consumer<String> onCancelSelectedPnr;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JCheckBox showAllBox = new JCheckBox("Show all users' bookings");
    private final JLabel countLabel = new JLabel("0 bookings");

    public BookingsPanel(User currentUser, ReservationDAO reservationDAO,
                         Consumer<String> onCancelSelectedPnr) {
        this.currentUser = currentUser;
        this.reservationDAO = reservationDAO;
        this.onCancelSelectedPnr = onCancelSelectedPnr;

        this.tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.table = new JTable(tableModel);

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(18, 22, 18, 22));
        buildUi();
        refreshBookings();
    }

    private void buildUi() {
        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel title = new JLabel("Recent Reservations");
        title.setFont(UiTheme.SECTION_FONT);
        title.setForeground(UiTheme.TEXT);
        left.add(title);

        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(UiTheme.MUTED);
        left.add(countLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        showAllBox.setOpaque(false);
        showAllBox.setFont(UiTheme.BODY_FONT);
        showAllBox.setSelected("admin".equalsIgnoreCase(currentUser.getUsername()));
        showAllBox.addActionListener(e -> refreshBookings());

        JButton refreshButton = UiTheme.createSecondaryButton("Refresh");
        refreshButton.setBorder(new EmptyBorder(6, 12, 6, 12));
        refreshButton.addActionListener(e -> refreshBookings());

        right.add(showAllBox);
        right.add(refreshButton);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        table.setFont(UiTheme.BODY_FONT);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UiTheme.LABEL_FONT);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton sendToCancelButton = UiTheme.createDangerButton("Open Selected in Cancel Tab");
        sendToCancelButton.addActionListener(e -> sendSelectedPnr());
        footer.add(sendToCancelButton);

        card.add(header, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void refreshBookings() {
        try {
            List<Reservation> list = showAllBox.isSelected()
                    ? reservationDAO.findAll()
                    : reservationDAO.findByUser(currentUser.getUsername());

            tableModel.setRowCount(0);
            for (Reservation r : list) {
                tableModel.addRow(new Object[]{
                        r.getPnr(),
                        r.getPassengerName(),
                        r.getTrainNumber(),
                        r.getTrainName(),
                        r.getClassType(),
                        r.getJourneyDate(),
                        r.getSourceStation() + " -> " + r.getDestinationStation(),
                        r.getBookedBy()
                });
            }
            countLabel.setText("(" + list.size() + (list.size() == 1 ? " booking)" : " bookings)"));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load reservations:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void sendSelectedPnr() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a booking row first.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        String pnr = String.valueOf(tableModel.getValueAt(row, 0));
        if (onCancelSelectedPnr != null) {
            onCancelSelectedPnr.accept(pnr);
        }
    }
}
