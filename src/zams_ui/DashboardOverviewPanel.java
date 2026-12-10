package zams_ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import zams_model.Animal;
import zams_model.AnimalHistory;
import zams_model.DashboardDAO;

public final class DashboardOverviewPanel extends JPanel {

    private final DefaultTableModel typeModel = readOnlyModel("Animal type", "Animals");
    private final DefaultTableModel registrationModel =
            readOnlyModel("ID", "Animal name", "Type", "Arrival date", "Status");
    private final DefaultTableModel activityModel =
            readOnlyModel("Date", "Event", "Animal", "Details");
    private final JTable typeTable = new JTable(typeModel);
    private final JTable registrationTable = new JTable(registrationModel);
    private final JTable activityTable = new JTable(activityModel);
    private final JLabel statusLabel = new JLabel("Dashboard data has not been loaded.");
    private final JLabel typeEmptyLabel = emptyState("No animal type data available.");
    private final JLabel registrationEmptyLabel = emptyState("No animal registrations found.");
    private final JLabel activityEmptyLabel = emptyState("No death or transfer history found.");
    private final JPanel typeState = new JPanel(new CardLayout());
    private final JPanel registrationState = new JPanel(new CardLayout());
    private final JPanel activityState = new JPanel(new CardLayout());
    private final JButton addAnimalButton = new JButton("Add Animal");
    private final JButton manageAnimalsButton = new JButton("Animal Management");
    private final JButton historyButton = new JButton("Animal History");

    public DashboardOverviewPanel() {
        setLayout(new BorderLayout(0, ZamsTheme.SPACE_12));
        setBackground(ZamsTheme.CANVAS);

        statusLabel.setFont(ZamsTheme.BODY);
        statusLabel.setForeground(ZamsTheme.INFORMATION);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        add(statusLabel, BorderLayout.NORTH);

        styleTable(typeTable);
        styleTable(registrationTable);
        styleTable(activityTable);
        styleStatusColumn();

        JPanel content = new OverviewContentPanel();
        content.setBackground(ZamsTheme.CANVAS);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        content.add(createQuickActionsCard());
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_12));

        JPanel overviewRow = new JPanel(new GridLayout(1, 2, ZamsTheme.SPACE_12, 0));
        overviewRow.setBackground(ZamsTheme.CANVAS);
        overviewRow.add(createTableCard("Animal Overview", typeTable, typeState,
                typeEmptyLabel, new Dimension(250, 190)));
        overviewRow.add(createTableCard("Recent Activities", activityTable, activityState,
                activityEmptyLabel, new Dimension(400, 190)));
        overviewRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        overviewRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        content.add(overviewRow);
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_12));
        content.add(createTableCard("Recent Animal Registrations", registrationTable,
                registrationState, registrationEmptyLabel, new Dimension(650, 230)));

        JScrollPane contentScroll = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        contentScroll.setOpaque(false);
        contentScroll.getViewport().setBackground(ZamsTheme.CANVAS);
        add(contentScroll, BorderLayout.CENTER);

        configureColumnWidths();
        styleActionButton(addAnimalButton, true);
        styleActionButton(manageAnimalsButton, false);
        styleActionButton(historyButton, false);
    }

    public void setAddAnimalAction(ActionListener listener) {
        addAnimalButton.addActionListener(listener);
    }

    public void setManagementAction(ActionListener listener) {
        manageAnimalsButton.addActionListener(listener);
    }

    public void setHistoryAction(ActionListener listener) {
        historyButton.addActionListener(listener);
    }

    public void setLoadingState(String message) {
        setStatus(message, ZamsTheme.INFORMATION);
    }

    public void setErrorState(String message) {
        typeModel.setRowCount(0);
        registrationModel.setRowCount(0);
        activityModel.setRowCount(0);
        typeEmptyLabel.setText("Dashboard data unavailable.");
        registrationEmptyLabel.setText("Dashboard data unavailable.");
        activityEmptyLabel.setText("Dashboard data unavailable.");
        showTableOrEmpty(typeState, typeModel, typeTable);
        showTableOrEmpty(registrationState, registrationModel, registrationTable);
        showTableOrEmpty(activityState, activityModel, activityTable);
        setStatus(message, ZamsTheme.ERROR);
    }

    public void setData(DashboardDAO.DashboardData data) {
        typeEmptyLabel.setText("No animal type data available.");
        registrationEmptyLabel.setText("No animal registrations found.");
        activityEmptyLabel.setText("No death or transfer history found.");
        typeModel.setRowCount(0);
        registrationModel.setRowCount(0);
        activityModel.setRowCount(0);

        for (DashboardDAO.TypeCount typeCount : data.typeCounts) {
            typeModel.addRow(new Object[] {typeCount.typeName, typeCount.count});
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat activityDateFormat = new SimpleDateFormat("MMM d, yyyy");
        for (Animal animal : data.recentRegistrations) {
            registrationModel.addRow(new Object[] {
                animal.getId(),
                animal.getName(),
                animal.getAnimalTypeName(),
                formatDate(dateFormat, animal.getDateArrived()),
                formatStatus(animal.getStatus())
            });
        }

        for (AnimalHistory activity : data.recentActivities) {
            String animal = "#" + activity.getAnimalId() + " " + activity.getAnimalName()
                    + " (" + activity.getAnimalType() + ")";
            String event = "died".equalsIgnoreCase(activity.getActionType()) ? "Deceased" : "Transferred";
            activityModel.addRow(new Object[] {
                formatDate(activityDateFormat, activity.getDate()),
                event,
                animal,
                formatActivityDetails(activity)
            });
        }

        showTableOrEmpty(typeState, typeModel, typeTable);
        showTableOrEmpty(registrationState, registrationModel, registrationTable);
        showTableOrEmpty(activityState, activityModel, activityTable);
        setStatus("Dashboard data updated.", ZamsTheme.SUCCESS);
    }

    private JPanel createQuickActionsCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(ZamsTheme.SPACE_12, 0));
        JLabel title = sectionTitle("Quick Actions");
        card.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, ZamsTheme.SPACE_8, 0));
        actions.setOpaque(false);
        actions.add(addAnimalButton);
        actions.add(manageAnimalsButton);
        actions.add(historyButton);
        card.add(actions, BorderLayout.EAST);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return card;
    }

    private JPanel createTableCard(String title, JTable table, JPanel statePanel,
            JLabel emptyLabel, Dimension preferredSize) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, ZamsTheme.SPACE_8));
        card.add(sectionTitle(title), BorderLayout.NORTH);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(ZamsTheme.BORDER));
        tableScroll.getViewport().setBackground(ZamsTheme.SURFACE);
        statePanel.add(tableScroll, "table");
        statePanel.add(emptyLabel, "empty");
        statePanel.setPreferredSize(preferredSize);
        statePanel.setMinimumSize(new Dimension(120, 100));
        statePanel.setOpaque(false);
        card.add(statePanel, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return card;
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());
        return card;
    }

    private JLabel sectionTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(ZamsTheme.SECTION_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        return title;
    }

    private JLabel emptyState(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(ZamsTheme.BODY);
        label.setForeground(ZamsTheme.TEXT_SECONDARY);
        return label;
    }

    private void styleTable(JTable table) {
        ZamsTheme.styleTable(table);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DashboardCellRenderer());
    }

    private void styleStatusColumn() {
        registrationTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, selected, focus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setForeground("Alive".equals(value) ? ZamsTheme.SUCCESS
                        : "Deceased".equals(value) ? ZamsTheme.ERROR : ZamsTheme.INFORMATION);
                label.setFont(ZamsTheme.LABEL);
                return label;
            }
        });
    }

    private void configureColumnWidths() {
        typeTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        typeTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        registrationTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        registrationTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        registrationTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        registrationTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        registrationTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(95);
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(85);
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(175);
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(165);
    }

    private void styleActionButton(JButton button, boolean primary) {
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFont(ZamsTheme.BUTTON);
        button.setFocusPainted(false);
        button.setOpaque(true);
        if (primary) {
            button.setBackground(ZamsTheme.PRIMARY);
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        } else {
            button.setBackground(ZamsTheme.SURFACE);
            button.setForeground(ZamsTheme.TEXT_PRIMARY);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ZamsTheme.BORDER),
                    BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        }
    }

    private void showTableOrEmpty(JPanel statePanel, DefaultTableModel model, JTable table) {
        CardLayout layout = (CardLayout) statePanel.getLayout();
        layout.show(statePanel, model.getRowCount() == 0 ? "empty" : "table");
        table.revalidate();
    }

    private void setStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    private String formatActivityDetails(AnimalHistory activity) {
        if ("transferred".equalsIgnoreCase(activity.getActionType())) {
            String place = activity.getPlace() == null ? "" : activity.getPlace();
            String reason = activity.getReason() == null ? "" : activity.getReason();
            if (!place.isEmpty() && !reason.isEmpty()) {
                return "To " + place + " - " + reason;
            }
            return !place.isEmpty() ? "To " + place : reason;
        }
        return activity.getReason() == null ? "" : activity.getReason();
    }

    private String formatStatus(String status) {
        if (status == null || status.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(status.charAt(0)) + status.substring(1);
    }

    private String formatDate(SimpleDateFormat format, java.util.Date date) {
        return date == null ? "" : format.format(date);
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static final class OverviewContentPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(700, 480);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return ZamsTheme.SPACE_16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(ZamsTheme.SPACE_16, visibleRect.height - ZamsTheme.SPACE_16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static final class DashboardCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, focus, row, column);
            label.setFont(ZamsTheme.BODY);
            label.setForeground(ZamsTheme.TEXT_PRIMARY);
            label.setBackground(selected ? new Color(0xE8, 0xEE, 0xE4)
                    : (row % 2 == 0 ? ZamsTheme.SURFACE : ZamsTheme.CANVAS));
            label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            label.setOpaque(true);
            label.setToolTipText(value == null ? null : value.toString());
            if (value instanceof Number) {
                label.setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                label.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return label;
        }
    }
}
