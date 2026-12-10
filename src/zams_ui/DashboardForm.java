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
import java.awt.BorderLayout;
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
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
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
import javax.swing.SwingWorker;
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
import zams_model.DashboardDAO;
import zams_model.DbConnection;
import zams_model.UserSession;

/**
 *
 * @author Red
 */
public class DashboardForm extends javax.swing.JFrame {

    private static final Color BG_CANVAS = ZamsTheme.CANVAS;
    private static final Color BG_CARD = ZamsTheme.SURFACE;
    private static final Color BG_SUBTLE = new Color(0xE8, 0xEE, 0xE4);
    private static final Color BG_NEUTRAL = new Color(0xEF, 0xF0, 0xE9);
    private static final Color ACCENT_SAGE = ZamsTheme.PRIMARY;
    private static final Color ACCENT_SAGE_HOVER = ZamsTheme.PRIMARY_HOVER;
    private static final Color ACCENT_SAGE_PRESSED = new Color(0x20, 0x3E, 0x2E);
    private static final Color ACCENT_BLUE = ZamsTheme.INFORMATION;
    private static final Color ACCENT_BLUE_HOVER = new Color(0x3B, 0x56, 0x69);
    private static final Color TEXT_PRIMARY = ZamsTheme.TEXT_PRIMARY;
    private static final Color TEXT_SECONDARY = ZamsTheme.TEXT_SECONDARY;
    private static final Color BORDER_NEUTRAL = ZamsTheme.BORDER;
    private static final Color STATUS_ERROR = ZamsTheme.ERROR;
    private static final Color BG_ERROR_SOFT = new Color(0xFD, 0xF2, 0xF2);
    private static final Color BG_ERROR_HOVER = new Color(0xF9, 0xE2, 0xE2);
    private static final Color SIDEBAR_NAV_HOVER = new Color(0x3D, 0x69, 0x4D);
    private static final Color SIDEBAR_NAV_ACTIVE = new Color(0x4A, 0x73, 0x5A);

    private static final String DETAILS_PROMPT = "Select an animal from the table to inspect details.";
    private static final Logger LOGGER = Logger.getLogger(DashboardForm.class.getName());
    private static final String DASHBOARD_CARD = "dashboard";
    private static final String MANAGEMENT_CARD = "management";
    private static final String ADD_ANIMAL_CARD = "add-animal";
    private static final String ANIMAL_HISTORY_CARD = "animal-history";
    private static final String ABOUT_SYSTEM_CARD = "about-system";
    private static final String USER_MANAGEMENT_CARD = "user-management";
    private static final String MY_PROFILE_CARD = "my-profile";

    private final UserSession userSession;
    private final int currentUserId;
    private final String currentUsername;
    private DefaultTableModel animalsTableModel;
    private JButton activeNavigationButton;
    private boolean managementLoaded;
    private boolean dashboardRefreshPending;
    private SwingWorker<DashboardDAO.DashboardData, Void> dashboardWorker;
    private AddAnimalForm addAnimalView;
    private AnimalHistoryForm animalHistoryView;
    private AboutSystemForm aboutSystemView;
    private UserManagementPanel userManagementView;
    private MyProfilePanel myProfileView;
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalTypeDAO animalTypeDAO = new AnimalTypeDAO();
    private final AnimalHistoryDAO animalHistoryDAO = new AnimalHistoryDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    public DashboardForm(UserSession session) {
        this(session, session == null ? 0 : session.getUserId(),
                session == null ? "Guest" : session.getUsername());
    }

    public DashboardForm(int userId, String username) {
        this(null, userId, username);
    }

    private DashboardForm(UserSession session, int userId, String username) {
        this.userSession = session;
        this.currentUserId = userId;
        this.currentUsername = (username != null && !username.trim().isEmpty()) ? username.trim() : "User";
        initComponents();
        applyModernStyling();
        rebuildRoleAwareSidebar();
        setupAnimalsTable();
        setupDashboardActions();

        if (jLabel2 != null) {
            String today = new SimpleDateFormat("EEEE, MMMM d, yyyy").format(new java.util.Date());
            jLabel2.setText("Welcome, " + this.currentUsername + "  ·  " + today);
        }

        pack();
        setLocationRelativeTo(null);
        showDashboardView();
        refreshDashboard();
    }

    public DashboardForm() {
        this(null, 0, "Guest");
        if (jLabel2 != null) {
            jLabel2.setText("Welcome, Guest! Please login for full access.");
        }
    }

    private void applyModernStyling() {
        jPanel2.setBackground(ZamsTheme.PRIMARY);
        jPanel1.setBackground(ZamsTheme.CANVAS);
        jPanel4.setBackground(ZamsTheme.SURFACE);
        pnlMainBody.setBackground(ZamsTheme.CANVAS);
        pnlStatsRow.setBackground(ZamsTheme.CANVAS);
        pnlContentSplit.setBackground(ZamsTheme.CANVAS);
        pnlManagementView.setBackground(ZamsTheme.CANVAS);
        lblBrandTitle.setForeground(ZamsTheme.SURFACE);
        lblBrandTitle.setFont(ZamsTheme.SECTION_TITLE);
        lblBrandSubtitle.setForeground(new Color(0xD8, 0xE5, 0xDB));
        lblBrandSubtitle.setFont(ZamsTheme.BODY);
        jLabel3.setForeground(new Color(0xC9, 0xDB, 0xD0));
        jLabel3.setFont(ZamsTheme.LABEL);

        styleSidebarNavButton(btnNavDashboard);
        styleSidebarNavButton(btnNavManagement);
        styleSidebarNavButton(AddAnimal);
        styleSidebarNavButton(AnimalHistory);
        styleSidebarNavButton(AboutSystem);
        styleSidebarNavButton(btnNavUsers);
        styleSidebarNavButton(btnNavProfile);
        btnNavDashboard.setIcon(ZamsTheme.navigationIcon(0));
        btnNavManagement.setIcon(ZamsTheme.navigationIcon(1));
        AddAnimal.setIcon(ZamsTheme.navigationIcon(1));
        AnimalHistory.setIcon(ZamsTheme.navigationIcon(2));
        AboutSystem.setIcon(ZamsTheme.navigationIcon(3));
        btnNavUsers.setIcon(ZamsTheme.navigationIcon(2));
        btnNavProfile.setIcon(ZamsTheme.navigationIcon(3));
        btnNavUsers.setVisible(userSession != null && userSession.isAdmin());
        activeNavigationButton = btnNavDashboard;
        styleSidebarActiveButton(activeNavigationButton);

        ZamsTheme.styleCombo(typeanimalsarea);
        ZamsTheme.styleTable(resultofanimalssearch);

        // Sidebar & Header dividers
        jPanel2.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_NEUTRAL));
        jPanel4.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_NEUTRAL));

        // KPI cards with top accent bars
        styleStatCard(cardStatAnimals, ZamsTheme.PRIMARY);
        styleStatCard(cardStatTypes, ZamsTheme.SUCCESS);
        styleStatCard(cardStatDied, ZamsTheme.ERROR);
        styleStatCard(cardStatTransferred, ZamsTheme.INFORMATION);
        jLabel6.setText("TOTAL ANIMALS");
        lblStatTypesTitle.setText("ALIVE");
        lblStatDiedTitle.setText("DECEASED");
        lblStatTransferredTitle.setText("TRANSFERRED");

        // Main cards
        SearchFunctionPanel.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));
        pnlDetailsCard.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));
        pnlActivityCard.setBorder(BorderFactory.createLineBorder(BORDER_NEUTRAL, 1));
        pnlDashboardOverview.setBackground(BG_CANVAS);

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
        styleNeutralOutlineButton(logout, BG_CARD, BG_ERROR_SOFT, TEXT_PRIMARY, STATUS_ERROR);

        // Toolbar & action buttons
        styleNeutralOutlineButton(btnRefresh, BG_CARD, BG_NEUTRAL, TEXT_PRIMARY, TEXT_PRIMARY);
        styleNeutralOutlineButton(ShowDetailsofanimals, BG_CARD, BG_NEUTRAL, TEXT_PRIMARY, TEXT_PRIMARY);
        styleSolidButton(animalssearch, ACCENT_SAGE, ACCENT_SAGE_HOVER, ACCENT_SAGE_PRESSED, BG_CARD, 6);
        styleSolidButton(Transfermovetotransferredhistory, ACCENT_BLUE, ACCENT_BLUE_HOVER, ACCENT_BLUE_HOVER, BG_CARD, 6);
        styleNeutralOutlineButton(Removeandmovetodeadhistory, BG_ERROR_SOFT, BG_ERROR_HOVER, STATUS_ERROR, STATUS_ERROR);
        boolean isAdmin = userSession != null && userSession.isAdmin();
        EditAnimal.setVisible(isAdmin);
        Removeandmovetodeadhistory.setVisible(isAdmin);
        Transfermovetotransferredhistory.setVisible(isAdmin);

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
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setIconTextGap(10);
        button.setRolloverEnabled(false);
        button.setFont(ZamsTheme.BUTTON);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, ZamsTheme.SECONDARY_ACCENT),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        button.setBackground(SIDEBAR_NAV_ACTIVE);
        button.setForeground(ZamsTheme.SURFACE);
        applyNimbusSolidButtonPainter(button, 8);
    }

    private void styleSidebarNavButton(final JButton button) {
        styleSidebarInactiveButton(button);
        applyNimbusSolidButtonPainter(button, 8);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != activeNavigationButton) {
                    button.setContentAreaFilled(true);
                    button.setOpaque(true);
                    button.setBackground(SIDEBAR_NAV_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button == activeNavigationButton) {
                    styleSidebarActiveButton(button);
                } else {
                    styleSidebarInactiveButton(button);
                }
            }
        });
    }

    private void styleSidebarInactiveButton(JButton button) {
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setIconTextGap(10);
        button.setRolloverEnabled(false);
        button.setFont(ZamsTheme.BODY);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 12));
        button.setBackground(ZamsTheme.PRIMARY);
        button.setForeground(ZamsTheme.SURFACE);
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
        return animalDAO.recordDeath(userSession, animalId, deathDate, reason);
    }

    protected boolean performRecordTransfer(int animalId, Date transferDate, String destination, String reason) throws SQLException {
        return animalDAO.recordTransfer(userSession, animalId, transferDate, destination, reason);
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

    private void loadRecentActivity(List<AnimalHistory> died, List<AnimalHistory> transferred) {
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

        int limit = Math.min(5, died.size());
        for (int i = 0; i < limit; i++) {
            AnimalHistory h = died.get(i);
            long t = h.getDate() != null ? h.getDate().getTime() : 0L;
            String d = h.getDate() != null ? fmt.format(h.getDate()) : "";
            items.add(new ActivityItem(t, "[Deceased] #" + h.getAnimalId() + " "
                    + h.getAnimalName() + " (" + h.getAnimalType() + ") - " + d
                    + (h.getReason() == null ? "" : " - " + h.getReason())));
        }
        limit = Math.min(5, transferred.size());
        for (int i = 0; i < limit; i++) {
            AnimalHistory h = transferred.get(i);
            long t = h.getDate() != null ? h.getDate().getTime() : 0L;
            String d = h.getDate() != null ? fmt.format(h.getDate()) : "";
            items.add(new ActivityItem(t, "[Transferred] #" + h.getAnimalId() + " "
                    + h.getAnimalName() + " (" + h.getAnimalType() + ") - " + d
                    + (h.getPlace() == null ? "" : " to " + h.getPlace())
                    + (h.getReason() == null ? "" : " - " + h.getReason())));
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
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select an animal first!",
                "Selection Required",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = resultofanimalssearch.convertRowIndexToModel(selectedRow);
        int animalId = ((Number) animalsTableModel.getValueAt(modelRow, 0)).intValue();
        if (animalId <= 0) {
            JOptionPane.showMessageDialog(this,
                "The selected animal ID is invalid.",
                "Unable to View Animal",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        AnimalDetailsForm detailsForm = new AnimalDetailsForm(userSession, animalId, this);
        setVisible(false);
        detailsForm.setVisible(true);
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
        if (userSession == null || !userSession.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Administrator access is required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            boolean success = performRecordDeath(animalId, Date.valueOf(dateOfDeath), reason);
            if (success) {
                JOptionPane.showMessageDialog(this, "Animal recorded as deceased!");
                DetailsofAnimals.setText(DETAILS_PROMPT);
                refreshDashboard();
                if (managementLoaded) {
                    refreshManagementView();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Animal not found or already inactive!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error recording death: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recordAnimalTransfer(int animalId, String transferDate, String destination, String reason) {
        if (userSession == null || !userSession.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Administrator access is required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            boolean success = performRecordTransfer(animalId, Date.valueOf(transferDate), destination, reason);
            if (success) {
                JOptionPane.showMessageDialog(this, "Animal recorded as transferred!");
                DetailsofAnimals.setText(DETAILS_PROMPT);
                refreshDashboard();
                if (managementLoaded) {
                    refreshManagementView();
                }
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
        if (dashboardWorker != null && !dashboardWorker.isDone()) {
            return;
        }

        pnlDashboardOverview.setLoadingState("Loading dashboard data...");
        btnRefresh.setEnabled(false);
        totalofallanimals.setText("...");
        lblTotalTypesValue.setText("...");
        lblTotalDiedValue.setText("...");
        lblTotalTransferredValue.setText("...");

        dashboardWorker = new SwingWorker<DashboardDAO.DashboardData, Void>() {
            @Override
            protected DashboardDAO.DashboardData doInBackground() throws Exception {
                return dashboardDAO.loadDashboardData(8);
            }

            @Override
            protected void done() {
                btnRefresh.setEnabled(true);
                try {
                    DashboardDAO.DashboardData data = get();
                    totalofallanimals.setText(String.valueOf(data.totalAnimals));
                    lblTotalTypesValue.setText(String.valueOf(data.aliveAnimals));
                    lblTotalDiedValue.setText(String.valueOf(data.deceasedAnimals));
                    lblTotalTransferredValue.setText(String.valueOf(data.transferredAnimals));
                    pnlDashboardOverview.setData(data);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showDashboardLoadError(e);
                } catch (ExecutionException e) {
                    showDashboardLoadError(e.getCause() == null ? e : e.getCause());
                } finally {
                    if (dashboardWorker == this) {
                        dashboardWorker = null;
                    }
                    if (dashboardRefreshPending && dashboardWorker == null) {
                        dashboardRefreshPending = false;
                        refreshDashboard();
                    }
                }
            }
        };
        dashboardWorker.execute();
    }

    private void showDashboardLoadError(Throwable failure) {
        LOGGER.log(Level.SEVERE, "Unable to load dashboard data.", failure);
        totalofallanimals.setText("—");
        lblTotalTypesValue.setText("—");
        lblTotalDiedValue.setText("—");
        lblTotalTransferredValue.setText("—");
        pnlDashboardOverview.setErrorState(
                "Dashboard data could not be loaded. Check the database connection and try Refresh.");
    }

    private void setupDashboardActions() {
        pnlDashboardOverview.setAddAnimalAction(evt -> AddAnimalActionPerformed(evt));
        pnlDashboardOverview.setManagementAction(evt -> showManagementView());
        pnlDashboardOverview.setHistoryAction(evt -> AnimalHistoryActionPerformed(evt));
    }

    private void rebuildRoleAwareSidebar() {
        jPanel2.removeAll();
        jPanel2.setLayout(new BorderLayout(0, 20));
        jPanel2.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_NEUTRAL),
                BorderFactory.createEmptyBorder(22, 16, 20, 16)));
        jPanel2.setPreferredSize(new Dimension(220, 700));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new javax.swing.BoxLayout(brand, javax.swing.BoxLayout.Y_AXIS));
        brand.add(lblBrandTitle);
        brand.add(javax.swing.Box.createVerticalStrut(4));
        brand.add(lblBrandSubtitle);
        brand.add(javax.swing.Box.createVerticalStrut(22));
        brand.add(jLabel3);

        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new javax.swing.BoxLayout(navigation, javax.swing.BoxLayout.Y_AXIS));
        addSidebarButton(navigation, btnNavDashboard);
        addSidebarButton(navigation, btnNavManagement);
        addSidebarButton(navigation, AddAnimal);
        addSidebarButton(navigation, AnimalHistory);
        addSidebarButton(navigation, AboutSystem);
        if (userSession != null && userSession.isActive()) {
            btnNavProfile.setVisible(true);
            addSidebarButton(navigation, btnNavProfile);
        } else {
            btnNavProfile.setVisible(false);
        }
        if (userSession != null && userSession.isAdmin()) {
            btnNavUsers.setVisible(true);
            addSidebarButton(navigation, btnNavUsers);
        } else {
            btnNavUsers.setVisible(false);
        }

        JPanel upper = new JPanel(new BorderLayout(0, 20));
        upper.setOpaque(false);
        upper.add(brand, BorderLayout.NORTH);
        upper.add(navigation, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        logout.setPreferredSize(new Dimension(188, 40));
        footer.add(logout, BorderLayout.SOUTH);

        jPanel2.add(upper, BorderLayout.CENTER);
        jPanel2.add(footer, BorderLayout.SOUTH);
        jPanel2.revalidate();
        jPanel2.repaint();
    }

    private void addSidebarButton(JPanel navigation, JButton button) {
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(188, 42));
        navigation.add(button);
        navigation.add(javax.swing.Box.createVerticalStrut(6));
    }

    void refreshAfterAnimalAdded() {
        refreshAnimalData();
    }

    void refreshAfterAnimalUpdated() {
        refreshAnimalData();
    }

    private void refreshAnimalData() {
        if (dashboardWorker != null && !dashboardWorker.isDone()) {
            dashboardRefreshPending = true;
        } else {
            refreshDashboard();
        }
        if (managementLoaded) {
            refreshManagementView();
        }
    }

    private void showDashboardView() {
        showApplicationPage(DASHBOARD_CARD, "Dashboard", btnNavDashboard, true, true);
    }

    private void showManagementView() {
        showApplicationPage(MANAGEMENT_CARD, "Animal Management", btnNavManagement, true, true);
        if (!managementLoaded) {
            refreshManagementView();
        }
    }

    private void showAddAnimalView() {
        if (addAnimalView == null) {
            addAnimalView = new AddAnimalForm(userSession, this);
            pnlContentSplit.add(addAnimalView.getEmbeddedPanel(), ADD_ANIMAL_CARD);
        }
        showApplicationPage(ADD_ANIMAL_CARD, "Add New Animal", AddAnimal, false, false);
        getRootPane().setDefaultButton(addAnimalView.getSaveButton());
    }

    private void showAnimalHistoryView() {
        if (animalHistoryView == null) {
            animalHistoryView = new AnimalHistoryForm(currentUserId, currentUsername, this);
            pnlContentSplit.add(animalHistoryView.getEmbeddedPanel(), ANIMAL_HISTORY_CARD);
        } else {
            animalHistoryView.refreshHistory();
        }
        showApplicationPage(ANIMAL_HISTORY_CARD, "Animal History", AnimalHistory, false, true);
    }

    private void showAboutSystemView() {
        if (aboutSystemView == null) {
            aboutSystemView = new AboutSystemForm(currentUserId, currentUsername, this);
            pnlContentSplit.add(aboutSystemView.getEmbeddedPanel(), ABOUT_SYSTEM_CARD);
        }
        showApplicationPage(ABOUT_SYSTEM_CARD, "About System", AboutSystem, false, false);
    }

    private void showUserManagementView() {
        if (userSession == null || !userSession.isAdmin() || btnNavUsers == null) {
            JOptionPane.showMessageDialog(this, "Administrator access is required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (userManagementView == null) {
            userManagementView = new UserManagementPanel(userSession);
            pnlContentSplit.add(userManagementView, USER_MANAGEMENT_CARD);
        } else {
            userManagementView.refreshUsers();
        }
        showApplicationPage(USER_MANAGEMENT_CARD, "User Management",
                btnNavUsers, false, true);
    }

    private void showMyProfileView() {
        if (userSession == null || !userSession.isActive()) {
            JOptionPane.showMessageDialog(this, "Sign in to view your profile.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (myProfileView == null) {
            myProfileView = new MyProfilePanel(userSession);
            pnlContentSplit.add(myProfileView, MY_PROFILE_CARD);
        } else {
            myProfileView.refreshProfile();
        }
        showApplicationPage(MY_PROFILE_CARD, "My Profile",
                btnNavProfile, false, true);
    }

    private void showApplicationPage(String card, String title, JButton navigationButton,
            boolean showStatistics, boolean showRefresh) {
        ((java.awt.CardLayout) pnlContentSplit.getLayout()).show(pnlContentSplit, card);
        jLabel1.setText(title);
        pnlStatsRow.setVisible(showStatistics);
        btnRefresh.setVisible(showRefresh);
        getRootPane().setDefaultButton(null);
        setActiveNavigationButton(navigationButton);
        pnlMainBody.revalidate();
        pnlMainBody.repaint();
    }

    void showDashboardFromEmbeddedView() {
        showDashboardView();
    }

    private void setActiveNavigationButton(JButton button) {
        if (activeNavigationButton != null && activeNavigationButton != button) {
            styleSidebarInactiveButton(activeNavigationButton);
        }
        activeNavigationButton = button;
        styleSidebarActiveButton(button);
    }

    private void refreshManagementView() {
        String previousSelection = (String) typeanimalsarea.getSelectedItem();
        if (!isDatabaseAvailable()) {
            totalofanimalssearchresult.setText("—");
            animalsTableModel.setRowCount(0);
            DetailsofAnimals.setText("Database unavailable. Check the connection and try again.");
            txtRecentActivity.setText("History activity could not be loaded.");
            managementLoaded = false;
            return;
        }

        List<String> types = loadAnimalTypes();
        List<AnimalHistory> died = loadDiedHistory();
        List<AnimalHistory> transferred = loadTransferredHistory();
        List<Animal> allAlive = loadAllAliveAnimals();
        loadAnimalTypesComboBox(types, previousSelection);

        String activeFilter = (String) typeanimalsarea.getSelectedItem();
        if (activeFilter != null && !"All Animals".equals(activeFilter)) {
            populateAnimalsTable(loadAnimalsByType(activeFilter));
        } else {
            populateAnimalsTable(allAlive);
        }

        loadRecentActivity(died, transferred);
        managementLoaded = true;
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
        btnNavManagement = new javax.swing.JButton();
        AddAnimal = new javax.swing.JButton();
        AnimalHistory = new javax.swing.JButton();
        AboutSystem = new javax.swing.JButton();
        btnNavUsers = new javax.swing.JButton();
        btnNavProfile = new javax.swing.JButton();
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
        pnlDashboardOverview = new DashboardOverviewPanel();
        pnlManagementView = new javax.swing.JPanel();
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
        btnNavDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavDashboardActionPerformed(evt);
            }
        });

        btnNavManagement.setBackground(new java.awt.Color(255, 255, 255));
        btnNavManagement.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnNavManagement.setForeground(new java.awt.Color(36, 43, 38));
        btnNavManagement.setText("Animal Management");
        btnNavManagement.setFocusPainted(false);
        btnNavManagement.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavManagement.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavManagementActionPerformed(evt);
            }
        });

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

        btnNavUsers.setBackground(new java.awt.Color(255, 255, 255));
        btnNavUsers.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnNavUsers.setForeground(new java.awt.Color(36, 43, 38));
        btnNavUsers.setText("User Management");
        btnNavUsers.setFocusPainted(false);
        btnNavUsers.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavUsers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavUsersActionPerformed(evt);
            }
        });

        btnNavProfile.setBackground(new java.awt.Color(255, 255, 255));
        btnNavProfile.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnNavProfile.setForeground(new java.awt.Color(36, 43, 38));
        btnNavProfile.setText("My Profile");
        btnNavProfile.setFocusPainted(false);
        btnNavProfile.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavProfileActionPerformed(evt);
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
                    .addComponent(btnNavManagement, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(AddAnimal, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(AnimalHistory, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(AboutSystem, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavUsers, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(btnNavProfile, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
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
                .addComponent(btnNavManagement, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(AddAnimal, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(AnimalHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(AboutSystem, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnNavUsers, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnNavProfile, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 261, Short.MAX_VALUE)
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
        pnlContentSplit.setLayout(new java.awt.CardLayout());
        pnlManagementView.setBackground(new java.awt.Color(245, 246, 244));
        pnlManagementView.setLayout(new java.awt.BorderLayout(16, 0));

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

        pnlManagementView.add(SearchFunctionPanel, java.awt.BorderLayout.CENTER);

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

        pnlManagementView.add(pnlRightColumn, java.awt.BorderLayout.LINE_END);
        pnlContentSplit.add(pnlDashboardOverview, DASHBOARD_CARD);
        pnlContentSplit.add(pnlManagementView, MANAGEMENT_CARD);

        pnlMainBody.add(pnlContentSplit, java.awt.BorderLayout.CENTER);

        jPanel1.add(pnlMainBody, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNavDashboardActionPerformed(java.awt.event.ActionEvent evt) {
        showDashboardView();
    }

    private void btnNavManagementActionPerformed(java.awt.event.ActionEvent evt) {
        showManagementView();
    }

    private void btnNavUsersActionPerformed(java.awt.event.ActionEvent evt) {
        showUserManagementView();
    }

    private void btnNavProfileActionPerformed(java.awt.event.ActionEvent evt) {
        showMyProfileView();
    }

    private void AddAnimalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddAnimalActionPerformed
        showAddAnimalView();
    }//GEN-LAST:event_AddAnimalActionPerformed

    private void AnimalHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AnimalHistoryActionPerformed
        showAnimalHistoryView();
    }//GEN-LAST:event_AnimalHistoryActionPerformed

    private void AboutSystemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AboutSystemActionPerformed
        showAboutSystemView();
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
        if (activeNavigationButton == AnimalHistory) {
            if (animalHistoryView != null) {
                animalHistoryView.refreshHistory();
            }
        } else if (activeNavigationButton == btnNavUsers) {
            if (userManagementView != null) {
                userManagementView.refreshUsers();
            }
        } else if (activeNavigationButton == btnNavProfile) {
            if (myProfileView != null) {
                myProfileView.refreshProfile();
            }
        } else if (activeNavigationButton == btnNavManagement) {
            refreshManagementView();
            refreshDashboard();
        } else {
            refreshDashboard();
        }
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void ShowDetailsofanimalsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ShowDetailsofanimalsActionPerformed
        showSelectedAnimalDetails();
    }//GEN-LAST:event_ShowDetailsofanimalsActionPerformed

    private void EditAnimalActionPerformed(java.awt.event.ActionEvent evt) {
        if (userSession == null || !userSession.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Administrator access is required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int selectedRow = resultofanimalssearch.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an animal to edit.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = resultofanimalssearch.convertRowIndexToModel(selectedRow);
        int animalId = ((Number) animalsTableModel.getValueAt(modelRow, 0)).intValue();
        if (animalId <= 0) {
            JOptionPane.showMessageDialog(this, "The selected animal ID is invalid.",
                    "Unable to Edit Animal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        AddEditAnimalForm editForm =
                new AddEditAnimalForm(userSession, animalId, this);
        setVisible(false);
        editForm.setVisible(true);
    }

    private void TransfermovetotransferredhistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TransfermovetotransferredhistoryActionPerformed
        if (userSession == null || !userSession.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Administrator access is required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int selectedRow = resultofanimalssearch.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an animal first!");
            return;
        }

        int modelRow = resultofanimalssearch.convertRowIndexToModel(selectedRow);
        int animalId = ((Number) animalsTableModel.getValueAt(modelRow, 0)).intValue();
        String animalName = (String) animalsTableModel.getValueAt(modelRow, 2);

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
        if (userSession == null || !userSession.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Administrator access is required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int selectedRow = resultofanimalssearch.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an animal first!");
            return;
        }

        int modelRow = resultofanimalssearch.convertRowIndexToModel(selectedRow);
        int animalId = ((Number) animalsTableModel.getValueAt(modelRow, 0)).intValue();
        String animalName = (String) animalsTableModel.getValueAt(modelRow, 2);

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
            if (userSession != null) {
                userSession.clear();
            }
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
    private javax.swing.JButton btnNavManagement;
    private javax.swing.JButton btnNavUsers;
    private javax.swing.JButton btnNavProfile;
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
    private zams_ui.DashboardOverviewPanel pnlDashboardOverview;
    private javax.swing.JPanel pnlDetailsCard;
    private javax.swing.JPanel pnlMainBody;
    private javax.swing.JPanel pnlManagementView;
    private javax.swing.JPanel pnlRightColumn;
    private javax.swing.JPanel pnlStatsRow;
    private javax.swing.JTable resultofanimalssearch;
    private javax.swing.JTextField totalofallanimals;
    private javax.swing.JTextField totalofanimalssearchresult;
    private javax.swing.JTextArea txtRecentActivity;
    private javax.swing.JComboBox<String> typeanimalsarea;
    // End of variables declaration//GEN-END:variables
}
