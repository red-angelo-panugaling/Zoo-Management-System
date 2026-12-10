package zams_ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class AboutSystemForm extends JFrame {

    private static final String[][] FEATURES = {
        {"Dashboard",
            "View animal counts, type summaries, recent registrations, and recorded lifecycle activity."},
        {"Animal Management",
            "Search and filter active animals, review their records, edit details, or record a lifecycle event."},
        {"Animal Registration",
            "Register an animal with an existing type, arrival date, and optional details."},
        {"Animal Details",
            "Open a read-only animal profile with its ID, type, status, dates, and available history."},
        {"Death Records",
            "Record a death date and cause through the existing animal lifecycle workflow."},
        {"Transfer Records",
            "Record a transfer date, destination, and reason, then review the event in Animal History."},
        {"Animal History",
            "Review recorded death and transfer events with their available dates and details."}
    };

    private final int currentUserId;
    private final String currentUsername;
    private final DashboardForm returnToDashboard;
    private JPanel rootPanel;
    private JPanel pageHeader;
    private boolean embeddedMode;

    public AboutSystemForm(int userId, String username, DashboardForm dashboard) {
        currentUserId = userId;
        currentUsername = username != null && !username.trim().isEmpty()
                ? username.trim() : "User";
        returnToDashboard = dashboard;

        initComponents();
        buildPage();
        setSize(new Dimension(1080, 760));
        setLocationRelativeTo(dashboard);
    }

    public AboutSystemForm(int userId, String username) {
        this(userId, username, null);
    }

    public AboutSystemForm() {
        this(0, "Guest", null);
    }

    private void initComponents() {
        setTitle("About System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(820, 620));

        rootPanel = new JPanel(new BorderLayout());
        setContentPane(rootPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                returnToPreviousScreen();
            }
        });
    }

    private void buildPage() {
        rootPanel.setBackground(ZamsTheme.CANVAS);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(
                ZamsTheme.SPACE_24, ZamsTheme.SPACE_24,
                ZamsTheme.SPACE_20, ZamsTheme.SPACE_24));

        JPanel page = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_16));
        page.setOpaque(false);
        rootPanel.add(page, BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(ZamsTheme.SPACE_16, 0));
        header.setOpaque(false);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("ZAMSDB  |  ZOO MANAGEMENT SYSTEM");
        brand.setFont(ZamsTheme.LABEL);
        brand.setForeground(ZamsTheme.PRIMARY);
        JLabel title = new JLabel("About System");
        title.setFont(ZamsTheme.PAGE_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("System purpose, features, and verified project information.");
        subtitle.setFont(ZamsTheme.BODY);
        subtitle.setForeground(ZamsTheme.TEXT_SECONDARY);
        heading.add(brand);
        heading.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        heading.add(title);
        heading.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        heading.add(subtitle);
        header.add(heading, BorderLayout.CENTER);

        JButton backButton = ZamsTheme.secondaryButton("Back to Dashboard");
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(event -> returnToPreviousScreen());
        JPanel headerAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        headerAction.setOpaque(false);
        headerAction.add(backButton);
        header.add(headerAction, BorderLayout.EAST);
        pageHeader = header;
        page.add(pageHeader, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(createIdentityCard());
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        content.add(createOverviewCard());
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        content.add(createFeaturesCard());
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        content.add(createSystemInformationCard());

        JScrollPane contentScroll = new JScrollPane(content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        contentScroll.setOpaque(false);
        contentScroll.getViewport().setOpaque(false);
        page.add(contentScroll, BorderLayout.CENTER);

        JLabel footer = new JLabel("ZAMSDB  |  Zoo Animal Management System");
        footer.setFont(ZamsTheme.BODY);
        footer.setForeground(ZamsTheme.TEXT_SECONDARY);
        page.add(footer, BorderLayout.SOUTH);
    }

    private JPanel createIdentityCard() {
        JPanel card = createCard(new BorderLayout(ZamsTheme.SPACE_16, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, ZamsTheme.SECONDARY_ACCENT),
                ZamsTheme.cardBorder()));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("ZAMSDB");
        name.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 26));
        name.setForeground(ZamsTheme.PRIMARY);
        JLabel productName = new JLabel("Zoo Animal Management System");
        productName.setFont(ZamsTheme.SECTION_TITLE);
        productName.setForeground(ZamsTheme.TEXT_PRIMARY);
        JTextArea description = createReadOnlyText(
                "A desktop application for registering animals and reviewing their current records and lifecycle history.",
                2);
        identity.add(name);
        identity.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        identity.add(productName);
        identity.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        identity.add(description);
        card.add(identity, BorderLayout.CENTER);

        JLabel applicationBadge = new JLabel("ANIMAL RECORDS", JLabel.CENTER);
        applicationBadge.setFont(ZamsTheme.LABEL);
        applicationBadge.setForeground(ZamsTheme.PRIMARY);
        applicationBadge.setBackground(new java.awt.Color(0xE9, 0xF1, 0xE8));
        applicationBadge.setOpaque(true);
        applicationBadge.setBorder(BorderFactory.createEmptyBorder(
                ZamsTheme.SPACE_8, ZamsTheme.SPACE_12,
                ZamsTheme.SPACE_8, ZamsTheme.SPACE_12));
        card.add(applicationBadge, BorderLayout.EAST);
        return card;
    }

    private JPanel createOverviewCard() {
        JPanel card = createCard(new BorderLayout(0, ZamsTheme.SPACE_8));
        card.add(createSectionHeading("System Overview"), BorderLayout.NORTH);
        card.add(createReadOnlyText(
                "ZAMSDB brings animal registration, active-animal management, and recorded death or transfer information into one desktop application. "
                + "Staff can locate animal records, review key details, and follow recorded lifecycle events in the same application.",
                3), BorderLayout.CENTER);
        return card;
    }

    private JPanel createFeaturesCard() {
        JPanel card = createCard(new BorderLayout(0, ZamsTheme.SPACE_12));
        card.add(createSectionHeading("Main Features"), BorderLayout.NORTH);

        JPanel featureGrid = new JPanel(new GridLayout(0, 2,
                ZamsTheme.SPACE_12, ZamsTheme.SPACE_12));
        featureGrid.setOpaque(false);
        for (String[] feature : FEATURES) {
            featureGrid.add(createFeatureCard(feature[0], feature[1]));
        }
        card.add(featureGrid, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFeatureCard(String title, String description) {
        JPanel featureCard = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_8));
        featureCard.setBackground(ZamsTheme.SURFACE);
        featureCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ZamsTheme.BORDER),
                BorderFactory.createEmptyBorder(
                        ZamsTheme.SPACE_12, ZamsTheme.SPACE_12,
                        ZamsTheme.SPACE_12, ZamsTheme.SPACE_12)));

        JLabel titleLabel = createSectionHeading(title);
        titleLabel.setFont(ZamsTheme.LABEL);
        featureCard.add(titleLabel, BorderLayout.NORTH);
        featureCard.add(createReadOnlyText(description, 3), BorderLayout.CENTER);
        return featureCard;
    }

    private JPanel createSystemInformationCard() {
        JPanel card = createCard(new BorderLayout(0, ZamsTheme.SPACE_12));
        card.add(createSectionHeading("System Information"), BorderLayout.NORTH);

        JPanel information = new JPanel(new GridLayout(0, 2,
                ZamsTheme.SPACE_16, ZamsTheme.SPACE_8));
        information.setOpaque(false);
        addInformationRow(information, "System identity", "ZAMSDB - Zoo Animal Management System");
        addInformationRow(information, "Project title", "ZAMS");
        addInformationRow(information, "Version", "Not specified in project metadata");
        addInformationRow(information, "Technology", "Java 8, Java Swing");
        addInformationRow(information, "Build tooling", "Apache Ant; NetBeans project");
        addInformationRow(information, "Database", "MySQL (zams_db)");
        addInformationRow(information, "Release information", "Not specified");
        addInformationRow(information, "Developer / team",
                "Not listed in the project documentation");
        card.add(information, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCard(BorderLayout layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return card;
    }

    public JPanel getEmbeddedPanel() {
        embeddedMode = true;
        pageHeader.setVisible(false);
        rootPanel.revalidate();
        return rootPanel;
    }

    private JLabel createSectionHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ZamsTheme.SECTION_TITLE);
        label.setForeground(ZamsTheme.TEXT_PRIMARY);
        return label;
    }

    private JTextArea createReadOnlyText(String text, int rows) {
        JTextArea area = new JTextArea(text, rows, 30);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(ZamsTheme.BODY);
        area.setForeground(ZamsTheme.TEXT_SECONDARY);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setCaretPosition(0);
        return area;
    }

    private void addInformationRow(JPanel panel, String labelText, String valueText) {
        JLabel label = new JLabel(labelText);
        label.setFont(ZamsTheme.LABEL);
        label.setForeground(ZamsTheme.TEXT_SECONDARY);
        JLabel value = new JLabel(valueText);
        value.setFont(ZamsTheme.BODY);
        value.setForeground(ZamsTheme.TEXT_PRIMARY);
        panel.add(label);
        panel.add(value);
    }

    private void returnToPreviousScreen() {
        if (embeddedMode && returnToDashboard != null) {
            returnToDashboard.showDashboardFromEmbeddedView();
            return;
        }
        if (returnToDashboard != null) {
            returnToDashboard.setVisible(true);
            returnToDashboard.toFront();
        } else {
            DashboardForm dashboard = new DashboardForm(currentUserId, currentUsername);
            dashboard.setVisible(true);
        }
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AboutSystemForm().setVisible(true));
    }
}
