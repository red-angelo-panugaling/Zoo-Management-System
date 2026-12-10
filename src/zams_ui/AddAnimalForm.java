package zams_ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingWorker;
import javax.swing.text.DateFormatter;
import zams_model.Animal;
import zams_model.AnimalDAO;
import zams_model.AnimalType;
import zams_model.AnimalTypeDAO;
import zams_model.UserSession;

public class AddAnimalForm extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(AddAnimalForm.class.getName());
    private static final int NAME_MAX_LENGTH = 100;
    private static final int DETAILS_MAX_LENGTH = 45;

    private final int currentUserId;
    private final String currentUsername;
    private final UserSession userSession;
    private final DashboardForm returnToDashboard;
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalTypeDAO animalTypeDAO = new AnimalTypeDAO();
    private final List<AnimalType> animalTypes = new ArrayList<>();

    private JPanel rootPanel;
    private JPanel pageHeading;
    private JComboBox<AnimalType> animalTypeCombo;
    private JTextField animalNameField;
    private JSpinner arrivalDateSpinner;
    private JTextArea detailsArea;
    private JButton saveButton;
    private JButton clearButton;
    private JButton cancelButton;
    private JLabel statusLabel;
    private boolean typesLoaded;
    private boolean typeLoadFailed;
    private boolean submissionInProgress;
    private boolean embeddedMode;

    public AddAnimalForm(UserSession session, DashboardForm dashboard) {
        this(session, session == null ? 0 : session.getUserId(),
                session == null ? "Guest" : session.getUsername(), dashboard);
    }

    public AddAnimalForm(int userId, String username, DashboardForm dashboard) {
        this(null, userId, username, dashboard);
    }

    private AddAnimalForm(UserSession session, int userId, String username,
            DashboardForm dashboard) {
        userSession = session;
        currentUserId = userId;
        currentUsername = username != null && !username.trim().isEmpty()
                ? username.trim() : "User";
        returnToDashboard = dashboard;

        initComponents();
        buildForm();
        startLoadingAnimalTypes();
        setSize(new Dimension(780, 700));
        setLocationRelativeTo(dashboard);
    }

    public AddAnimalForm(int userId, String username) {
        this(userId, username, null);
    }

    public AddAnimalForm(int userId) {
        this(userId, "");
    }

    public AddAnimalForm() {
        this(0, "Guest");
    }

    private void initComponents() {
        setTitle("Add New Animal");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(640, 600));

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

        JPanel page = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_20));
        page.setOpaque(false);
        rootPanel.add(page, BorderLayout.CENTER);

        pageHeading = new JPanel();
        pageHeading.setOpaque(false);
        pageHeading.setLayout(new BoxLayout(pageHeading, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("ZAMS  |  ZOO MANAGEMENT SYSTEM");
        brand.setFont(ZamsTheme.LABEL);
        brand.setForeground(ZamsTheme.PRIMARY);
        JLabel title = new JLabel("Add New Animal");
        title.setFont(ZamsTheme.PAGE_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel description = new JLabel(
                "Register an animal using its existing type and arrival information.");
        description.setFont(ZamsTheme.BODY);
        description.setForeground(ZamsTheme.TEXT_SECONDARY);
        pageHeading.add(brand);
        pageHeading.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        pageHeading.add(title);
        pageHeading.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        pageHeading.add(description);
        page.add(pageHeading, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_16));
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());

        JPanel cardHeading = new JPanel();
        cardHeading.setOpaque(false);
        cardHeading.setLayout(new BoxLayout(cardHeading, BoxLayout.Y_AXIS));
        JLabel sectionTitle = new JLabel("Animal Information");
        sectionTitle.setFont(ZamsTheme.SECTION_TITLE);
        sectionTitle.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel requiredNote = new JLabel("Fields marked with * are required.");
        requiredNote.setFont(ZamsTheme.BODY);
        requiredNote.setForeground(ZamsTheme.TEXT_SECONDARY);
        cardHeading.add(sectionTitle);
        cardHeading.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        cardHeading.add(requiredNote);
        card.add(cardHeading, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(createFieldGroup("Animal Name *", createNameField()));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        fields.add(createFieldGroup("Animal Type *", createAnimalTypeCombo()));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        fields.add(createFieldGroup("Arrival Date *", createArrivalDateSpinner()));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        fields.add(createFieldGroup("Details (optional)", createDetailsArea()));
        card.add(fields, BorderLayout.CENTER);

        JPanel scrollContent = new FormScrollContentPanel();
        scrollContent.setOpaque(false);
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        scrollContent.add(card);

        JScrollPane formScroll = new JScrollPane(scrollContent,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        page.add(formScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_8));
        footer.setOpaque(false);
        statusLabel = new JLabel("Loading available animal types...");
        statusLabel.setFont(ZamsTheme.BODY);
        statusLabel.setForeground(ZamsTheme.INFORMATION);
        footer.add(statusLabel, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, ZamsTheme.SPACE_8, 0));
        actions.setOpaque(false);
        cancelButton = createActionButton("Cancel / Back", ButtonStyle.NEUTRAL);
        clearButton = createActionButton("Clear Form", ButtonStyle.SECONDARY);
        saveButton = createActionButton("Save Animal", ButtonStyle.PRIMARY);
        cancelButton.addActionListener(event -> returnToPreviousScreen());
        clearButton.addActionListener(event -> clearForm());
        saveButton.addActionListener(event -> saveAnimal());
        actions.add(cancelButton);
        actions.add(clearButton);
        actions.add(saveButton);
        footer.add(actions, BorderLayout.SOUTH);
        page.add(footer, BorderLayout.SOUTH);

        saveButton.setEnabled(false);
        getRootPane().setDefaultButton(saveButton);
    }

    private JTextField createNameField() {
        animalNameField = new JTextField();
        animalNameField.setColumns(28);
        animalNameField.setPreferredSize(new Dimension(300, 42));
        animalNameField.setToolTipText("Enter an animal name (maximum 100 characters).");
        animalNameField.getAccessibleContext().setAccessibleName("Animal Name");
        ZamsTheme.styleTextField(animalNameField);
        return animalNameField;
    }

    private JComboBox<AnimalType> createAnimalTypeCombo() {
        animalTypeCombo = new JComboBox<AnimalType>();
        animalTypeCombo.setPreferredSize(new Dimension(300, 42));
        animalTypeCombo.setRenderer(animalTypeRenderer());
        animalTypeCombo.setToolTipText("Select a type already registered in the system.");
        animalTypeCombo.getAccessibleContext().setAccessibleName("Animal Type");
        animalTypeCombo.setEnabled(false);
        ZamsTheme.styleCombo(animalTypeCombo);
        return animalTypeCombo;
    }

    private ListCellRenderer<? super AnimalType> animalTypeRenderer() {
        return new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index,
                    boolean selected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, cellHasFocus);
                if (value instanceof AnimalType) {
                    label.setText(((AnimalType) value).getTypeName());
                } else {
                    label.setText("-- Select animal type --");
                }
                return label;
            }
        };
    }

    private JSpinner createArrivalDateSpinner() {
        arrivalDateSpinner = new JSpinner(new SpinnerDateModel(
                new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(arrivalDateSpinner, "yyyy-MM-dd");
        DateFormatter formatter = (DateFormatter) editor.getTextField().getFormatter();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setLenient(false);
        formatter.setFormat(dateFormat);
        formatter.setAllowsInvalid(false);
        editor.getTextField().setColumns(14);
        editor.getTextField().setHorizontalAlignment(JTextField.LEFT);
        editor.getTextField().getAccessibleContext().setAccessibleName("Arrival Date");
        arrivalDateSpinner.setEditor(editor);
        arrivalDateSpinner.setPreferredSize(new Dimension(190, 42));
        arrivalDateSpinner.setToolTipText("Enter or select a date in YYYY-MM-DD format.");
        return arrivalDateSpinner;
    }

    private JScrollPane createDetailsArea() {
        detailsArea = new JTextArea(4, 28);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(ZamsTheme.BODY);
        detailsArea.setForeground(ZamsTheme.TEXT_PRIMARY);
        detailsArea.setBackground(ZamsTheme.SURFACE);
        detailsArea.setBorder(BorderFactory.createEmptyBorder(
                ZamsTheme.SPACE_8, ZamsTheme.SPACE_12,
                ZamsTheme.SPACE_8, ZamsTheme.SPACE_12));
        detailsArea.setToolTipText("Optional notes; maximum 45 characters.");
        detailsArea.getAccessibleContext().setAccessibleName("Details");
        JScrollPane scroll = new JScrollPane(detailsArea);
        scroll.setBorder(ZamsTheme.inputBorder(ZamsTheme.BORDER));
        scroll.setPreferredSize(new Dimension(300, 104));
        scroll.setMinimumSize(new Dimension(180, 90));
        return scroll;
    }

    private JPanel createFieldGroup(String labelText, JComponent field) {
        JPanel group = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_8));
        group.setOpaque(false);
        group.setAlignmentX(LEFT_ALIGNMENT);
        JLabel label = new JLabel(labelText);
        label.setFont(ZamsTheme.LABEL);
        label.setForeground(ZamsTheme.TEXT_PRIMARY);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JButton createActionButton(String text, ButtonStyle style) {
        JButton button = new JButton(text);
        button.setFont(ZamsTheme.BUTTON);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (style == ButtonStyle.PRIMARY) {
            button.setForeground(Color.WHITE);
            button.setBackground(ZamsTheme.PRIMARY);
            button.setBorder(BorderFactory.createEmptyBorder(
                    ZamsTheme.SPACE_8, ZamsTheme.SPACE_16,
                    ZamsTheme.SPACE_8, ZamsTheme.SPACE_16));
            addHover(button, ZamsTheme.PRIMARY_HOVER, ZamsTheme.PRIMARY);
        } else if (style == ButtonStyle.SECONDARY) {
            button.setForeground(ZamsTheme.TEXT_PRIMARY);
            button.setBackground(ZamsTheme.SURFACE);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ZamsTheme.BORDER),
                    BorderFactory.createEmptyBorder(
                            ZamsTheme.SPACE_8, ZamsTheme.SPACE_16,
                            ZamsTheme.SPACE_8, ZamsTheme.SPACE_16)));
            addHover(button, ZamsTheme.CANVAS, ZamsTheme.SURFACE);
        } else {
            button.setForeground(ZamsTheme.TEXT_SECONDARY);
            button.setBackground(ZamsTheme.CANVAS);
            button.setBorder(BorderFactory.createEmptyBorder(
                    ZamsTheme.SPACE_8, ZamsTheme.SPACE_16,
                    ZamsTheme.SPACE_8, ZamsTheme.SPACE_16));
            addHover(button, ZamsTheme.SECONDARY_BACKGROUND, ZamsTheme.CANVAS);
        }
        return button;
    }

    private void addHover(final JButton button, final Color hover, final Color normal) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                button.setBackground(normal);
            }
        });
    }

    private void startLoadingAnimalTypes() {
        new SwingWorker<List<AnimalType>, Void>() {
            @Override
            protected List<AnimalType> doInBackground() throws Exception {
                return animalTypeDAO.getAllAnimalTypesOrThrow();
            }

            @Override
            protected void done() {
                try {
                    animalTypes.clear();
                    animalTypes.addAll(get());
                    typesLoaded = true;
                    animalTypeCombo.setModel(new DefaultComboBoxModel<AnimalType>());
                    animalTypeCombo.addItem(null);
                    for (AnimalType animalType : animalTypes) {
                        animalTypeCombo.addItem(animalType);
                    }
                    animalTypeCombo.setSelectedIndex(0);
                    animalTypeCombo.setEnabled(!animalTypes.isEmpty());
                    if (animalTypes.isEmpty()) {
                        setStatus("No animal types are configured. Ask an administrator to add one.",
                                ZamsTheme.WARNING);
                    } else {
                        setStatus("Select an existing animal type to continue.",
                                ZamsTheme.INFORMATION);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    handleTypeLoadFailure(e);
                } catch (ExecutionException e) {
                    handleTypeLoadFailure(e.getCause() == null ? e : e.getCause());
                } finally {
                    updateSaveEnabled();
                }
            }
        }.execute();
    }

    public JPanel getEmbeddedPanel() {
        embeddedMode = true;
        pageHeading.setVisible(false);
        rootPanel.revalidate();
        return rootPanel;
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    private void handleTypeLoadFailure(Throwable failure) {
        typeLoadFailed = true;
        typesLoaded = false;
        animalTypes.clear();
        animalTypeCombo.setEnabled(false);
        setStatus("Animal types could not be loaded. Check the database connection.",
                ZamsTheme.ERROR);
        LOGGER.log(Level.SEVERE, "Unable to load animal types.", failure);
    }

    private void saveAnimal() {
        if (submissionInProgress) {
            return;
        }
        if (!typesLoaded || animalTypes.isEmpty()) {
            showValidationMessage("Animal types are unavailable. Check the database and try again.",
                    animalTypeCombo);
            return;
        }

        AnimalType selectedType = (AnimalType) animalTypeCombo.getSelectedItem();
        if (selectedType == null || selectedType.getId() <= 0) {
            showValidationMessage("Select an animal type.", animalTypeCombo);
            return;
        }

        String name = animalNameField.getText().trim();
        if (name.isEmpty()) {
            showValidationMessage("Enter an animal name.", animalNameField);
            return;
        }
        if (name.length() > NAME_MAX_LENGTH) {
            showValidationMessage("Animal name must not exceed 100 characters.", animalNameField);
            return;
        }

        LocalDate arrivalDate = getSelectedLocalDate();
        if (arrivalDate == null) {
            showValidationMessage("Enter a valid arrival date in YYYY-MM-DD format.",
                    arrivalDateSpinner);
            return;
        }

        String details = detailsArea.getText().trim();
        if (details.length() > DETAILS_MAX_LENGTH) {
            showValidationMessage("Details must not exceed 45 characters.", detailsArea);
            return;
        }

        final Animal animal = new Animal(
                selectedType.getId(), name, java.sql.Date.valueOf(arrivalDate), details);
        submissionInProgress = true;
        setFormEnabled(false);
        setStatus("Saving animal...", ZamsTheme.INFORMATION);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return animalDAO.addAnimalRecord(userSession, animal);
            }

            @Override
            protected void done() {
                try {
                    if (!get()) {
                        setStatus("The animal was not saved. Check the database and try again.",
                                ZamsTheme.ERROR);
                        JOptionPane.showMessageDialog(getDialogParent(),
                                "The animal could not be saved. No registration was completed.",
                                "Save Failed", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (returnToDashboard != null) {
                        returnToDashboard.refreshAfterAnimalAdded();
                    }
                    JOptionPane.showMessageDialog(getDialogParent(),
                            "Animal added successfully.",
                            "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showSaveFailure(e);
                } catch (ExecutionException e) {
                    showSaveFailure(e.getCause() == null ? e : e.getCause());
                } finally {
                    submissionInProgress = false;
                    setFormEnabled(true);
                    updateSaveEnabled();
                }
            }
        }.execute();
    }

    private LocalDate getSelectedLocalDate() {
        try {
            arrivalDateSpinner.commitEdit();
            Date selected = (Date) arrivalDateSpinner.getValue();
            return Instant.ofEpochMilli(selected.getTime())
                    .atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (java.text.ParseException | RuntimeException e) {
            return null;
        }
    }

    private void showSaveFailure(Throwable failure) {
        LOGGER.log(Level.SEVERE, "Unable to save animal registration.", failure);
        setStatus("The animal could not be saved. Check the database connection and try again.",
                ZamsTheme.ERROR);
        JOptionPane.showMessageDialog(getDialogParent(),
                "The animal could not be saved. Check the database connection and try again.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showValidationMessage(String message, JComponent field) {
        setStatus(message, ZamsTheme.ERROR);
        JOptionPane.showMessageDialog(getDialogParent(), message, "Check Animal Information",
                JOptionPane.WARNING_MESSAGE);
        field.requestFocusInWindow();
    }

    private java.awt.Component getDialogParent() {
        return returnToDashboard == null ? this : returnToDashboard;
    }

    private void clearForm() {
        if (submissionInProgress) {
            return;
        }
        animalNameField.setText("");
        if (animalTypeCombo.getItemCount() > 0) {
            animalTypeCombo.setSelectedIndex(0);
        }
        arrivalDateSpinner.setValue(new Date());
        detailsArea.setText("");
        if (typeLoadFailed) {
            setStatus("Animal types could not be loaded. Check the database connection.",
                    ZamsTheme.ERROR);
        } else if (typesLoaded && animalTypes.isEmpty()) {
            setStatus("No animal types are configured. Ask an administrator to add one.",
                    ZamsTheme.WARNING);
        } else if (typesLoaded) {
            setStatus("Form cleared. Select an existing animal type to continue.",
                    ZamsTheme.INFORMATION);
        }
        animalNameField.requestFocusInWindow();
    }

    private void setFormEnabled(boolean enabled) {
        animalNameField.setEnabled(enabled);
        animalTypeCombo.setEnabled(enabled && typesLoaded && !animalTypes.isEmpty());
        arrivalDateSpinner.setEnabled(enabled);
        detailsArea.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
        saveButton.setEnabled(enabled && typesLoaded && !animalTypes.isEmpty());
    }

    private void updateSaveEnabled() {
        if (saveButton != null) {
            saveButton.setEnabled(!submissionInProgress && typesLoaded && !animalTypes.isEmpty());
        }
    }

    private void setStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    private void returnToPreviousScreen() {
        if (submissionInProgress) {
            return;
        }
        if (embeddedMode && returnToDashboard != null) {
            returnToDashboard.showDashboardFromEmbeddedView();
            return;
        }
        dispose();
        if (returnToDashboard != null) {
            returnToDashboard.setVisible(true);
            returnToDashboard.toFront();
        } else {
            DashboardForm dashboard = userSession == null
                    ? new DashboardForm(currentUserId, currentUsername)
                    : new DashboardForm(userSession);
            dashboard.setVisible(true);
        }
    }

    private enum ButtonStyle {
        PRIMARY,
        SECONDARY,
        NEUTRAL
    }

    private static final class FormScrollContentPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(620, 420);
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

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new AddAnimalForm().setVisible(true);
            }
        });
    }
}
