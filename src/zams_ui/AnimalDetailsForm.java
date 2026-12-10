package zams_ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import zams_model.Animal;
import zams_model.AnimalDAO;
import zams_model.AnimalHistory;
import zams_model.AnimalHistoryDAO;
import zams_model.UserSession;

public class AnimalDetailsForm extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(AnimalDetailsForm.class.getName());
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("MMMM d, yyyy", Locale.ENGLISH);
    private static final SimpleDateFormat DATE_TIME_FORMAT =
            new SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.ENGLISH);

    private final int currentUserId;
    private final String currentUsername;
    private final UserSession userSession;
    private final int animalId;
    private final DashboardForm returnToDashboard;
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalHistoryDAO historyDAO = new AnimalHistoryDAO();

    private JPanel rootPanel;
    private JLabel animalNameLabel;
    private JLabel identityLabel;
    private JLabel statusBadge;
    private JLabel animalIdValue;
    private JLabel animalNameValue;
    private JLabel animalTypeValue;
    private JLabel arrivalDateValue;
    private JLabel registeredAtValue;
    private JTextArea detailsValue;
    private JLabel historyMessageLabel;
    private JLabel loadStatusLabel;
    private JTable historyTable;
    private DefaultTableModel historyTableModel;
    private JButton editButton;
    private Animal loadedAnimal;
    private boolean profileLoaded;

    public AnimalDetailsForm(UserSession session, int selectedAnimalId,
            DashboardForm dashboard) {
        this(session, session == null ? 0 : session.getUserId(),
                session == null ? "Guest" : session.getUsername(), selectedAnimalId, dashboard);
    }

    public AnimalDetailsForm(int userId, String username, int selectedAnimalId,
            DashboardForm dashboard) {
        this(null, userId, username, selectedAnimalId, dashboard);
    }

    private AnimalDetailsForm(UserSession session, int userId, String username,
            int selectedAnimalId, DashboardForm dashboard) {
        userSession = session;
        currentUserId = userId;
        currentUsername = username != null && !username.trim().isEmpty()
                ? username.trim() : "User";
        animalId = selectedAnimalId;
        returnToDashboard = dashboard;

        initComponents();
        buildForm();
        setSize(new Dimension(960, 720));
        setLocationRelativeTo(dashboard);
        loadAnimalProfile();
    }

    public AnimalDetailsForm(int userId, String username, int selectedAnimalId) {
        this(userId, username, selectedAnimalId, null);
    }

    public AnimalDetailsForm() {
        this(0, "Guest", 0, null);
    }

    private void initComponents() {
        setTitle("Animal Details");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(760, 600));

        rootPanel = new JPanel(new BorderLayout());
        setContentPane(rootPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                returnToPreviousScreen();
            }
        });
    }

    private void buildForm() {
        rootPanel.setBackground(ZamsTheme.CANVAS);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(
                ZamsTheme.SPACE_24, ZamsTheme.SPACE_24,
                ZamsTheme.SPACE_20, ZamsTheme.SPACE_24));

        JPanel page = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_16));
        page.setOpaque(false);
        rootPanel.add(page, BorderLayout.CENTER);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("ZAMS  |  ZOO MANAGEMENT SYSTEM");
        brand.setFont(ZamsTheme.LABEL);
        brand.setForeground(ZamsTheme.PRIMARY);
        JLabel title = new JLabel("Animal Profile");
        title.setFont(ZamsTheme.PAGE_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel description = new JLabel("Read-only animal information and linked lifecycle records.");
        description.setFont(ZamsTheme.BODY);
        description.setForeground(ZamsTheme.TEXT_SECONDARY);
        heading.add(brand);
        heading.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        heading.add(title);
        heading.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        heading.add(description);
        page.add(heading, BorderLayout.NORTH);

        JPanel profileContent = new JPanel();
        profileContent.setOpaque(false);
        profileContent.setLayout(new BoxLayout(profileContent, BoxLayout.Y_AXIS));
        profileContent.add(createIdentityCard());
        profileContent.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        profileContent.add(createInformationCard());
        profileContent.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        profileContent.add(createHistoryCard());

        JScrollPane contentScroll = new JScrollPane(profileContent,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        contentScroll.setOpaque(false);
        contentScroll.getViewport().setOpaque(false);
        page.add(contentScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_8));
        footer.setOpaque(false);
        loadStatusLabel = new JLabel("Loading animal profile...");
        loadStatusLabel.setFont(ZamsTheme.BODY);
        loadStatusLabel.setForeground(ZamsTheme.INFORMATION);
        footer.add(loadStatusLabel, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT,
                ZamsTheme.SPACE_8, 0));
        actions.setOpaque(false);
        JButton backButton = ZamsTheme.secondaryButton("Back");
        backButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        backButton.addActionListener(event -> returnToPreviousScreen());
        editButton = ZamsTheme.primaryButton("Edit Animal");
        editButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        editButton.setVisible(returnToDashboard != null && userSession != null && userSession.isAdmin());
        editButton.setEnabled(false);
        editButton.addActionListener(event -> openEditAnimal());
        actions.add(backButton);
        actions.add(editButton);
        footer.add(actions, BorderLayout.SOUTH);
        page.add(footer, BorderLayout.SOUTH);
    }

    private JPanel createIdentityCard() {
        JPanel card = createCard(new BorderLayout(ZamsTheme.SPACE_16, 0));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        animalNameLabel = new JLabel("Loading animal...");
        animalNameLabel.setFont(ZamsTheme.PAGE_TITLE);
        animalNameLabel.setForeground(ZamsTheme.TEXT_PRIMARY);
        identityLabel = new JLabel("Animal ID and type will appear here.");
        identityLabel.setFont(ZamsTheme.BODY);
        identityLabel.setForeground(ZamsTheme.TEXT_SECONDARY);
        identity.add(animalNameLabel);
        identity.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        identity.add(identityLabel);
        card.add(identity, BorderLayout.CENTER);

        statusBadge = new JLabel("Loading", SwingConstants.CENTER);
        statusBadge.setFont(ZamsTheme.LABEL);
        statusBadge.setOpaque(true);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(
                ZamsTheme.SPACE_8, ZamsTheme.SPACE_12,
                ZamsTheme.SPACE_8, ZamsTheme.SPACE_12));
        statusBadge.setForeground(ZamsTheme.TEXT_SECONDARY);
        statusBadge.setBackground(ZamsTheme.SECONDARY_BACKGROUND);
        card.add(statusBadge, BorderLayout.EAST);
        return card;
    }

    private JPanel createInformationCard() {
        JPanel card = createCard(new BorderLayout(0, ZamsTheme.SPACE_16));
        card.add(createSectionHeading("Basic Information"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(0, 2,
                ZamsTheme.SPACE_16, ZamsTheme.SPACE_16));
        fields.setOpaque(false);
        animalIdValue = createValueLabel();
        animalNameValue = createValueLabel();
        animalTypeValue = createValueLabel();
        arrivalDateValue = createValueLabel();
        registeredAtValue = createValueLabel();
        fields.add(createInfoField("Animal ID", animalIdValue));
        fields.add(createInfoField("Animal Name", animalNameValue));
        fields.add(createInfoField("Animal Type", animalTypeValue));
        fields.add(createInfoField("Arrival Date", arrivalDateValue));
        fields.add(createInfoField("Registered On", registeredAtValue));

        detailsValue = new JTextArea(3, 30);
        detailsValue.setEditable(false);
        detailsValue.setFocusable(false);
        detailsValue.setLineWrap(true);
        detailsValue.setWrapStyleWord(true);
        detailsValue.setFont(ZamsTheme.BODY);
        detailsValue.setForeground(ZamsTheme.TEXT_PRIMARY);
        detailsValue.setBackground(ZamsTheme.SURFACE);
        detailsValue.setText("Loading...");
        JScrollPane detailsScroll = new JScrollPane(detailsValue);
        detailsScroll.setBorder(BorderFactory.createLineBorder(ZamsTheme.BORDER));
        detailsScroll.setPreferredSize(new Dimension(500, 78));

        JPanel information = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_16));
        information.setOpaque(false);
        information.add(fields, BorderLayout.NORTH);
        information.add(createInfoField("Details / Description", detailsScroll), BorderLayout.CENTER);
        card.add(information, BorderLayout.CENTER);
        return card;
    }

    private JPanel createHistoryCard() {
        JPanel card = createCard(new BorderLayout(0, ZamsTheme.SPACE_12));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(createSectionHeading("Record History"));
        JLabel description = new JLabel("Death and transfer events linked to this animal.");
        description.setFont(ZamsTheme.BODY);
        description.setForeground(ZamsTheme.TEXT_SECONDARY);
        heading.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        heading.add(description);
        card.add(heading, BorderLayout.NORTH);

        historyTableModel = new DefaultTableModel(
                new Object[]{"Event", "Event Date", "Record Details"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setFillsViewportHeight(true);
        historyTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        ZamsTheme.styleTable(historyTable);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(500);
        JScrollPane historyScroll = new JScrollPane(historyTable);
        historyScroll.setPreferredSize(new Dimension(700, 210));
        historyScroll.setBorder(BorderFactory.createLineBorder(ZamsTheme.BORDER));
        historyScroll.getViewport().setBackground(ZamsTheme.SURFACE);

        historyMessageLabel = new JLabel("Loading linked history...");
        historyMessageLabel.setFont(ZamsTheme.BODY);
        historyMessageLabel.setForeground(ZamsTheme.INFORMATION);
        historyMessageLabel.setBorder(BorderFactory.createEmptyBorder(
                ZamsTheme.SPACE_8, 0, 0, 0));

        JPanel historyContent = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_8));
        historyContent.setOpaque(false);
        historyContent.add(historyScroll, BorderLayout.CENTER);
        historyContent.add(historyMessageLabel, BorderLayout.SOUTH);
        card.add(historyContent, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCard(BorderLayout layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());
        card.setAlignmentX(LEFT_ALIGNMENT);
        return card;
    }

    private JLabel createSectionHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ZamsTheme.SECTION_TITLE);
        label.setForeground(ZamsTheme.TEXT_PRIMARY);
        return label;
    }

    private JLabel createValueLabel() {
        JLabel label = new JLabel("Not available");
        label.setFont(ZamsTheme.BODY);
        label.setForeground(ZamsTheme.TEXT_PRIMARY);
        return label;
    }

    private JPanel createInfoField(String labelText, java.awt.Component value) {
        JPanel field = new JPanel();
        field.setOpaque(false);
        field.setLayout(new BoxLayout(field, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(labelText);
        label.setFont(ZamsTheme.LABEL);
        label.setForeground(ZamsTheme.TEXT_SECONDARY);
        field.add(label);
        field.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        field.add(value);
        return field;
    }

    private void loadAnimalProfile() {
        if (animalId <= 0) {
            showProfileFailure("A valid animal was not selected.");
            return;
        }

        new SwingWorker<ProfileLoadResult, Void>() {
            @Override
            protected ProfileLoadResult doInBackground() throws Exception {
                Animal animal = animalDAO.getAnimalByIdOrThrow(animalId);
                if (animal == null) {
                    return new ProfileLoadResult(null, new ArrayList<AnimalHistory>(), null);
                }
                try {
                    return new ProfileLoadResult(animal,
                            historyDAO.getHistoryForAnimalIdOrThrow(animalId), null);
                } catch (java.sql.SQLException historyFailure) {
                    return new ProfileLoadResult(animal,
                            new ArrayList<AnimalHistory>(), historyFailure);
                }
            }

            @Override
            protected void done() {
                try {
                    ProfileLoadResult result = get();
                    if (result.animal == null) {
                        showProfileFailure("This animal could not be found. It may have been removed.");
                        return;
                    }
                    loadedAnimal = result.animal;
                    displayAnimal(result.animal);
                    profileLoaded = true;
                    editButton.setEnabled(returnToDashboard != null
                            && userSession != null && userSession.isAdmin());

                    if (result.historyFailure != null) {
                        LOGGER.log(Level.SEVERE,
                                "Unable to load linked history for animal ID " + animalId,
                                result.historyFailure);
                        historyMessageLabel.setText(
                                "History could not be loaded. Animal information is available, but history is unverified.");
                        historyMessageLabel.setForeground(ZamsTheme.ERROR);
                        loadStatusLabel.setText("Animal profile loaded; history could not be verified.");
                        loadStatusLabel.setForeground(ZamsTheme.WARNING);
                    } else {
                        displayHistory(result.history);
                        loadStatusLabel.setText("Animal profile loaded.");
                        loadStatusLabel.setForeground(ZamsTheme.SUCCESS);
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    LOGGER.log(Level.SEVERE, "Animal profile loading was interrupted.", exception);
                    showProfileFailure("Animal details could not be loaded. Please try again.");
                } catch (ExecutionException exception) {
                    LOGGER.log(Level.SEVERE, "Unable to load animal profile for ID " + animalId,
                            exception.getCause());
                    showProfileFailure("Animal details could not be loaded. Check the database connection and try again.");
                }
            }
        }.execute();
    }

    private void displayAnimal(Animal animal) {
        String name = displayValue(animal.getName(), "Name not available");
        String type = displayValue(animal.getAnimalTypeName(), "Type not available");
        animalNameLabel.setText(name);
        identityLabel.setText("Animal ID: " + animal.getId() + "  |  Type: " + type);
        animalIdValue.setText(String.valueOf(animal.getId()));
        animalNameValue.setText(name);
        animalTypeValue.setText(type);
        arrivalDateValue.setText(animal.getDateArrived() == null
                ? "Not available" : DATE_FORMAT.format(animal.getDateArrived()));
        registeredAtValue.setText(animal.getCreatedAt() == null
                ? "Not available" : DATE_TIME_FORMAT.format(animal.getCreatedAt()));
        String details = animal.getDetails();
        detailsValue.setText(details == null || details.trim().isEmpty()
                ? "No additional details recorded." : details.trim());
        detailsValue.setCaretPosition(0);
        displayStatus(animal.getStatus());
    }

    private void displayStatus(String status) {
        String normalized = status == null ? "" : status.trim().toLowerCase(java.util.Locale.ROOT);
        if ("alive".equals(normalized)) {
            setStatusBadge("Alive", ZamsTheme.SUCCESS, new Color(0xE9, 0xF1, 0xE8));
        } else if ("deceased".equals(normalized)) {
            setStatusBadge("Deceased", ZamsTheme.ERROR, new Color(0xF8, 0xE9, 0xE9));
        } else if ("transferred".equals(normalized)) {
            setStatusBadge("Transferred", ZamsTheme.INFORMATION, new Color(0xE9, 0xF0, 0xF4));
        } else {
            setStatusBadge("Status unavailable", ZamsTheme.TEXT_SECONDARY,
                    ZamsTheme.SECONDARY_BACKGROUND);
        }
    }

    private void setStatusBadge(String text, Color foreground, Color background) {
        statusBadge.setText(text);
        statusBadge.setForeground(foreground);
        statusBadge.setBackground(background);
    }

    private void displayHistory(List<AnimalHistory> records) {
        historyTableModel.setRowCount(0);
        for (AnimalHistory record : records) {
            String event = "Death".equals(record.getActionType()) ? "Death" : "Transfer";
            String eventDate = record.getDate() == null
                    ? "Not available" : DATE_FORMAT.format(record.getDate());
            String recordDetails = "Death".equals(record.getActionType())
                    ? deathDetails(record)
                    : transferDetails(record);
            historyTableModel.addRow(new Object[]{event, eventDate, recordDetails});
        }

        if (records.isEmpty()) {
            historyMessageLabel.setText("No linked death or transfer history is recorded for this animal.");
            historyMessageLabel.setForeground(ZamsTheme.TEXT_SECONDARY);
        } else {
            historyMessageLabel.setText(records.size() + " linked record"
                    + (records.size() == 1 ? "" : "s"));
            historyMessageLabel.setForeground(ZamsTheme.TEXT_SECONDARY);
        }
    }

    private String transferDetails(AnimalHistory record) {
        String destination = displayValue(record.getPlace(), "Not recorded");
        String reason = displayValue(record.getReason(), "Not recorded");
        return "Destination: " + destination + "  |  Reason: " + reason;
    }

    private String deathDetails(AnimalHistory record) {
        String cause = "Cause: " + displayValue(record.getReason(), "Not recorded");
        String notes = record.getNotes();
        return notes == null || notes.trim().isEmpty()
                ? cause : cause + "  |  Notes: " + notes.trim();
    }

    private String displayValue(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private void showProfileFailure(String message) {
        profileLoaded = false;
        editButton.setEnabled(false);
        animalNameLabel.setText("Animal profile unavailable");
        identityLabel.setText("");
        animalIdValue.setText("Not available");
        animalNameValue.setText("Not available");
        animalTypeValue.setText("Not available");
        arrivalDateValue.setText("Not available");
        detailsValue.setText("Profile information is unavailable.");
        historyTableModel.setRowCount(0);
        statusBadge.setText("Unavailable");
        statusBadge.setForeground(ZamsTheme.ERROR);
        statusBadge.setBackground(new Color(0xF8, 0xE9, 0xE9));
        historyMessageLabel.setText("History is unavailable because the animal profile could not be loaded.");
        historyMessageLabel.setForeground(ZamsTheme.ERROR);
        loadStatusLabel.setText(message);
        loadStatusLabel.setForeground(ZamsTheme.ERROR);
    }

    private void openEditAnimal() {
        if (!profileLoaded || loadedAnimal == null || returnToDashboard == null) {
            return;
        }
        if (userSession == null || !userSession.isAdmin()) {
            return;
        }
        AddEditAnimalForm editForm = new AddEditAnimalForm(
                userSession, animalId, returnToDashboard);
        dispose();
        editForm.setVisible(true);
    }

    private void returnToPreviousScreen() {
        if (returnToDashboard != null) {
            returnToDashboard.setVisible(true);
            returnToDashboard.toFront();
        }
        dispose();
    }

    private static final class ProfileLoadResult {
        private final Animal animal;
        private final List<AnimalHistory> history;
        private final java.sql.SQLException historyFailure;

        private ProfileLoadResult(Animal animal, List<AnimalHistory> history,
                java.sql.SQLException historyFailure) {
            this.animal = animal;
            this.history = history;
            this.historyFailure = historyFailure;
        }
    }
}
