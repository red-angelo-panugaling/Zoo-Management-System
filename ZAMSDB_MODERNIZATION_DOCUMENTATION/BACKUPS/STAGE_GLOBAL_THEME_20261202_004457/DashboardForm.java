/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package zams_ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Painter;
import javax.swing.SwingConstants;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import zams_model.Animal;
import zams_model.AnimalDAO;
import zams_model.AnimalHistory;
import zams_model.AnimalHistoryDAO;
import zams_model.AnimalTypeDAO;
import zams_model.DbConnection;

/**
 *
 * @author Red
 */
public class DashboardForm extends javax.swing.JFrame {

    private static final Color BG_CANVAS = new Color(0xF5, 0xF6, 0xF4);
    private static final Color BG_CARD = new Color(0xFF, 0xFF, 0xFF);
    private static final Color BG_SUBTLE = new Color(0xEB, 0xF1, 0xEA);
    private static final Color BG_NEUTRAL = new Color(0xF0, 0xF2, 0xEF);
    private static final Color ACCENT_SAGE = new Color(0x6B, 0x8E, 0x6B);
    private static final Color ACCENT_SAGE_HOVER = new Color(0x5A, 0x7A, 0x5A);
    private static final Color ACCENT_SAGE_PRESSED = new Color(0x4E, 0x6B, 0x4E);
    private static final Color ACCENT_BLUE = new Color(0x4A, 0x6B, 0x82);
    private static final Color ACCENT_BLUE_HOVER = new Color(0x3B, 0x56, 0x69);
    private static final Color TEXT_PRIMARY = new Color(0x24, 0x2B, 0x26);
    private static final Color TEXT_SECONDARY = new Color(0x5F, 0x6B, 0x62);
    private static final Color BORDER_NEUTRAL = new Color(0xDC, 0xE2, 0xDC);
    private static final Color STATUS_ERROR = new Color(0xB8, 0x4A, 0x4A);
    private static final Color BG_ERROR_SOFT = new Color(0xFD, 0xF2, 0xF2);
    private static final Color BG_ERROR_HOVER = new Color(0xF9, 0xE2, 0xE2);

    private static final String DETAILS_PROMPT = "Select an animal from the table to inspect details.";

    private final int currentUserId;
    private final String currentUsername;
    private DefaultTableModel animalsTableModel;
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalTypeDAO animalTypeDAO = new AnimalTypeDAO();
    private final AnimalHistoryDAO animalHistoryDAO = new AnimalHistoryDAO();

    public DashboardForm(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = (username != null && !username.trim().isEmpty()) ? username.trim() : "User";
        initComponents();
        applyModernStyling();
        setupAnimalsTable();

        if (jLabel2 != null) {
            jLabel2.setText("Welcome, " + this.currentUsername + "!");
        }

        pack();
        setLocationRelativeTo(null);
        refreshDashboard();
    }

    public DashboardForm() {
        this(0, "Guest");
        if (jLabel2 != null) {
            jLabel2.setText("Welcome, Guest! Please login for full access.");
        }
    }

    private void applyModernStyling() {
        // Sidebar & Header dividers
        jPanel2.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_NEUTRAL));
        jPanel4.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_NEUTRAL));

        // KPI cards with top accent bars
        styleStatCard(cardStatAnimals, ACCENT_SAGE);
        styleStatCard(cardStatTypes, ACCENT_BLUE);
        styleStatCard(cardStatDied, TEXT_SECONDARY);
        styleStatCard(cardStatTransferred, TEXT_SECONDARY);

        // Main cards
        SearchFunctionPanel.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));
        pnlDetailsCard.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));
        pnlActivityCard.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));

        // Read-only fields
        totalofallanimals.setEditable(false);
        totalofallanimals.setBorder(BorderFactory.createEmptyBorder());
        totalofallanimals.setBackground(BG_CARD);
        totalofanimalssearchresult.setEditable(false);
        totalofanimalssearchresult.setBorder(BorderFactory.createEmptyBorder());
        totalofanimalssearchresult.setBackground(BG_CARD);

        DetailsofAnimals.setEditable(false);
        DetailsofAnimals.setBackground(BG_CANVAS);
        DetailsofAnimals.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        DetailsofAnimals.setText(DETAILS_PROMPT);
        jScrollPane2.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));

        txtRecentActivity.setEditable(false);
        txtRecentActivity.setBackground(BG_CANVAS);
        txtRecentActivity.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jScrollPaneActivity.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));

        jScrollPane1.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));
        jScrollPane1.getViewport().setBackground(BG_CARD);

        // Sidebar navigation buttons
        styleSidebarActiveButton(btnNavDashboard);
        styleSidebarNavButton(AddAnimal);
        styleSidebarNavButton(AnimalHistory);
        styleSidebarNavButton(AboutSystem);
        styleNeutralOutlineButton(logout, BG_CARD, BG_ERROR_SOFT, TEXT_PRIMARY, STATUS_ERROR);

        // Toolbar & action buttons
        styleNeutralOutlineButton(btnRefresh, BG_CARD, BG_NEUTRAL, TEXT_PRIMARY, TEXT_PRIMARY);
        styleNeutralOutlineButton(ShowDetailsofanimals, BG_CARD, BG_NEUTRAL, TEXT_PRIMARY, TEXT_PRIMARY);
        styleSolidButton(animalssearch, ACCENT_SAGE, ACCENT_SAGE_HOVER, ACCENT_SAGE_PRESSED, BG_CARD, 6);
        styleSolidButton(Transfermovetotransferredhistory, ACCENT_BLUE, ACCENT_BLUE_HOVER, ACCENT_BLUE_HOVER, BG_CARD, 6);
        styleNeutralOutlineButton(Removeandmovetodeadhistory, BG_ERROR_SOFT, BG_ERROR_HOVER, STATUS_ERROR, STATUS_ERROR);

        // Table styling
        styleAnimalsTable();
    }

    private void styleStatCard(JPanel card, Color topAccent) {
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
            BorderFactory.createMatteBorder(3, 0, 0, 0, topAccent)
        ));
    }

    private void styleSidebarActiveButton(JButton button) {
        button.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT_SAGE),
            BorderFactory.createEmptyBorder(6, 11, 6, 12)
        ));
        button.setBackground(BG_SUBTLE);
        button.setForeground(ACCENT_SAGE_HOVER);
        applyNimbusSolidButtonPainter(button, 6);
    }

    private void styleSidebarNavButton(final JButton button) {
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 12));
        button.setBackground(BG_CARD);
        button.setForeground(TEXT_PRIMARY);
        applyNimbusSolidButtonPainter(button, 6);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BG_NEUTRAL);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BG_CARD);
            }
        });
    }

    private void styleSolidButton(final JButton button, final Color base, final Color hover,
                                  final Color pressed, Color fg, int radius) {
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBackground(base);
        button.setForeground(fg);
        button.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        applyNimbusSolidButtonPainter(button, radius);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(base);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(pressed);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(button.getBounds().contains(e.getPoint()) ? hover : base);
            }
        });
    }

    private void styleNeutralOutlineButton(final JButton button, final Color baseBg, final Color hoverBg,
                                           final Color baseFg, final Color hoverFg) {
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBackground(baseBg);
        button.setForeground(baseFg);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(baseFg == STATUS_ERROR ? new Color(0xE8, 0xC5, 0xC5) : BORDER_NEUTRAL, 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        applyNimbusSolidButtonPainter(button, 6);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverBg);
                button.setForeground(hoverFg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseBg);
                button.setForeground(baseFg);
            }
        });
    }

    private boolean isNimbusLookAndFeel() {
        return UIManager.getLookAndFeel() != null
            && "Nimbus".equals(UIManager.getLookAndFeel().getName());
    }

    private void applyNimbusSolidButtonPainter(JButton button, final int radius) {
        if (!isNimbusLookAndFeel()) {
            return;
        }
        Painter<JComponent> painter = new Painter<JComponent>() {
            @Override
            public void paint(Graphics2D g, JComponent c, int width, int height) {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(c.getBackground());
                g.fillRoundRect(0, 0, width, height, radius, radius);
            }
        };
        UIDefaults defaults = new UIDefaults();
        String[] states = {
            "Enabled", "Focused", "MouseOver", "Focused+MouseOver",
            "Pressed", "Focused+Pressed", "Default", "Default+Focused",
            "Default+MouseOver", "Default+Focused+MouseOver",
            "Default+Pressed", "Default+Focused+Pressed"
        };
        for (String state : states) {
            defaults.put("Button[" + state + "].backgroundPainter", painter);
        }
        button.putClientProperty("Nimbus.Overrides", defaults);
        button.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.TRUE);
    }

    private void styleAnimalsTable() {
        resultofanimalssearch.setRowHeight(32);
        resultofanimalssearch.setShowHorizontalLines(true);
        resultofanimalssearch.setShowVerticalLines(false);
        resultofanimalssearch.setGridColor(BORDER_NEUTRAL);
        resultofanimalssearch.setIntercellSpacing(new Dimension(0, 1));
        resultofanimalssearch.setBackground(BG_CARD);
        resultofanimalssearch.setForeground(TEXT_PRIMARY);
        resultofanimalssearch.setSelectionBackground(BG_SUBTLE);
        resultofanimalssearch.setSelectionForeground(TEXT_PRIMARY);
        resultofanimalssearch.setFillsViewportHeight(true);

        JTableHeader header = resultofanimalssearch.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(BG_NEUTRAL);
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_NEUTRAL),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        resultofanimalssearch.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                lbl.setForeground(TEXT_PRIMARY);
                if (isSelected) {
                    lbl.setBackground(BG_SUBTLE);
                } else {
                    lbl.setBackground((row % 2 == 0) ? BG_CARD : BG_CANVAS);
                }
                lbl.setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setOpaque(true);
                return lbl;
            }
        });
    }

    private void setupAnimalsTable() {
        animalsTableModel = new DefaultTableModel(
            new Object[][] {},
            new String[] {"ID", "ANIMAL", "NAME", "DATE ARRIVE"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultofanimalssearch.setModel(animalsTableModel);
        resultofanimalssearch.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultofanimalssearch.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        if (resultofanimalssearch.getColumnModel().getColumnCount() >= 4) {
            resultofanimalssearch.getColumnModel().getColumn(0).setPreferredWidth(55);
            resultofanimalssearch.getColumnModel().getColumn(0).setMaxWidth(75);
            resultofanimalssearch.getColumnModel().getColumn(1).setPreferredWidth(130);
            resultofanimalssearch.getColumnModel().getColumn(2).setPreferredWidth(170);
            resultofanimalssearch.getColumnModel().getColumn(3).setPreferredWidth(115);
        }

        resultofanimalssearch.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = resultofanimalssearch.getSelectedRow();
                if (selectedRow >= 0) {
                    int animalId = (int) animalsTableModel.getValueAt(selectedRow, 0);
                    loadAnimalDetails(animalId);
                }
            }
        });
    }

    protected boolean isDatabaseAvailable() {
        return DbConnection.testConnection();
    }

    protected int loadTotalAnimalsCount() {
        return animalDAO.getTotalAnimals();
    }

    protected List<String> loadAnimalTypes() {
        return animalTypeDAO.getAllTypeNames();
    }

    protected List<Animal> loadAllAliveAnimals() {
        return animalDAO.getAllAnimals();
    }

    protected List<Animal> loadAnimalsByType(String animalType) {
        return animalDAO.getAnimalsByTypeName(animalType);
    }

    protected List<AnimalHistory> loadDiedHistory() {
        return animalHistoryDAO.getDiedAnimals();
    }

    protected List<AnimalHistory> loadTransferredHistory() {
        return animalHistoryDAO.getTransferredAnimals();
    }

    protected Animal fetchAnimalById(int animalId) {
        return animalDAO.getAnimalById(animalId);
    }

    protected boolean performRecordDeath(int animalId, Date deathDate, String reason) throws SQLException {
        return animalDAO.recordDeath(animalId, deathDate, reason);
    }

    protected boolean performRecordTransfer(int animalId, Date transferDate, String destination, String reason) throws SQLException {
        return animalDAO.recordTransfer(animalId, transferDate, destination, reason);
    }

    private void loadDashboardStatistics(List<String> types, List<AnimalHistory> died, List<AnimalHistory> transferred) {
        totalofallanimals.setText(String.valueOf(loadTotalAnimalsCount()));
        lblTotalTypesValue.setText(String.valueOf(types.size()));
        lblTotalDiedValue.setText(String.valueOf(died.size()));
        lblTotalTransferredValue.setText(String.valueOf(transferred.size()));
    }

    private void populateAnimalsTable(List<Animal> animals) {
        animalsTableModel.setRowCount(0);
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        for (Animal animal : animals) {
            String dateStr = animal.getDateArrived() != null ? fmt.format(animal.getDateArrived()) : "";
            animalsTableModel.addRow(new Object[]{
                animal.getId(),
                animal.getAnimalTypeName(),
                animal.getName(),
                dateStr
            });
        }
        totalofanimalssearchresult.setText(String.valueOf(animals.size()));
    }

    private void loadAnimalTypesComboBox(List<String> types, String previousSelection) {
        typeanimalsarea.removeAllItems();
        typeanimalsarea.addItem("All Animals");
        for (String typeName : types) {
            typeanimalsarea.addItem(typeName);
        }
        if (previousSelection != null) {
            for (int i = 0; i < typeanimalsarea.getItemCount(); i++) {
                if (previousSelection.equals(typeanimalsarea.getItemAt(i))) {
                    typeanimalsarea.setSelectedIndex(i);
                    return;
                }
            }
        }
        typeanimalsarea.setSelectedIndex(0);
    }

    private void loadRecentActivity(List<Animal> aliveAnimals, List<AnimalHistory> died, List<AnimalHistory> transferred) {
        class ActivityItem {
            final long time;
            final String text;

            ActivityItem(long time, String text) {
                this.time = time;
                this.text = text;
            }
        }

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        List<ActivityItem> items = new ArrayList<>();

        int limit = Math.min(5, aliveAnimals.size());
        for (int i = 0; i < limit; i++) {
            Animal a = aliveAnimals.get(i);
            long t = a.getDateArrived() != null ? a.getDateArrived().getTime() : 0L;
            String d = a.getDateArrived() != null ? fmt.format(a.getDateArrived()) : "";
            items.add(new ActivityItem(t, "[Arrived] " + a.getName() + " (" + a.getAnimalTypeName() + ") - " + d));
        }
        limit = Math.min(5, died.size());
        for (int i = 0; i < limit; i++) {
            AnimalHistory h = died.get(i);
            long t = h.getDate() != null ? h.getDate().getTime() : 0L;
            String d = h.getDate() != null ? fmt.format(h.getDate()) : "";
            items.add(new ActivityItem(t, "[Deceased] " + h.getAnimalName() + " (" + h.getAnimalType() + ") - " + d));
        }
        limit = Math.min(5, transferred.size());
        for (int i = 0; i < limit; i++) {
            AnimalHistory h = transferred.get(i);
            long t = h.getDate() != null ? h.getDate().getTime() : 0L;
            String d = h.getDate() != null ? fmt.format(h.getDate()) : "";
            items.add(new ActivityItem(t, "[Transferred] " + h.getAnimalName() + " to " + h.getPlace() + " - " + d));
        }

        Collections.sort(items, new Comparator<ActivityItem>() {
            @Override
            public int compare(ActivityItem a, ActivityItem b) {
                return Long.compare(b.time, a.time);
            }
        });

        if (items.isEmpty()) {
            txtRecentActivity.setText("No recent animal records found.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        int maxShow = Math.min(5, items.size());
        for (int i = 0; i < maxShow; i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append("- ").append(items.get(i).text);
        }
        txtRecentActivity.setText(sb.toString());
        txtRecentActivity.setCaretPosition(0);
    }

    private void searchAnimals(String animalType) {
        if (!isDatabaseAvailable()) {
            return;
        }
        populateAnimalsTable(loadAnimalsByType(animalType));
    }

    private void showSelectedAnimalDetails() {
        int selectedRow = resultofanimalssearch.getSelectedRow();
        if (selectedRow >= 0) {
            int animalId = (int) animalsTableModel.getValueAt(selectedRow, 0);
            loadAnimalDetails(animalId);
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select an animal first!",
                "Selection Required",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadAnimalDetails(int animalId) {
        Animal animal = fetchAnimalById(animalId);
        if (animal != null) {
            SimpleDateFormat fmt = new SimpleDateFormat("MMMM dd, yyyy");
            String arrivalStr = animal.getDateArrived() != null ? fmt.format(animal.getDateArrived()) : "Unknown";
            StringBuilder details = new StringBuilder();
            details.append("Animal ID: ").append(animal.getId()).append("\n");
            details.append("Type: ").append(animal.getAnimalTypeName()).append("\n");
            details.append("Name: ").append(animal.getName()).append("\n");
            details.append("Date of Arrival: ").append(arrivalStr).append("\n");

            String animalDetails = animal.getDetails();
            if (animalDetails != null && !animalDetails.trim().isEmpty()) {
                details.append("\nAdditional Details:\n");
                details.append(animalDetails);
            } else {
                details.append("\nAdditional Details: None");
            }

            DetailsofAnimals.setText(details.toString());
            DetailsofAnimals.setCaretPosition(0);
        } else {
            DetailsofAnimals.setText("Animal details not found!");
        }
    }

    private void recordAnimalDeath(int animalId, String dateOfDeath, String reason) {
        try {
            boolean success = performRecordDeath(animalId, Date.valueOf(dateOfDeath), reason);
            if (success) {
                JOptionPane.showMessageDialog(this, "Animal recorded as deceased!");
                DetailsofAnimals.setText(DETAILS_PROMPT);
                refreshDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Animal not found or already inactive!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error recording death: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recordAnimalTransfer(int animalId, String transferDate, String destination, String reason) {
        try {
            boolean success = performRecordTransfer(animalId, Date.valueOf(transferDate), destination, reason);
            if (success) {
                JOptionPane.showMessageDialog(this, "Animal recorded as transferred!");
                DetailsofAnimals.setText(DETAILS_PROMPT);
                refreshDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Animal not found or already inactive!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error recording transfer: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidDate(String date) {
        try {
            LocalDate.parse(date);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void refreshDashboard() {
        String previousSelection = (String) typeanimalsarea.getSelectedItem();

        if (!isDatabaseAvailable()) {
            totalofallanimals.setText("0");
            lblTotalTypesValue.setText("0");
            lblTotalDiedValue.setText("0");
            lblTotalTransferredValue.setText("0");
            totalofanimalssearchresult.setText("0");
            animalsTableModel.setRowCount(0);
            txtRecentActivity.setText("Database offline. Start MySQL and click Refresh.");
            return;
        }

        List<String> types = loadAnimalTypes();
        List<AnimalHistory> died = loadDiedHistory();
        List<AnimalHistory> transferred = loadTransferredHistory();
        List<Animal> allAlive = loadAllAliveAnimals();

        loadDashboardStatistics(types, died, transferred);
        loadAnimalTypesComboBox(types, previousSelection);

        String activeFilter = (String) typeanimalsarea.getSelectedItem();
        if (activeFilter != null && !"All Animals".equals(activeFilter)) {
            populateAnimalsTable(loadAnimalsByType(activeFilter));
        } else {
            populateAnimalsTable(allAlive);
        }

        loadRecentActivity(allAlive, died, transferred);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        lblBrandTitle = new javax.swing.JLabel();
        lblBrandSubtitle = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnNavDashboard = new javax.swing.JButton();
        AddAnimal = new javax.swing.JButton();
        AnimalHistory = new javax.swing.JButton();
        AboutSystem = new javax.swing.JButton();
        logout = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        pnlMainBody = new javax.swing.JPanel();
        pnlStatsRow = new javax.swing.JPanel();
        cardStatAnimals = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        totalofallanimals = new javax.swing.JTextField();
        cardStatTypes = new javax.swing.JPanel();
        lblStatTypesTitle = new javax.swing.JLabel();
        lblTotalTypesValue = new javax.swing.JLabel();
        cardStatDied = new javax.swing.JPanel();
        lblStatDiedTitle = new javax.swing.JLabel();
        lblTotalDiedValue = new javax.swing.JLabel();
        cardStatTransferred = new javax.swing.JPanel();
        lblStatTransferredTitle = new javax.swing.JLabel();
        lblTotalTransferredValue = new javax.swing.JLabel();
        pnlContentSplit = new javax.swing.JPanel();
        SearchFunctionPanel = new javax.swing.JPanel();
        lblActiveTitle = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        typeanimalsarea = new javax.swing.JComboBox<>();
        animalssearch = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        resultofanimalssearch = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        totalofanimalssearchresult = new javax.swing.JTextField();
        lblShowingSuffix = new javax.swing.JLabel();
        ShowDetailsofanimals = new javax.swing.JButton();
        pnlRightColumn = new javax.swing.JPanel();
        pnlDetailsCard = new javax.swing.JPanel();
        lblDetailsTitle = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        DetailsofAnimals = new javax.swing.JTextArea();
        Removeandmovetodeadhistory = new javax.swing.JButton();
        Transfermovetotransferredhistory = new javax.swing.JButton();
        EditAnimal = new javax.swing.JButton();
        pnlActivityCard = new javax.swing.JPanel();
        lblActivityTitle = new javax.swing.JLabel();
        jScrollPaneActivity = new javax.swing.JScrollPane();
        txtRecentActivity = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ZAMS - Zoo Animal Management System");
        setMinimumSize(new java.awt.Dimension(980, 620));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setPreferredSize(new java.awt.Dimension(220, 700));

        lblBrandTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblBrandTitle.setForeground(new java.awt.Color(36, 43, 38));
        lblBrandTitle.setText("ZAMS");

        lblBrandSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblBrandSubtitle.setForeground(new java.awt.Color(95, 107, 98));
        lblBrandSubtitle.setText("Zoo Animal Management");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(95, 107, 98));
        jLabel3.setText("NAVIGATION");

        btnNavDashboard.setBackground(new java.awt.Color(235, 241, 234));
        btnNavDashboard.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnNavDashboard.setForeground(new java.awt.Color(90, 122, 90));
        btnNavDashboard.setText("Dashboard");
        btnNavDashboard.setFocusPainted(false);
        btnNavDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        AddAnimal.setBackground(new java.awt.Color(255, 255, 255));
        AddAnimal.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        AddAnimal.setForeground(new java.awt.Color(36, 43, 38));
        AddAnimal.setText("Add Animal");
        AddAnimal.setFocusPainted(false);
        AddAnimal.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        AddAnimal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddAnimalActionPerformed(evt);
            }
        });

        AnimalHistory.setBackground(new java.awt.Color(255, 255, 255));
        AnimalHistory.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        AnimalHistory.setForeground(new java.awt.Color(36, 43, 38));
        AnimalHistory.setText("Animal History");
        AnimalHistory.setFocusPainted(false);
        AnimalHistory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        AnimalHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AnimalHistoryActionPerformed(evt);
            }
        });

        AboutSystem.setBackground(new java.awt.Color(255, 255, 255));
        AboutSystem.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        AboutSystem.setForeground(new java.awt.Color(36, 43, 38));
        AboutSystem.setText("About System");
        AboutSystem.setFocusPainted(false);
        AboutSystem.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        AboutSystem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AboutSystemActionPerformed(evt);
            }
        });

        logout.setBackground(new java.awt.Color(255, 255, 255));
        logout.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        logout.setForeground(new java.awt.Color(36, 43, 38));
        logout.setText("Logout");
        logout.setFocusPainted(false);
        logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBrandTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblBrandSubtitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnNavDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(AddAnimal, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(AnimalHistory, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(AboutSystem, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(logout, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblBrandTitle)
                .addGap(2, 2, 2)
                .addComponent(lblBrandSubtitle)
                .addGap(28, 28, 28)
                .addComponent(jLabel3)
                .addGap(10, 10, 10)
                .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(AddAnimal, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(AnimalHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(AboutSystem, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 357, Short.MAX_VALUE)
                .addComponent(logout, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        getContentPane().add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel1.setBackground(new java.awt.Color(245, 246, 244));
        jPanel1.setPreferredSize(new java.awt.Dimension(900, 700));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setPreferredSize(new java.awt.Dimension(900, 68));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(36, 43, 38));
        jLabel1.setText("Dashboard");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(95, 107, 98));
        jLabel2.setText("Welcome, User!");

        btnRefresh.setBackground(new java.awt.Color(255, 255, 255));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(36, 43, 38));
        btnRefresh.setText("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 518, Short.MAX_VALUE)
                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        pnlMainBody.setBackground(new java.awt.Color(245, 246, 244));
        pnlMainBody.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 24, 24));
        pnlMainBody.setLayout(new java.awt.BorderLayout(0, 16));

        pnlStatsRow.setBackground(new java.awt.Color(245, 246, 244));
        pnlStatsRow.setPreferredSize(new java.awt.Dimension(852, 88));
        pnlStatsRow.setLayout(new java.awt.GridLayout(1, 4, 16, 0));

        cardStatAnimals.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(95, 107, 98));
        jLabel6.setText("ACTIVE ANIMALS");

        totalofallanimals.setEditable(false);
        totalofallanimals.setBackground(new java.awt.Color(255, 255, 255));
        totalofallanimals.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        totalofallanimals.setForeground(new java.awt.Color(36, 43, 38));
        totalofallanimals.setText("0");
        totalofallanimals.setBorder(null);

        javax.swing.GroupLayout cardStatAnimalsLayout = new javax.swing.GroupLayout(cardStatAnimals);
        cardStatAnimals.setLayout(cardStatAnimalsLayout);
        cardStatAnimalsLayout.setHorizontalGroup(
            cardStatAnimalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatAnimalsLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(cardStatAnimalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(totalofallanimals))
                .addGap(16, 16, 16))
        );
        cardStatAnimalsLayout.setVerticalGroup(
            cardStatAnimalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatAnimalsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel6)
                .addGap(4, 4, 4)
                .addComponent(totalofallanimals, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pnlStatsRow.add(cardStatAnimals);

        cardStatTypes.setBackground(new java.awt.Color(255, 255, 255));

        lblStatTypesTitle.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblStatTypesTitle.setForeground(new java.awt.Color(95, 107, 98));
        lblStatTypesTitle.setText("ANIMAL TYPES");

        lblTotalTypesValue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalTypesValue.setForeground(new java.awt.Color(36, 43, 38));
        lblTotalTypesValue.setText("0");

        javax.swing.GroupLayout cardStatTypesLayout = new javax.swing.GroupLayout(cardStatTypes);
        cardStatTypes.setLayout(cardStatTypesLayout);
        cardStatTypesLayout.setHorizontalGroup(
            cardStatTypesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatTypesLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(cardStatTypesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStatTypesTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotalTypesValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        cardStatTypesLayout.setVerticalGroup(
            cardStatTypesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatTypesLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblStatTypesTitle)
                .addGap(4, 4, 4)
                .addComponent(lblTotalTypesValue, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pnlStatsRow.add(cardStatTypes);

        cardStatDied.setBackground(new java.awt.Color(255, 255, 255));

        lblStatDiedTitle.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblStatDiedTitle.setForeground(new java.awt.Color(95, 107, 98));
        lblStatDiedTitle.setText("DECEASED RECORDS");

        lblTotalDiedValue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalDiedValue.setForeground(new java.awt.Color(36, 43, 38));
        lblTotalDiedValue.setText("0");

        javax.swing.GroupLayout cardStatDiedLayout = new javax.swing.GroupLayout(cardStatDied);
        cardStatDied.setLayout(cardStatDiedLayout);
        cardStatDiedLayout.setHorizontalGroup(
            cardStatDiedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatDiedLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(cardStatDiedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStatDiedTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotalDiedValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        cardStatDiedLayout.setVerticalGroup(
            cardStatDiedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatDiedLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblStatDiedTitle)
                .addGap(4, 4, 4)
                .addComponent(lblTotalDiedValue, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pnlStatsRow.add(cardStatDied);

        cardStatTransferred.setBackground(new java.awt.Color(255, 255, 255));

        lblStatTransferredTitle.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblStatTransferredTitle.setForeground(new java.awt.Color(95, 107, 98));
        lblStatTransferredTitle.setText("TRANSFERRED RECORDS");

        lblTotalTransferredValue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalTransferredValue.setForeground(new java.awt.Color(36, 43, 38));
        lblTotalTransferredValue.setText("0");

        javax.swing.GroupLayout cardStatTransferredLayout = new javax.swing.GroupLayout(cardStatTransferred);
        cardStatTransferred.setLayout(cardStatTransferredLayout);
        cardStatTransferredLayout.setHorizontalGroup(
            cardStatTransferredLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatTransferredLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(cardStatTransferredLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStatTransferredTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotalTransferredValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        cardStatTransferredLayout.setVerticalGroup(
            cardStatTransferredLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardStatTransferredLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblStatTransferredTitle)
                .addGap(4, 4, 4)
                .addComponent(lblTotalTransferredValue, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pnlStatsRow.add(cardStatTransferred);

        pnlMainBody.add(pnlStatsRow, java.awt.BorderLayout.PAGE_START);

        pnlContentSplit.setBackground(new java.awt.Color(245, 246, 244));
        pnlContentSplit.setLayout(new java.awt.BorderLayout(16, 0));

        SearchFunctionPanel.setBackground(new java.awt.Color(255, 255, 255));

        lblActiveTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblActiveTitle.setForeground(new java.awt.Color(36, 43, 38));
        lblActiveTitle.setText("Active Animals");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(95, 107, 98));
        jLabel4.setText("Type:");

        typeanimalsarea.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        typeanimalsarea.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Animals" }));
        typeanimalsarea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                typeanimalsareaActionPerformed(evt);
            }
        });

        animalssearch.setBackground(new java.awt.Color(107, 142, 107));
        animalssearch.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        animalssearch.setForeground(new java.awt.Color(255, 255, 255));
        animalssearch.setText("Search");
        animalssearch.setFocusPainted(false);
        animalssearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                animalssearchActionPerformed(evt);
            }
        });

        resultofanimalssearch.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        resultofanimalssearch.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "ANIMAL", "NAME", "DATE ARRIVE"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        resultofanimalssearch.setRowHeight(32);
        jScrollPane1.setViewportView(resultofanimalssearch);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(95, 107, 98));
        jLabel5.setText("Showing");

        totalofanimalssearchresult.setEditable(false);
        totalofanimalssearchresult.setBackground(new java.awt.Color(255, 255, 255));
        totalofanimalssearchresult.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        totalofanimalssearchresult.setForeground(new java.awt.Color(36, 43, 38));
        totalofanimalssearchresult.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        totalofanimalssearchresult.setText("0");
        totalofanimalssearchresult.setBorder(null);

        lblShowingSuffix.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblShowingSuffix.setForeground(new java.awt.Color(95, 107, 98));
        lblShowingSuffix.setText("active animal(s)");

        ShowDetailsofanimals.setBackground(new java.awt.Color(255, 255, 255));
        ShowDetailsofanimals.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        ShowDetailsofanimals.setForeground(new java.awt.Color(36, 43, 38));
        ShowDetailsofanimals.setText("Show Details");
        ShowDetailsofanimals.setFocusPainted(false);
        ShowDetailsofanimals.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ShowDetailsofanimalsActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout SearchFunctionPanelLayout = new javax.swing.GroupLayout(SearchFunctionPanel);
        SearchFunctionPanel.setLayout(SearchFunctionPanelLayout);
        SearchFunctionPanelLayout.setHorizontalGroup(
            SearchFunctionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SearchFunctionPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(SearchFunctionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 468, Short.MAX_VALUE)
                    .addGroup(SearchFunctionPanelLayout.createSequentialGroup()
                        .addComponent(lblActiveTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel4)
                        .addGap(8, 8, 8)
                        .addComponent(typeanimalsarea, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(animalssearch, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(SearchFunctionPanelLayout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(6, 6, 6)
                        .addComponent(totalofanimalssearchresult, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(4, 4, 4)
                        .addComponent(lblShowingSuffix)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(ShowDetailsofanimals, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );
        SearchFunctionPanelLayout.setVerticalGroup(
            SearchFunctionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SearchFunctionPanelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(SearchFunctionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblActiveTitle)
                    .addComponent(jLabel4)
                    .addComponent(typeanimalsarea, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(animalssearch, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 376, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(SearchFunctionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(totalofanimalssearchresult, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblShowingSuffix)
                    .addComponent(ShowDetailsofanimals, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        pnlContentSplit.add(SearchFunctionPanel, java.awt.BorderLayout.CENTER);

        pnlRightColumn.setBackground(new java.awt.Color(245, 246, 244));
        pnlRightColumn.setPreferredSize(new java.awt.Dimension(336, 480));
        pnlRightColumn.setLayout(new java.awt.BorderLayout(0, 16));

        pnlDetailsCard.setBackground(new java.awt.Color(255, 255, 255));

        lblDetailsTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDetailsTitle.setForeground(new java.awt.Color(36, 43, 38));
        lblDetailsTitle.setText("Animal Details");

        DetailsofAnimals.setEditable(false);
        DetailsofAnimals.setBackground(new java.awt.Color(245, 246, 244));
        DetailsofAnimals.setColumns(20);
        DetailsofAnimals.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        DetailsofAnimals.setForeground(new java.awt.Color(36, 43, 38));
        DetailsofAnimals.setLineWrap(true);
        DetailsofAnimals.setRows(5);
        DetailsofAnimals.setText("Select an animal from the table to inspect details.");
        DetailsofAnimals.setWrapStyleWord(true);
        jScrollPane2.setViewportView(DetailsofAnimals);

        Removeandmovetodeadhistory.setBackground(new java.awt.Color(253, 242, 242));
        Removeandmovetodeadhistory.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Removeandmovetodeadhistory.setForeground(new java.awt.Color(184, 74, 74));
        Removeandmovetodeadhistory.setText("Record Death");
        Removeandmovetodeadhistory.setFocusPainted(false);
        Removeandmovetodeadhistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RemoveandmovetodeadhistoryActionPerformed(evt);
            }
        });

        Transfermovetotransferredhistory.setBackground(new java.awt.Color(74, 107, 130));
        Transfermovetotransferredhistory.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Transfermovetotransferredhistory.setForeground(new java.awt.Color(255, 255, 255));
        Transfermovetotransferredhistory.setText("Transfer");
        Transfermovetotransferredhistory.setFocusPainted(false);
        Transfermovetotransferredhistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TransfermovetotransferredhistoryActionPerformed(evt);
            }
        });

        EditAnimal = new javax.swing.JButton();
        EditAnimal.setBackground(new java.awt.Color(255, 255, 255));
        EditAnimal.setFont(new java.awt.Font("Segoe UI", 1, 12));
        EditAnimal.setForeground(new java.awt.Color(36, 43, 38));
        EditAnimal.setText("Edit Animal");
        EditAnimal.setFocusPainted(false);
        EditAnimal.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));
        EditAnimal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        EditAnimal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EditAnimalActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDetailsCardLayout = new javax.swing.GroupLayout(pnlDetailsCard);
        pnlDetailsCard.setLayout(pnlDetailsCardLayout);
        pnlDetailsCardLayout.setHorizontalGroup(
            pnlDetailsCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetailsCardLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlDetailsCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDetailsTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 304, Short.MAX_VALUE)
                    .addGroup(pnlDetailsCardLayout.createSequentialGroup()
                        .addComponent(Removeandmovetodeadhistory, javax.swing.GroupLayout.DEFAULT_SIZE, 147, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(Transfermovetotransferredhistory, javax.swing.GroupLayout.DEFAULT_SIZE, 147, Short.MAX_VALUE))
                    .addComponent(EditAnimal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlDetailsCardLayout.setVerticalGroup(
            pnlDetailsCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetailsCardLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblDetailsTitle)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 189, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addGroup(pnlDetailsCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Removeandmovetodeadhistory, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Transfermovetotransferredhistory, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(EditAnimal, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        pnlRightColumn.add(pnlDetailsCard, java.awt.BorderLayout.CENTER);

        pnlActivityCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlActivityCard.setPreferredSize(new java.awt.Dimension(336, 185));

        lblActivityTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblActivityTitle.setForeground(new java.awt.Color(36, 43, 38));
        lblActivityTitle.setText("Recent Activity");

        txtRecentActivity.setEditable(false);
        txtRecentActivity.setBackground(new java.awt.Color(245, 246, 244));
        txtRecentActivity.setColumns(20);
        txtRecentActivity.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        txtRecentActivity.setForeground(new java.awt.Color(36, 43, 38));
        txtRecentActivity.setLineWrap(true);
        txtRecentActivity.setRows(5);
        txtRecentActivity.setText("No recent activity.");
        txtRecentActivity.setWrapStyleWord(true);
        jScrollPaneActivity.setViewportView(txtRecentActivity);

        javax.swing.GroupLayout pnlActivityCardLayout = new javax.swing.GroupLayout(pnlActivityCard);
        pnlActivityCard.setLayout(pnlActivityCardLayout);
        pnlActivityCardLayout.setHorizontalGroup(
            pnlActivityCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActivityCardLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlActivityCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblActivityTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPaneActivity, javax.swing.GroupLayout.DEFAULT_SIZE, 304, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        pnlActivityCardLayout.setVerticalGroup(
            pnlActivityCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActivityCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblActivityTitle)
                .addGap(8, 8, 8)
                .addComponent(jScrollPaneActivity, javax.swing.GroupLayout.DEFAULT_SIZE, 128, Short.MAX_VALUE)
                .addGap(16, 16, 16))
        );

        pnlRightColumn.add(pnlActivityCard, java.awt.BorderLayout.PAGE_END);

        pnlContentSplit.add(pnlRightColumn, java.awt.BorderLayout.LINE_END);

        pnlMainBody.add(pnlContentSplit, java.awt.BorderLayout.CENTER);

        jPanel1.add(pnlMainBody, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void AddAnimalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddAnimalActionPerformed
        AddEditAnimalForm addForm = new AddEditAnimalForm(currentUserId, currentUsername);
        addForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_AddAnimalActionPerformed

    private void AnimalHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AnimalHistoryActionPerformed
        AnimalHistoryForm historyForm = new AnimalHistoryForm(currentUserId, currentUsername);
        historyForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_AnimalHistoryActionPerformed

    private void AboutSystemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AboutSystemActionPerformed
        AboutSystemForm aboutForm = new AboutSystemForm(currentUserId, currentUsername);
        aboutForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_AboutSystemActionPerformed

    private void typeanimalsareaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_typeanimalsareaActionPerformed

    }//GEN-LAST:event_typeanimalsareaActionPerformed

    private void animalssearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_animalssearchActionPerformed
        String selectedType = (String) typeanimalsarea.getSelectedItem();
        if (selectedType != null && !"All Animals".equals(selectedType)) {
            searchAnimals(selectedType);
        } else {
            searchAnimals("All Animals");
        }
    }//GEN-LAST:event_animalssearchActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        refreshDashboard();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void ShowDetailsofanimalsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ShowDetailsofanimalsActionPerformed
        showSelectedAnimalDetails();
    }//GEN-LAST:event_ShowDetailsofanimalsActionPerformed

    private void EditAnimalActionPerformed(java.awt.event.ActionEvent evt) {
        int selectedRow = resultofanimalssearch.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an animal to edit.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int animalId = (int) animalsTableModel.getValueAt(selectedRow, 0);
        Animal animal = fetchAnimalById(animalId);
        if (animal == null) {
            JOptionPane.showMessageDialog(this, "Unable to load the selected animal.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        AddEditAnimalForm editForm =
                new AddEditAnimalForm(currentUserId, currentUsername, animal);
        editForm.setVisible(true);
        this.dispose();
    }

    private void TransfermovetotransferredhistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TransfermovetotransferredhistoryActionPerformed
        int selectedRow = resultofanimalssearch.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an animal first!");
            return;
        }

        int animalId = (int) animalsTableModel.getValueAt(selectedRow, 0);
        String animalName = (String) animalsTableModel.getValueAt(selectedRow, 2);

        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField destinationField = new JTextField();
        JTextField reasonField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Transfer Date (YYYY-MM-DD):"));
        panel.add(dateField);
        panel.add(new JLabel("Destination:"));
        panel.add(destinationField);
        panel.add(new JLabel("Reason (bought/sold/loan/etc):"));
        panel.add(reasonField);

        int result = JOptionPane.showConfirmDialog(this, panel,
            "Transfer Animal: " + animalName,
            JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String date = dateField.getText().trim();
            String destination = destinationField.getText().trim();
            String reason = reasonField.getText().trim();

            if (date.isEmpty() || destination.isEmpty() || reason.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            if (!isValidDate(date)) {
                JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD");
                return;
            }

            recordAnimalTransfer(animalId, date, destination, reason);
        }
    }//GEN-LAST:event_TransfermovetotransferredhistoryActionPerformed

    private void RemoveandmovetodeadhistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RemoveandmovetodeadhistoryActionPerformed
        int selectedRow = resultofanimalssearch.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an animal first!");
            return;
        }

        int animalId = (int) animalsTableModel.getValueAt(selectedRow, 0);
        String animalName = (String) animalsTableModel.getValueAt(selectedRow, 2);

        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField reasonField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);
        panel.add(new JLabel("Reason:"));
        panel.add(reasonField);

        int result = JOptionPane.showConfirmDialog(this, panel,
            "Record Death: " + animalName,
            JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String date = dateField.getText().trim();
            String reason = reasonField.getText().trim();

            if (date.isEmpty() || reason.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            if (!isValidDate(date)) {
                JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD");
                return;
            }

            recordAnimalDeath(animalId, date, reason);
        }
    }//GEN-LAST:event_RemoveandmovetodeadhistoryActionPerformed

    private void logoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            zams_auth.LoginForm login = new zams_auth.LoginForm();
            login.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_logoutActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DashboardForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AboutSystem;
    private javax.swing.JButton AddAnimal;
    private javax.swing.JButton AnimalHistory;
    private javax.swing.JTextArea DetailsofAnimals;
    private javax.swing.JButton Removeandmovetodeadhistory;
    private javax.swing.JPanel SearchFunctionPanel;
    private javax.swing.JButton ShowDetailsofanimals;
    private javax.swing.JButton Transfermovetotransferredhistory;
    private javax.swing.JButton EditAnimal;
    private javax.swing.JButton animalssearch;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JPanel cardStatAnimals;
    private javax.swing.JPanel cardStatDied;
    private javax.swing.JPanel cardStatTransferred;
    private javax.swing.JPanel cardStatTypes;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPaneActivity;
    private javax.swing.JLabel lblActiveTitle;
    private javax.swing.JLabel lblActivityTitle;
    private javax.swing.JLabel lblBrandSubtitle;
    private javax.swing.JLabel lblBrandTitle;
    private javax.swing.JLabel lblDetailsTitle;
    private javax.swing.JLabel lblShowingSuffix;
    private javax.swing.JLabel lblStatDiedTitle;
    private javax.swing.JLabel lblStatTransferredTitle;
    private javax.swing.JLabel lblStatTypesTitle;
    private javax.swing.JLabel lblTotalDiedValue;
    private javax.swing.JLabel lblTotalTransferredValue;
    private javax.swing.JLabel lblTotalTypesValue;
    private javax.swing.JButton logout;
    private javax.swing.JPanel pnlActivityCard;
    private javax.swing.JPanel pnlContentSplit;
    private javax.swing.JPanel pnlDetailsCard;
    private javax.swing.JPanel pnlMainBody;
    private javax.swing.JPanel pnlRightColumn;
    private javax.swing.JPanel pnlStatsRow;
    private javax.swing.JTable resultofanimalssearch;
    private javax.swing.JTextField totalofallanimals;
    private javax.swing.JTextField totalofanimalssearchresult;
    private javax.swing.JTextArea txtRecentActivity;
    private javax.swing.JComboBox<String> typeanimalsarea;
    // End of variables declaration//GEN-END:variables
}
