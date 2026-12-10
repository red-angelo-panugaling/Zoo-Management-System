package zams_ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import zams_model.AnimalHistory;
import zams_model.AnimalHistoryDAO;

public class AnimalHistoryForm extends JFrame {

    private static final Color BG_CANVAS = ZamsTheme.CANVAS;
    private static final Color BG_CARD = ZamsTheme.SURFACE;
    private static final Color BG_SUBTLE = new Color(0xE8, 0xEE, 0xE4);
    private static final Color ACCENT_SAGE = ZamsTheme.PRIMARY;
    private static final Color ACCENT_BLUE = ZamsTheme.INFORMATION;
    private static final Color TEXT_PRIMARY = ZamsTheme.TEXT_PRIMARY;
    private static final Color TEXT_SECONDARY = ZamsTheme.TEXT_SECONDARY;
    private static final Color BORDER_NEUTRAL = ZamsTheme.BORDER;
    private final int currentUserId;
    private final String currentUsername;
    private final DashboardForm returnToDashboard;
    private final AnimalHistoryDAO historyDAO = new AnimalHistoryDAO();

    private final List<AnimalHistory> deathRecords = new ArrayList<>();
    private final List<AnimalHistory> transferRecords = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    private JPanel rootPanel;
    private JPanel pageHeader;
    private JLabel titleLabel;
    private JLabel descriptionLabel;
    private JTextField searchField;
    private JComboBox<String> eventFilter;
    private JTextField fromDateField;
    private JTextField toDateField;
    private JButton refreshButton;
    private JButton backButton;
    private JButton detailsButton;
    private JTable historyTable;
    private JLabel recordCountLabel;
    private JLabel emptyLabel;
    private DefaultTableModel tableModel;
    private boolean embeddedMode;

    public AnimalHistoryForm(int userId, String username) {
        this(userId, username, null);
    }

    public AnimalHistoryForm(int userId, String username, DashboardForm dashboard) {
        this.currentUserId = userId;
        this.currentUsername = (username != null && !username.trim().isEmpty()) ? username.trim() : "User";
        this.returnToDashboard = dashboard;
        initComponents();
        applyStyling();
        loadHistory();
        setLocationRelativeTo(dashboard);
    }

    public AnimalHistoryForm(int userId) {
        this(userId, "");
    }

    public AnimalHistoryForm() {
        this(0, "Guest");
    }

    private void initComponents() {
        setTitle("Animal History");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 700));

        rootPanel = new JPanel(new BorderLayout(16, 16));
        rootPanel.setBackground(BG_CANVAS);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_CANVAS);

        JPanel heading = new JPanel();
        heading.setLayout(new javax.swing.BoxLayout(heading, javax.swing.BoxLayout.Y_AXIS));
        heading.setBackground(BG_CANVAS);
        titleLabel = new JLabel("Animal History");
        descriptionLabel = new JLabel("Review deceased and transferred animal records");
        titleLabel.setForeground(TEXT_PRIMARY);
        descriptionLabel.setForeground(TEXT_SECONDARY);
        heading.add(titleLabel);
        heading.add(descriptionLabel);

        backButton = createButton("Back", BG_CARD, TEXT_PRIMARY);
        backButton.addActionListener(e -> backToDashboard());
        refreshButton = createButton("Refresh", ACCENT_SAGE, Color.WHITE);
        refreshButton.addActionListener(e -> loadHistory());

        JPanel headerActions = new JPanel();
        headerActions.setBackground(BG_CANVAS);
        headerActions.add(backButton);
        headerActions.add(refreshButton);

        header.add(heading, BorderLayout.WEST);
        header.add(headerActions, BorderLayout.EAST);

        JPanel toolbar = new JPanel();
        toolbar.setLayout(new javax.swing.BoxLayout(toolbar, javax.swing.BoxLayout.Y_AXIS));
        toolbar.setBackground(BG_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JPanel searchRow = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 3));
        searchRow.setOpaque(false);

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(ZamsTheme.LABEL);
        searchLabel.setForeground(TEXT_SECONDARY);
        searchField = new JTextField(24);
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });

        JLabel filterLabel = new JLabel("Event");
        filterLabel.setFont(ZamsTheme.LABEL);
        filterLabel.setForeground(TEXT_SECONDARY);
        eventFilter = new JComboBox<>(new String[]{"All History", "Death Records", "Transfer Records"});
        eventFilter.setPreferredSize(new Dimension(150, 34));
        eventFilter.addActionListener(e -> applyFilters());

        JLabel fromLabel = new JLabel("From");
        fromLabel.setFont(ZamsTheme.LABEL);
        fromLabel.setForeground(TEXT_SECONDARY);
        fromDateField = new JTextField(10);
        fromDateField.setToolTipText("Event date from (yyyy-MM-dd)");
        fromDateField.setPreferredSize(new Dimension(100, 34));
        fromDateField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });

        JLabel toLabel = new JLabel("To");
        toLabel.setFont(ZamsTheme.LABEL);
        toLabel.setForeground(TEXT_SECONDARY);
        toDateField = new JTextField(10);
        toDateField.setToolTipText("Event date through (yyyy-MM-dd)");
        toDateField.setPreferredSize(new Dimension(100, 34));
        toDateField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });

        JButton clearButton = createButton("Clear", BG_CARD, TEXT_PRIMARY);
        clearButton.addActionListener(e -> clearFilters());

        searchRow.add(searchLabel);
        searchRow.add(searchField);
        searchRow.add(filterLabel);
        searchRow.add(eventFilter);

        JPanel dateRow = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 3));
        dateRow.setOpaque(false);
        dateRow.add(fromLabel);
        dateRow.add(fromDateField);
        dateRow.add(toLabel);
        dateRow.add(toDateField);
        dateRow.add(clearButton);
        toolbar.add(searchRow);
        toolbar.add(dateRow);

        tableModel = new DefaultTableModel(
                new Object[]{"Event", "Record ID", "Animal Type", "Animal Name",
                        "Arrival Date", "Event Date", "Details"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(tableModel);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setRowHeight(34);
        historyTable.setAutoCreateRowSorter(false);

        historyTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(6).setPreferredWidth(260);

        JScrollPane tableScroll = new JScrollPane(historyTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL));
        tableScroll.getViewport().setBackground(BG_CARD);

        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setBackground(BG_CARD);
        recordCountLabel = new JLabel("0 records");
        recordCountLabel.setForeground(TEXT_SECONDARY);
        detailsButton = createButton("View Details", ACCENT_BLUE, Color.WHITE);
        detailsButton.setEnabled(false);
        detailsButton.addActionListener(e -> showSelectedDetails());
        tableHeader.add(recordCountLabel, BorderLayout.WEST);
        tableHeader.add(detailsButton, BorderLayout.EAST);

        emptyLabel = new JLabel("No history records match your filters.");
        emptyLabel.setForeground(TEXT_SECONDARY);
        emptyLabel.setHorizontalAlignment(JLabel.CENTER);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        tableCard.add(emptyLabel, BorderLayout.SOUTH);
        emptyLabel.setVisible(false);

        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                detailsButton.setEnabled(historyTable.getSelectedRow() != -1);
            }
        });

        pageHeader = new JPanel(new BorderLayout(0, 12));
        pageHeader.setOpaque(false);
        pageHeader.add(header, BorderLayout.NORTH);
        pageHeader.add(toolbar, BorderLayout.SOUTH);
        rootPanel.add(pageHeader, BorderLayout.NORTH);
        rootPanel.add(tableCard, BorderLayout.CENTER);

        setContentPane(rootPanel);
        pack();
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(ZamsTheme.BUTTON);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(foreground.equals(Color.WHITE) ? background : BORDER_NEUTRAL),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        button.setOpaque(true);
        return button;
    }

    private void applyStyling() {
        titleLabel.setFont(ZamsTheme.PAGE_TITLE);
        descriptionLabel.setFont(ZamsTheme.BODY);
        ZamsTheme.styleTextField(searchField);
        ZamsTheme.styleCombo(eventFilter);
        ZamsTheme.styleTextField(fromDateField);
        ZamsTheme.styleTextField(toDateField);

        JTableHeader header = historyTable.getTableHeader();
        header.setBackground(BG_SUBTLE);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(ZamsTheme.LABEL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_NEUTRAL));

        ZamsTheme.styleTable(historyTable);
        historyTable.setSelectionBackground(BG_SUBTLE);
        historyTable.setShowHorizontalLines(true);
        historyTable.setShowVerticalLines(false);

        DefaultTableCellRenderer eventRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, selected, focus, row, column);
                label.setFont(ZamsTheme.LABEL);
                if (!selected) {
                    label.setForeground("Deceased".equals(value)
                            ? ZamsTheme.ERROR : ZamsTheme.INFORMATION);
                }
                return label;
            }
        };
        historyTable.getColumnModel().getColumn(0).setCellRenderer(eventRenderer);
    }

    public JPanel getEmbeddedPanel() {
        embeddedMode = true;
        pageHeader.setVisible(false);
        rootPanel.revalidate();
        return rootPanel;
    }

    public void refreshHistory() {
        loadHistory();
    }

    private void loadHistory() {
        deathRecords.clear();
        transferRecords.clear();
        deathRecords.addAll(historyDAO.getDiedAnimals());
        transferRecords.addAll(historyDAO.getTransferredAnimals());
        clearFilters();
    }

    private void clearFilters() {
        searchField.setText("");
        eventFilter.setSelectedIndex(0);
        fromDateField.setText("");
        toDateField.setText("");
        applyFilters();
    }

    private void applyFilters() {
        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);
        String event = (String) eventFilter.getSelectedItem();
        String query = searchField.getText().trim().toLowerCase();
        java.util.Date fromDate = parseDateField(fromDateField.getText());
        java.util.Date toDate = parseDateField(toDateField.getText());

        if ("All History".equals(event) || "Death Records".equals(event)) {
            for (AnimalHistory record : deathRecords) {
                String details = record.getReason();
                if (matches(query, "Death", record.getAnimalType(), record.getAnimalName(),
                        formatDate(record.getArriveDate()), formatDate(record.getDate()), details)
                        && withinDateRange(record.getDate(), fromDate, toDate)) {
                    tableModel.addRow(new Object[]{
                            "Deceased", record.getId(), record.getAnimalType(),
                            record.getAnimalName(), formatDate(record.getArriveDate()),
                            formatDate(record.getDate()), details
                    });
                }
            }
        }

        if ("All History".equals(event) || "Transfer Records".equals(event)) {
            for (AnimalHistory record : transferRecords) {
                String details = joinDetails(record.getPlace(), record.getReason());
                if (matches(query, "Transfer", record.getAnimalType(), record.getAnimalName(),
                        formatDate(record.getArriveDate()), formatDate(record.getDate()),
                        record.getPlace(), record.getReason())
                        && withinDateRange(record.getDate(), fromDate, toDate)) {
                    tableModel.addRow(new Object[]{
                            "Transferred", record.getId(), record.getAnimalType(),
                            record.getAnimalName(), formatDate(record.getArriveDate()),
                            formatDate(record.getDate()), details
                    });
                }
            }
        }

        int count = tableModel.getRowCount();
        recordCountLabel.setText(count + (count == 1 ? " record" : " records"));
        emptyLabel.setVisible(count == 0);
        detailsButton.setEnabled(false);
    }

    private java.util.Date parseDateField(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return java.sql.Date.valueOf(value.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private boolean withinDateRange(java.util.Date eventDate, java.util.Date fromDate, java.util.Date toDate) {
        if (eventDate == null) {
            return fromDate == null && toDate == null;
        }
        if (fromDate != null && eventDate.before(fromDate)) {
            return false;
        }
        if (toDate != null && eventDate.after(toDate)) {
            return false;
        }
        return true;
    }

    private boolean matches(String query, String... values) {
        if (query.isEmpty()) {
            return true;
        }
        for (String value : values) {
            if (value != null && value.toLowerCase().contains(query)) {
                return true;
            }
        }
        return false;
    }

    private String formatDate(java.util.Date date) {
        return date != null ? dateFormat.format(date) : "";
    }

    private String joinDetails(String place, String reason) {
        if (place == null || place.trim().isEmpty()) {
            return reason == null ? "" : reason;
        }
        if (reason == null || reason.trim().isEmpty()) {
            return place;
        }
        return place + " - " + reason;
    }

    private void showSelectedDetails() {
        int selectedViewRow = historyTable.getSelectedRow();
        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(getDialogParent(), "Select a history record first.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = historyTable.convertRowIndexToModel(selectedViewRow);
        Object eventValue = tableModel.getValueAt(modelRow, 0);
        Object idValue = tableModel.getValueAt(modelRow, 1);
        String event = String.valueOf(eventValue);
        String animalType = String.valueOf(tableModel.getValueAt(modelRow, 2));
        String animalName = String.valueOf(tableModel.getValueAt(modelRow, 3));
        String arrivalDate = String.valueOf(tableModel.getValueAt(modelRow, 4));
        String eventDate = String.valueOf(tableModel.getValueAt(modelRow, 5));
        String details = String.valueOf(tableModel.getValueAt(modelRow, 6));

        StringBuilder message = new StringBuilder();
        message.append("Animal: ").append(animalName).append('\n');
        message.append("Animal Type: ").append(animalType).append('\n');
        message.append("Animal ID: ").append(findAnimalId(event, idValue)).append('\n');
        message.append("Arrival Date: ").append(arrivalDate).append('\n');
        message.append("Event: ").append(event).append('\n');
        message.append("Record ID: ").append(idValue).append('\n');
        message.append("Event Date: ").append(eventDate).append('\n');
        message.append("Details: ").append(details == null || "null".equals(details) ? "" : details);

        JOptionPane.showMessageDialog(getDialogParent(), message.toString(),
                event + " Record Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private String findAnimalId(String event, Object historyRecordId) {
        int recordId = historyRecordId instanceof Integer
                ? (Integer) historyRecordId
                : Integer.parseInt(String.valueOf(historyRecordId));
        List<AnimalHistory> records = "Deceased".equals(event) ? deathRecords : transferRecords;
        for (AnimalHistory record : records) {
            if (record.getId() == recordId) {
                return String.valueOf(record.getAnimalId());
            }
        }
        return "";
    }

    private void backToDashboard() {
        if (embeddedMode && returnToDashboard != null) {
            returnToDashboard.showDashboardFromEmbeddedView();
            return;
        }
        dispose();
        if (returnToDashboard != null) {
            returnToDashboard.setVisible(true);
            returnToDashboard.toFront();
        } else {
            DashboardForm dashboard = new DashboardForm(currentUserId, currentUsername);
            dashboard.setVisible(true);
        }
    }

    private java.awt.Component getDialogParent() {
        return returnToDashboard == null ? this : returnToDashboard;
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new AnimalHistoryForm().setVisible(true));
    }
}
