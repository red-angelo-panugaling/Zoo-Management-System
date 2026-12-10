package zams_ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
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
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import zams_model.AnimalHistory;
import zams_model.AnimalHistoryDAO;

public class AnimalHistoryForm extends JFrame {

    private static final Color BG_CANVAS = new Color(0xF5, 0xF6, 0xF4);
    private static final Color BG_CARD = new Color(0xFF, 0xFF, 0xFF);
    private static final Color BG_SUBTLE = new Color(0xEB, 0xF1, 0xEA);
    private static final Color ACCENT_SAGE = new Color(0x6B, 0x8E, 0x6B);
    private static final Color ACCENT_SAGE_HOVER = new Color(0x5A, 0x7A, 0x5A);
    private static final Color ACCENT_BLUE = new Color(0x4A, 0x6B, 0x82);
    private static final Color TEXT_PRIMARY = new Color(0x24, 0x2B, 0x26);
    private static final Color TEXT_SECONDARY = new Color(0x5F, 0x6B, 0x62);
    private static final Color BORDER_NEUTRAL = new Color(0xDC, 0xE2, 0xDC);
    private static final Color STATUS_ERROR = new Color(0xB8, 0x4A, 0x4A);

    private final int currentUserId;
    private final String currentUsername;
    private final AnimalHistoryDAO historyDAO = new AnimalHistoryDAO();

    private final List<AnimalHistory> deathRecords = new ArrayList<>();
    private final List<AnimalHistory> transferRecords = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    private JPanel rootPanel;
    private JLabel titleLabel;
    private JLabel descriptionLabel;
    private JTextField searchField;
    private JComboBox<String> eventFilter;
    private JButton refreshButton;
    private JButton backButton;
    private JButton deleteButton;
    private JTable historyTable;
    private JLabel recordCountLabel;
    private JLabel emptyLabel;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;

    public AnimalHistoryForm(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = (username != null && !username.trim().isEmpty()) ? username.trim() : "User";
        initComponents();
        applyStyling();
        loadHistory();
        setLocationRelativeTo(null);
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

        JPanel toolbar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 8));
        toolbar.setBackground(BG_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel searchLabel = new JLabel("Search");
        searchField = new JTextField(24);
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });

        JLabel filterLabel = new JLabel("Event");
        eventFilter = new JComboBox<>(new String[]{"All History", "Death Records", "Transfer Records"});
        eventFilter.setPreferredSize(new Dimension(150, 34));
        eventFilter.addActionListener(e -> applyFilters());

        JButton clearButton = createButton("Clear", BG_CARD, TEXT_PRIMARY);
        clearButton.addActionListener(e -> clearFilters());

        toolbar.add(searchLabel);
        toolbar.add(searchField);
        toolbar.add(filterLabel);
        toolbar.add(eventFilter);
        toolbar.add(clearButton);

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
        tableSorter = new TableRowSorter<>(tableModel);
        historyTable.setRowSorter(tableSorter);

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
        deleteButton = createButton("Delete Selected", BG_CARD, STATUS_ERROR);
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> deleteSelectedRecord());
        tableHeader.add(recordCountLabel, BorderLayout.WEST);
        tableHeader.add(deleteButton, BorderLayout.EAST);

        emptyLabel = new JLabel("No history records match your filters.");
        emptyLabel.setForeground(TEXT_SECONDARY);
        emptyLabel.setHorizontalAlignment(JLabel.CENTER);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(BG_CANVAS);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        tableCard.add(emptyLabel, BorderLayout.SOUTH);
        emptyLabel.setVisible(false);

        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                deleteButton.setEnabled(historyTable.getSelectedRow() != -1);
            }
        });

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setBackground(BG_CANVAS);
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.SOUTH);
        center.remove(toolbar);
        rootPanel.add(north, BorderLayout.NORTH);
        rootPanel.add(tableCard, BorderLayout.CENTER);

        setContentPane(rootPanel);
        pack();
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background == BG_CARD ? BORDER_NEUTRAL : background),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        button.setOpaque(true);
        return button;
    }

    private void applyStyling() {
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        eventFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = historyTable.getTableHeader();
        header.setBackground(BG_SUBTLE);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_NEUTRAL));

        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyTable.setForeground(TEXT_PRIMARY);
        historyTable.setGridColor(BORDER_NEUTRAL);
        historyTable.setSelectionBackground(BG_SUBTLE);
        historyTable.setSelectionForeground(TEXT_PRIMARY);
        historyTable.setShowHorizontalLines(true);
        historyTable.setShowVerticalLines(false);

        DefaultTableCellRenderer eventRenderer = new DefaultTableCellRenderer();
        eventRenderer.setFont(new Font("Segoe UI", Font.BOLD, 12));
        historyTable.getColumnModel().getColumn(0).setCellRenderer(eventRenderer);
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
        applyFilters();
    }

    private void applyFilters() {
        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);
        String event = (String) eventFilter.getSelectedItem();
        String query = searchField.getText().trim().toLowerCase();

        if ("All History".equals(event) || "Death Records".equals(event)) {
            for (AnimalHistory record : deathRecords) {
                String details = record.getReason();
                if (matches(query, "Death", record.getAnimalType(), record.getAnimalName(),
                        formatDate(record.getArriveDate()), formatDate(record.getDate()), details)) {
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
                        record.getPlace(), record.getReason())) {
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
        deleteButton.setEnabled(false);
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

    private void deleteSelectedRecord() {
        int selectedViewRow = historyTable.getSelectedRow();
        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a history record first.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = historyTable.convertRowIndexToModel(selectedViewRow);
        Object eventValue = tableModel.getValueAt(modelRow, 0);
        Object idValue = tableModel.getValueAt(modelRow, 1);
        Object nameValue = tableModel.getValueAt(modelRow, 3);
        String event = String.valueOf(eventValue);
        int recordId = idValue instanceof Integer ? (Integer) idValue : Integer.parseInt(String.valueOf(idValue));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Permanently delete " + event.toLowerCase() + " record ID " + recordId
                        + " for \"" + nameValue + "\"?\nThis cannot be undone.",
                "Confirm Physical Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean deleted = "Deceased".equals(event)
                ? historyDAO.deleteDeathRecord(recordId)
                : historyDAO.deleteTransferRecord(recordId);
        if (deleted) {
            JOptionPane.showMessageDialog(this, event + " record deleted.",
                    "Record Deleted", JOptionPane.INFORMATION_MESSAGE);
            loadHistory();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete " + event.toLowerCase()
                    + " record.", "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void backToDashboard() {
        DashboardForm dashboard = new DashboardForm(currentUserId, currentUsername);
        dashboard.setVisible(true);
        dispose();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new AnimalHistoryForm().setVisible(true));
    }
}
