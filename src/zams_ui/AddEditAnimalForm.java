package zams_ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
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

public class AddEditAnimalForm extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(AddEditAnimalForm.class.getName());
    private static final int NAME_MAX_LENGTH = 100;
    private static final int DETAILS_MAX_LENGTH = 45;

    private final int currentUserId;
    private final String currentUsername;
    private final UserSession userSession;
    private final int selectedAnimalId;
    private final DashboardForm returnToDashboard;
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalTypeDAO animalTypeDAO = new AnimalTypeDAO();
    private final List<AnimalType> animalTypes = new ArrayList<>();

    private JPanel rootPanel;
    private JComboBox<AnimalType> animalTypeCombo;
    private JTextField animalNameField;
    private JSpinner arrivalDateSpinner;
    private JTextArea detailsArea;
    private JButton saveButton;
    private JButton resetButton;
    private JButton cancelButton;
    private JLabel statusLabel;
    private Animal originalAnimal;
    private boolean formLoaded;
    private boolean submissionInProgress;

    public AddEditAnimalForm(UserSession session, int animalId, DashboardForm dashboard) {
        this(session, session == null ? 0 : session.getUserId(),
                session == null ? "Guest" : session.getUsername(), animalId, dashboard);
    }

    public AddEditAnimalForm(int userId, String username, int animalId,
            DashboardForm dashboard) {
        this(null, userId, username, animalId, dashboard);
    }

    private AddEditAnimalForm(UserSession session, int userId, String username, int animalId,
            DashboardForm dashboard) {
        userSession = session;
        currentUserId = userId;
        currentUsername = username != null && !username.trim().isEmpty()
                ? username.trim() : "User";
        selectedAnimalId = animalId;
        returnToDashboard = dashboard;

        initComponents();
        buildForm();
        setSize(new Dimension(780, 700));
        setLocationRelativeTo(dashboard);
        loadSelectedAnimal();
    }

    public AddEditAnimalForm(int userId, String username, Animal animal) {
        this(userId, username, animal == null ? 0 : animal.getId(), null);
    }

    public AddEditAnimalForm(int userId, String username) {
        this(userId, username, 0, null);
    }

    public AddEditAnimalForm(int userId) {
        this(userId, "");
    }

    public AddEditAnimalForm() {
        this(0, "Guest");
    }

    private void initComponents() {
        setTitle("Edit Animal");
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

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("ZAMS  |  ZOO MANAGEMENT SYSTEM");
        brand.setFont(ZamsTheme.LABEL);
        brand.setForeground(ZamsTheme.PRIMARY);
        JLabel title = new JLabel("Edit Animal");
        title.setFont(ZamsTheme.PAGE_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel description = new JLabel(
                "Update the selected animal. Status and history are managed separately.");
        description.setFont(ZamsTheme.BODY);
        description.setForeground(ZamsTheme.TEXT_SECONDARY);
        heading.add(brand);
        heading.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        heading.add(title);
        heading.add(Box.createVerticalStrut(ZamsTheme.SPACE_4));
        heading.add(description);
        page.add(heading, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(0, ZamsTheme.SPACE_16));
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());

        JPanel cardHeading = new JPanel();
        cardHeading.setOpaque(false);
        cardHeading.setLayout(new BoxLayout(cardHeading, BoxLayout.Y_AXIS));
        JLabel sectionTitle = new JLabel("Selected Animal");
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
        fields.add(createSectionHeading("Animal Information"));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        fields.add(createFieldGroup("Animal Name *", createNameField()));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_12));
        fields.add(createFieldGroup("Animal Type *", createAnimalTypeCombo()));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        fields.add(createSectionHeading("Arrival Information"));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
        fields.add(createFieldGroup("Arrival Date *", createArrivalDateSpinner()));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        fields.add(createSectionHeading("Additional Information"));
        fields.add(Box.createVerticalStrut(ZamsTheme.SPACE_8));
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
        statusLabel = new JLabel("Loading saved animal information...");
        statusLabel.setFont(ZamsTheme.BODY);
        statusLabel.setForeground(ZamsTheme.INFORMATION);
        footer.add(statusLabel, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, ZamsTheme.SPACE_8, 0));
        actions.setOpaque(false);
        cancelButton = createActionButton("Cancel / Back", ButtonStyle.NEUTRAL);
        resetButton = createActionButton("Reset Changes", ButtonStyle.SECONDARY);
        saveButton = createActionButton("Save Changes", ButtonStyle.PRIMARY);
        cancelButton.addActionListener(event -> returnToPreviousScreen());
        resetButton.addActionListener(event -> resetChanges());
        saveButton.addActionListener(event -> saveChanges());
        actions.add(cancelButton);
        actions.add(resetButton);
        actions.add(saveButton);
        footer.add(actions, BorderLayout.SOUTH);
        page.add(footer, BorderLayout.SOUTH);

        setFormEnabled(false);
        getRootPane().setDefaultButton(saveButton);
    }

    private JLabel createSectionHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ZamsTheme.SECTION_TITLE);
        label.setForeground(ZamsTheme.PRIMARY);
        return label;
    }

    private JTextField createNameField() {
        animalNameField = new JTextField();
        animalNameField.setColumns(28);
        animalNameField.setPreferredSize(new Dimension(300, 42));
        animalNameField.setToolTipText("Animal name (maximum 100 characters).");
        animalNameField.getAccessibleContext().setAccessibleName("Animal Name");
        ZamsTheme.styleTextField(animalNameField);
        return animalNameField;
    }

    private JComboBox<AnimalType> createAnimalTypeCombo() {
        animalTypeCombo = new JComboBox<AnimalType>();
        animalTypeCombo.setPreferredSize(new Dimension(300, 42));
        animalTypeCombo.setRenderer(animalTypeRenderer());
        animalTypeCombo.setToolTipText("Select an existing animal type.");
        animalTypeCombo.getAccessibleContext().setAccessibleName("Animal Type");
        ZamsTheme.styleCombo(animalTypeCombo);
        return animalTypeCombo;
    }

    private ListCellRenderer<? super AnimalType> animalTypeRenderer() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list,
                    Object value, int index, boolean selected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, cellHasFocus);
                label.setText(value instanceof AnimalType
                        ? ((AnimalType) value).getTypeName() : "-- Select animal type --");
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
        formatter.setAllowsInvalid(true);
        editor.getTextField().setColumns(14);
        editor.getTextField().setHorizontalAlignment(JTextField.LEFT);
        editor.getTextField().getAccessibleContext().setAccessibleName("Arrival Date");
        arrivalDateSpinner.setEditor(editor);
        arrivalDateSpinner.setPreferredSize(new Dimension(190, 42));
        arrivalDateSpinner.setToolTipText("Date in YYYY-MM-DD format.");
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
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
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

    private void loadSelectedAnimal() {
        if (selectedAnimalId <= 0) {
            showLoadFailure("No valid animal ID was provided.",
                    "The selected animal could not be identified.");
            return;
        }

        new SwingWorker<LoadResult, Void>() {
            @Override
            protected LoadResult doInBackground() throws Exception {
                Animal animal = animalDAO.getAnimalByIdOrThrow(selectedAnimalId);
                if (animal == null) {
                    return new LoadResult(null, new ArrayList<AnimalType>());
                }
                return new LoadResult(animal, animalTypeDAO.getAllAnimalTypesOrThrow());
            }

            @Override
            protected void done() {
                if (!isDisplayable()) {
                    return;
                }
                try {
                    LoadResult result = get();
                    if (result.animal == null) {
                        showLoadFailure("Animal record #" + selectedAnimalId
                                + " was not found or is no longer available.",
                                "The selected animal no longer exists. No changes were made.");
                        return;
                    }
                    if (result.types.isEmpty()) {
                        showLoadFailure("No animal types are available.",
                                "Animal types could not be loaded. Check the database and try again.");
                        return;
                    }
                    animalTypes.clear();
                    animalTypes.addAll(result.types);
                    originalAnimal = result.animal;
                    if (!populateOriginalValues()) {
                        return;
                    }
                    formLoaded = true;
                    setFormEnabled(true);
                    setStatus("Loaded animal record #" + selectedAnimalId
                            + ". Status and history will not be changed.",
                            ZamsTheme.SUCCESS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showLoadFailure("Animal information could not be loaded.",
                            "The animal record could not be loaded. Check the database connection.");
                    LOGGER.log(Level.SEVERE, "Interrupted while loading animal for edit.", e);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    showLoadFailure("Animal information could not be loaded.",
                            "The animal record could not be loaded. Check the database connection.");
                    LOGGER.log(Level.SEVERE, "Unable to load animal for edit.", cause);
                }
            }
        }.execute();
    }

    private boolean populateOriginalValues() {
        animalTypeCombo.setModel(new DefaultComboBoxModel<AnimalType>());
        animalTypeCombo.addItem(null);
        for (AnimalType animalType : animalTypes) {
            animalTypeCombo.addItem(animalType);
        }

        AnimalType matchingType = null;
        for (AnimalType animalType : animalTypes) {
            if (animalType.getId() == originalAnimal.getAnimalTypeId()) {
                matchingType = animalType;
                break;
            }
        }
        if (matchingType == null) {
            showLoadFailure("The saved animal type is unavailable.",
                    "The animal's existing type could not be found. No changes were made.");
            return false;
        }

        animalTypeCombo.setSelectedItem(matchingType);
        animalNameField.setText(originalAnimal.getName() == null ? "" : originalAnimal.getName());
        detailsArea.setText(originalAnimal.getDetails() == null ? "" : originalAnimal.getDetails());
        setArrivalDate(originalAnimal.getDateArrived());
        return true;
    }

    private void setArrivalDate(Date date) {
        if (date == null) {
            arrivalDateSpinner.setValue(new Date());
            arrivalDateEditor().getTextField().setText("");
        } else {
            arrivalDateSpinner.setValue(date);
        }
    }

    private JSpinner.DateEditor arrivalDateEditor() {
        return (JSpinner.DateEditor) arrivalDateSpinner.getEditor();
    }

    private void saveChanges() {
        if (!formLoaded || submissionInProgress) {
            return;
        }

        AnimalType selectedType = (AnimalType) animalTypeCombo.getSelectedItem();
        if (selectedType == null || selectedType.getId() <= 0) {
            showValidationMessage("Select an animal type.", animalTypeCombo);
            return;
        }

        final String name = animalNameField.getText().trim();
        if (name.isEmpty()) {
            showValidationMessage("Enter an animal name.", animalNameField);
            return;
        }
        if (name.length() > NAME_MAX_LENGTH) {
            showValidationMessage("Animal name must not exceed 100 characters.", animalNameField);
            return;
        }

        final LocalDate arrivalDate = getSelectedLocalDate();
        if (arrivalDate == null) {
            showValidationMessage("Enter a valid arrival date in YYYY-MM-DD format.",
                    arrivalDateSpinner);
            return;
        }

        final String details = detailsArea.getText().trim();
        if (details.length() > DETAILS_MAX_LENGTH) {
            showValidationMessage("Details must not exceed 45 characters.", detailsArea);
            return;
        }

        final int typeId = selectedType.getId();
        if (!hasUnsavedChanges()) {
            setStatus("There are no changes to save.", ZamsTheme.INFORMATION);
            return;
        }

        submissionInProgress = true;
        setFormEnabled(false);
        setStatus("Saving changes to animal #" + selectedAnimalId + "...",
                ZamsTheme.INFORMATION);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return animalDAO.updateAnimalRecord(userSession, selectedAnimalId, typeId, name,
                        java.sql.Date.valueOf(arrivalDate), details);
            }

            @Override
            protected void done() {
                try {
                    if (!get()) {
                        setStatus("The selected animal could not be updated.",
                                ZamsTheme.ERROR);
                        JOptionPane.showMessageDialog(AddEditAnimalForm.this,
                                "The selected animal could not be updated. It may have been removed.",
                                "Update Failed", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    updateOriginalSnapshot(typeId, name, arrivalDate, details);
                    if (returnToDashboard != null) {
                        returnToDashboard.refreshAfterAnimalUpdated();
                    }
                    setStatus("Animal #" + selectedAnimalId
                            + " updated. Status and history were not changed.",
                            ZamsTheme.SUCCESS);
                    JOptionPane.showMessageDialog(AddEditAnimalForm.this,
                            "Animal changes were saved successfully.",
                            "Update Complete", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showSaveFailure(e);
                } catch (ExecutionException e) {
                    showSaveFailure(e.getCause() == null ? e : e.getCause());
                } finally {
                    submissionInProgress = false;
                    setFormEnabled(true);
                }
            }
        }.execute();
    }

    private void updateOriginalSnapshot(int typeId, String name,
            LocalDate arrivalDate, String details) {
        originalAnimal.setAnimalTypeId(typeId);
        for (AnimalType type : animalTypes) {
            if (type.getId() == typeId) {
                originalAnimal.setAnimalTypeName(type.getTypeName());
                break;
            }
        }
        originalAnimal.setName(name);
        originalAnimal.setDateArrived(java.sql.Date.valueOf(arrivalDate));
        originalAnimal.setDetails(details.isEmpty() ? null : details);
    }

    private LocalDate getSelectedLocalDate() {
        String text = arrivalDateEditor().getTextField().getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            arrivalDateSpinner.commitEdit();
            Date selected = (Date) arrivalDateSpinner.getValue();
            return Instant.ofEpochMilli(selected.getTime())
                    .atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (java.text.ParseException | RuntimeException e) {
            return null;
        }
    }

    private boolean hasUnsavedChanges() {
        if (!formLoaded || originalAnimal == null) {
            return false;
        }
        AnimalType selectedType = (AnimalType) animalTypeCombo.getSelectedItem();
        int typeId = selectedType == null ? -1 : selectedType.getId();
        String name = animalNameField.getText().trim();
        String details = detailsArea.getText().trim();
        LocalDate currentDate = getSelectedLocalDate();
        String originalName = originalAnimal.getName() == null
                ? "" : originalAnimal.getName().trim();
        String originalDetails = originalAnimal.getDetails() == null
                ? "" : originalAnimal.getDetails().trim();
        LocalDate originalDate = originalAnimal.getDateArrived() == null
                ? null : toLocalDate(originalAnimal.getDateArrived());
        String dateText = arrivalDateEditor().getTextField().getText().trim();

        return typeId != originalAnimal.getAnimalTypeId()
                || !name.equals(originalName)
                || !details.equals(originalDetails)
                || !java.util.Objects.equals(currentDate, originalDate)
                || (currentDate == null && !dateText.isEmpty());
    }

    private LocalDate toLocalDate(Date date) {
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void resetChanges() {
        if (!formLoaded || submissionInProgress) {
            return;
        }
        if (!populateOriginalValues()) {
            return;
        }
        setStatus("Original values restored.", ZamsTheme.INFORMATION);
    }

    private void showLoadFailure(String status, String message) {
        setFormEnabled(false);
        formLoaded = false;
        setStatus(status, ZamsTheme.ERROR);
        JOptionPane.showMessageDialog(this, message, "Unable to Edit Animal",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showSaveFailure(Throwable failure) {
        LOGGER.log(Level.SEVERE, "Unable to update animal #" + selectedAnimalId + ".", failure);
        setStatus("The animal could not be updated. Check the database connection and try again.",
                ZamsTheme.ERROR);
        JOptionPane.showMessageDialog(this,
                "The animal could not be updated. Check the database connection and try again.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showValidationMessage(String message, JComponent field) {
        setStatus(message, ZamsTheme.ERROR);
        JOptionPane.showMessageDialog(this, message, "Check Animal Information",
                JOptionPane.WARNING_MESSAGE);
        field.requestFocusInWindow();
    }

    private void setFormEnabled(boolean enabled) {
        if (animalNameField != null) {
            animalNameField.setEnabled(enabled && formLoaded);
            animalTypeCombo.setEnabled(enabled && formLoaded && !animalTypes.isEmpty());
            arrivalDateSpinner.setEnabled(enabled && formLoaded);
            detailsArea.setEnabled(enabled && formLoaded);
            saveButton.setEnabled(enabled && formLoaded && !submissionInProgress);
            resetButton.setEnabled(enabled && formLoaded && !submissionInProgress);
            cancelButton.setEnabled(!submissionInProgress);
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
        if (hasUnsavedChanges()) {
            Object[] options = {"Discard Changes", "Keep Editing"};
            int choice = JOptionPane.showOptionDialog(this,
                    "Discard your unsaved changes?",
                    "Unsaved Changes", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.WARNING_MESSAGE, null, options, options[1]);
            if (choice != 0) {
                return;
            }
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

    private static final class LoadResult {
        private final Animal animal;
        private final List<AnimalType> types;

        private LoadResult(Animal animal, List<AnimalType> types) {
            this.animal = animal;
            this.types = types;
        }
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
                new AddEditAnimalForm().setVisible(true);
            }
        });
    }
}
