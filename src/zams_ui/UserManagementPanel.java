package zams_ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import zams_model.AccountRole;
import zams_model.AccountStatus;
import zams_model.User;
import zams_model.UserDAO;
import zams_model.UserSession;
import zams_model.UserProfile;
import zams_model.UserProfileDAO;

public final class UserManagementPanel extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(UserManagementPanel.class.getName());
    private static final String[] COLUMNS = {
        "ID", "Username", "Role", "Status", "Created", "Status changed by", "Status changed at", "Profile"
    };

    private final UserSession session;
    private final UserDAO userDAO = new UserDAO();
    private final UserProfileDAO profileDAO = new UserProfileDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnIndex == 0 ? Integer.class : String.class;
        }
    };
    private final JTable usersTable = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> roleFilter = new JComboBox<>(
            new String[]{"All roles", "Admin", "Staff"});
    private final JComboBox<String> statusFilter = new JComboBox<>(
            new String[]{"All statuses", "Active", "Inactive", "Pending", "Rejected"});
    private final JComboBox<String> profileFilter = new JComboBox<>(
            new String[]{"All profiles", "Missing", "Incomplete", "Complete"});
    private final JLabel summaryLabel = new JLabel("Loading accounts...");
    private final JButton createButton = new JButton("Create Account");
    private final JButton approveButton = new JButton("Approve");
    private final JButton rejectButton = new JButton("Reject");
    private final JButton roleButton = new JButton("Change Role");
    private final JButton renameButton = new JButton("Rename");
    private final JButton disableButton = new JButton("Disable");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton profileButton = new JButton("Profile");
    private boolean loading;
    private boolean actionRunning;

    public UserManagementPanel(UserSession session) {
        if (session == null || !session.isAdmin()) {
            throw new IllegalArgumentException("Administrator access is required.");
        }
        this.session = session;
        buildInterface();
        refreshUsers();
    }

    private void buildInterface() {
        setLayout(new BorderLayout(0, 16));
        setBackground(ZamsTheme.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(4, 2, 2, 2));

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildHeading(), BorderLayout.NORTH);
        content.add(buildTableCard(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildHeading() {
        JPanel heading = new JPanel(new BorderLayout(12, 12));
        heading.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(0, 1, 0, 5));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("User Accounts");
        title.setFont(ZamsTheme.SECTION_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel description = new JLabel(
                "Review registrations and manage administrator and staff access.");
        description.setFont(ZamsTheme.BODY);
        description.setForeground(ZamsTheme.TEXT_SECONDARY);
        titleBlock.add(title);
        titleBlock.add(description);
        heading.add(titleBlock, BorderLayout.NORTH);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        searchField.setToolTipText("Search by username, role, or status");
        ZamsTheme.styleTextField(searchField);
        ZamsTheme.styleCombo(roleFilter);
        ZamsTheme.styleCombo(statusFilter);
        ZamsTheme.styleCombo(profileFilter);
        filters.add(searchField);
        filters.add(roleFilter);
        filters.add(statusFilter);
        filters.add(profileFilter);
        filters.add(createButton);
        stylePrimaryButton(createButton);
        heading.add(filters, BorderLayout.CENTER);

        summaryLabel.setFont(ZamsTheme.BODY);
        summaryLabel.setForeground(ZamsTheme.TEXT_SECONDARY);
        heading.add(summaryLabel, BorderLayout.SOUTH);

        DocumentListener filterListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applyFilters();
            }
        };
        searchField.getDocument().addDocumentListener(filterListener);
        roleFilter.addActionListener(event -> applyFilters());
        statusFilter.addActionListener(event -> applyFilters());
        profileFilter.addActionListener(event -> applyFilters());
        createButton.addActionListener(event -> createAccount());
        return heading;
    }

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ZamsTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 14, 12, 14)));

        usersTable.setRowSorter(sorter);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersTable.setFillsViewportHeight(true);
        ZamsTheme.styleTable(usersTable);
        usersTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateActionAvailability();
            }
        });
        JScrollPane tableScroll = new JScrollPane(usersTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(ZamsTheme.BORDER));
        card.add(tableScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        for (JButton button : new JButton[]{
                approveButton, rejectButton, roleButton, renameButton, disableButton,
                profileButton, deleteButton}) {
            styleSecondaryButton(button);
            actions.add(button);
        }
        stylePrimaryButton(approveButton);
        styleDangerButton(deleteButton);
        approveButton.addActionListener(event -> updatePendingStatus(true));
        rejectButton.addActionListener(event -> updatePendingStatus(false));
        roleButton.addActionListener(event -> changeRole());
        renameButton.addActionListener(event -> renameUser());
        disableButton.addActionListener(event -> toggleDisabled());
        styleSecondaryButton(profileButton);
        profileButton.addActionListener(event -> manageSelectedProfile());
        deleteButton.addActionListener(event -> deleteUser());
        card.add(actions, BorderLayout.SOUTH);
        updateActionAvailability();
        return card;
    }

    public void refreshUsers() {
        if (loading || actionRunning) {
            return;
        }
        loading = true;
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        summaryLabel.setText("Loading accounts...");
        new SwingWorker<List<UserProfile>, Void>() {
            @Override
            protected List<UserProfile> doInBackground() throws Exception {
                return profileDAO.listProfiles(session);
            }

            @Override
            protected void done() {
                loading = false;
                setCursor(java.awt.Cursor.getDefaultCursor());
                try {
                    populateProfiles(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showFailure("Account loading was interrupted.", e);
                } catch (ExecutionException e) {
                    showFailure("Accounts could not be loaded. Verify administrator access and try again.",
                            e.getCause() == null ? e : e.getCause());
                }
            }
        }.execute();
    }

    private void populateProfiles(List<UserProfile> users) {
        tableModel.setRowCount(0);
        int pending = 0;
        int admins = 0;
        int staff = 0;
        int missing = 0;
        int incomplete = 0;
        int active = 0;
        int inactive = 0;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        for (UserProfile user : users) {
            if (user.getAccountStatus() == AccountStatus.PENDING) {
                pending++;
            }
            if (user.getRole() == AccountRole.ADMIN) {
                admins++;
            } else {
                staff++;
            }
            String profileStatus;
            if (user.getId() <= 0) {
                profileStatus = "Missing";
                missing++;
            } else if (user.isIncomplete()) {
                profileStatus = "Incomplete";
                incomplete++;
            } else {
                profileStatus = "Complete";
            }
            String accountStatus;
            if (user.getAccountStatus() == AccountStatus.PENDING) {
                accountStatus = "Pending";
            } else if (user.getAccountStatus() == AccountStatus.REJECTED) {
                accountStatus = "Rejected";
            } else if (user.getAccountStatus() == AccountStatus.APPROVED
                    && user.getActiveStatus() == 1) {
                accountStatus = "Active";
                active++;
            } else {
                accountStatus = "Inactive";
                inactive++;
            }
            Date createdAt = user.getAccountCreatedAt();
            tableModel.addRow(new Object[]{
                user.getUserId(),
                user.getUsername(),
                titleCase(user.getRole().name()),
                accountStatus,
                createdAt == null ? "—" : dateFormat.format(createdAt),
                user.getStatusChangedByUsername() == null
                        ? "—" : user.getStatusChangedByUsername(),
                user.getStatusChangedAt() == null
                        ? "—" : dateFormat.format(user.getStatusChangedAt()),
                profileStatus
            });
        }
        summaryLabel.setText(users.size() + " accounts  ·  " + admins + " admins  ·  "
                + staff + " staff  ·  " + pending + " pending  ·  " + missing
                + " missing profiles  ·  " + incomplete + " incomplete  ·  "
                + active + " active  ·  " + inactive + " inactive");
        applyFilters();
        updateActionAvailability();
    }

    private void applyFilters() {
        final String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        final String selectedRole = (String) roleFilter.getSelectedItem();
        final String selectedStatus = (String) statusFilter.getSelectedItem();
        final String selectedProfile = (String) profileFilter.getSelectedItem();
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String username = String.valueOf(entry.getValue(1)).toLowerCase(Locale.ROOT);
                String role = String.valueOf(entry.getValue(2));
                String status = String.valueOf(entry.getValue(3));
                String profile = String.valueOf(entry.getValue(7));
                boolean matchesSearch = query.isEmpty()
                        || username.contains(query)
                        || role.toLowerCase(Locale.ROOT).contains(query)
                        || status.toLowerCase(Locale.ROOT).contains(query)
                        || profile.toLowerCase(Locale.ROOT).contains(query);
                boolean matchesRole = selectedRole == null || selectedRole.startsWith("All")
                        || selectedRole.equalsIgnoreCase(role);
                boolean matchesStatus = selectedStatus == null || selectedStatus.startsWith("All")
                        || selectedStatus.equalsIgnoreCase(status);
                boolean matchesProfile = selectedProfile == null
                        || selectedProfile.startsWith("All")
                        || selectedProfile.equalsIgnoreCase(profile);
                return matchesSearch && matchesRole && matchesStatus && matchesProfile;
            }
        });
        updateActionAvailability();
    }

    private void updatePendingStatus(final boolean approve) {
        final int userId = selectedUserId();
        if (userId <= 0 || !confirm(approve
                ? "Approve this staff registration?"
                : "Reject this staff registration?")) {
            return;
        }
        runAdminAction(approve ? "Account approved." : "Account rejected.", new SqlAction() {
            @Override
            public void run() throws SQLException {
                if (approve) {
                    userDAO.approvePendingUser(session, userId);
                } else {
                    userDAO.rejectPendingUser(session, userId);
                }
            }
        });
    }

    private void changeRole() {
        final int userId = selectedUserId();
        if (userId <= 0) {
            return;
        }
        String[] options = {"Admin", "Staff"};
        String selected = (String) JOptionPane.showInputDialog(this,
                "Choose the account role:", "Change Role",
                JOptionPane.QUESTION_MESSAGE, null, options, selectedUserRole());
        if (selected == null) {
            return;
        }
        final AccountRole role = "Admin".equals(selected)
                ? AccountRole.ADMIN : AccountRole.STAFF;
        runAdminAction("Account role updated.", new SqlAction() {
            @Override
            public void run() throws SQLException {
                userDAO.changeUserRole(session, userId, role);
            }
        });
    }

    private void renameUser() {
        final int userId = selectedUserId();
        if (userId <= 0) {
            return;
        }
        String username = JOptionPane.showInputDialog(this,
                "Enter the new username:", selectedUsername());
        if (username == null) {
            return;
        }
        final String newUsername = username.trim();
        runAdminAction("Username updated.", new SqlAction() {
            @Override
            public void run() throws SQLException {
                userDAO.renameUser(session, userId, newUsername);
            }
        });
    }

    private void toggleDisabled() {
        final int userId = selectedUserId();
        if (userId <= 0) {
            return;
        }
        final boolean disable = "Active".equals(selectedStatus());
        if (!confirm(disable ? "Deactivate this account?" : "Reactivate this account?")) {
            return;
        }
        runAdminAction(disable ? "Account deactivated." : "Account reactivated.", new SqlAction() {
            @Override
            public void run() throws SQLException {
                userDAO.setUserDisabled(session, userId, disable);
            }
        });
    }

    private void deleteUser() {
        final int userId = selectedUserId();
        if (userId <= 0 || !confirm(
                "Permanently delete this account? Deletion is blocked if other records reference it.")) {
            return;
        }
        runAdminAction("Account deleted.", new SqlAction() {
            @Override
            public void run() throws SQLException {
                userDAO.deleteUser(session, userId);
            }
        });
    }

    private void manageSelectedProfile() {
        final int userId = selectedUserId();
        final String username = selectedUsername();
        if (userId <= 0) {
            return;
        }
        new SwingWorker<UserProfile, Void>() {
            @Override
            protected UserProfile doInBackground() throws Exception {
                return profileDAO.getProfile(session, userId);
            }

            @Override
            protected void done() {
                try {
                    showProfileEditor(username, userId, get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showFailure("Profile loading was interrupted.", e);
                } catch (ExecutionException e) {
                    showFailure("The profile could not be loaded.",
                            e.getCause() == null ? e : e.getCause());
                }
            }
        }.execute();
    }

    private void showProfileEditor(final String username, final int userId,
            UserProfile loaded) {
        final UserProfile profile = loaded == null ? new UserProfile() : loaded;
        final JTextField firstName = new JTextField(profile.getFirstName(), 24);
        final JTextField middleName = new JTextField(profile.getMiddleName(), 24);
        final JTextField lastName = new JTextField(profile.getLastName(), 24);
        final JTextField contactNumber = new JTextField(profile.getContactNumber(), 24);
        final JTextField email = new JTextField(profile.getEmail(), 24);
        final JTextField position = new JTextField(profile.getPosition(), 24);
        final JTextField department = new JTextField(profile.getDepartment(), 24);
        ZamsTheme.styleTextField(firstName);
        ZamsTheme.styleTextField(middleName);
        ZamsTheme.styleTextField(lastName);
        ZamsTheme.styleTextField(contactNumber);
        ZamsTheme.styleTextField(email);
        ZamsTheme.styleTextField(position);
        ZamsTheme.styleTextField(department);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Account"));
        panel.add(new JLabel(username));
        panel.add(new JLabel("First name"));
        panel.add(firstName);
        panel.add(new JLabel("Middle name"));
        panel.add(middleName);
        panel.add(new JLabel("Last name"));
        panel.add(lastName);
        panel.add(new JLabel("Contact number"));
        panel.add(contactNumber);
        panel.add(new JLabel("Email"));
        panel.add(email);
        panel.add(new JLabel("Position"));
        panel.add(position);
        panel.add(new JLabel("Department"));
        panel.add(department);

        int choice = JOptionPane.showConfirmDialog(this, panel,
                "Manage Profile", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        profile.setFirstName(firstName.getText());
        profile.setMiddleName(middleName.getText());
        profile.setLastName(lastName.getText());
        profile.setContactNumber(contactNumber.getText());
        profile.setEmail(email.getText());
        profile.setPosition(position.getText());
        profile.setDepartment(department.getText());

        if (!confirm("Save this profile information? Role and account status will not be changed.")) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                profileDAO.saveProfile(session, userId, profile);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(UserManagementPanel.this,
                            "Profile saved.", "User Profile",
                            JOptionPane.INFORMATION_MESSAGE);
                    refreshUsers();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showFailure("Profile saving was interrupted.", e);
                } catch (ExecutionException e) {
                    showFailure("The profile could not be saved.",
                            e.getCause() == null ? e : e.getCause());
                }
            }
        }.execute();
    }

    private void createAccount() {
        JTextField usernameField = new JTextField(18);
        JPasswordField passwordField = new JPasswordField(18);
        JPasswordField confirmPasswordField = new JPasswordField(18);
        JComboBox<String> roleChoice = new JComboBox<>(new String[]{"Staff", "Admin"});
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(new JLabel("Password"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm password"));
        panel.add(confirmPasswordField);
        panel.add(new JLabel("Role"));
        panel.add(roleChoice);

        int choice = JOptionPane.showConfirmDialog(this, panel,
                "Create Approved Account", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        char[] password = passwordField.getPassword();
        char[] confirmation = confirmPasswordField.getPassword();
        if (choice != JOptionPane.OK_OPTION) {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            return;
        }
        if (!Arrays.equals(password, confirmation)) {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final String username = usernameField.getText().trim();
        final AccountRole role = "Admin".equals(roleChoice.getSelectedItem())
                ? AccountRole.ADMIN : AccountRole.STAFF;
        runAdminAction("Account created and approved.", new SqlAction() {
            @Override
            public void run() throws SQLException {
                try {
                    userDAO.createManagedAccount(session, username, password, role);
                } finally {
                    Arrays.fill(password, '\0');
                    Arrays.fill(confirmation, '\0');
                }
            }
        });
    }

    private void runAdminAction(final String successMessage, final SqlAction action) {
        if (actionRunning) {
            return;
        }
        actionRunning = true;
        setActionButtonsEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                action.run();
                return null;
            }

            @Override
            protected void done() {
                actionRunning = false;
                try {
                    get();
                    JOptionPane.showMessageDialog(UserManagementPanel.this, successMessage,
                            "User Management", JOptionPane.INFORMATION_MESSAGE);
                    refreshUsers();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showFailure("The account action was interrupted.", e);
                } catch (ExecutionException e) {
                    showFailure("The account action could not be completed.",
                            e.getCause() == null ? e : e.getCause());
                } finally {
                    setActionButtonsEnabled(true);
                    updateActionAvailability();
                }
            }
        }.execute();
    }

    private void setActionButtonsEnabled(boolean enabled) {
        createButton.setEnabled(enabled);
        approveButton.setEnabled(enabled);
        rejectButton.setEnabled(enabled);
        roleButton.setEnabled(enabled);
        renameButton.setEnabled(enabled);
        disableButton.setEnabled(enabled);
        profileButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    private void updateActionAvailability() {
        int userId = selectedUserId();
        String status = selectedStatus();
        boolean selected = userId > 0;
        boolean ownAccount = selected && session.getUserId() == userId;
        boolean pending = "Pending".equals(status);
        boolean active = "Active".equals(status);
        boolean inactive = "Inactive".equals(status);
        approveButton.setEnabled(!actionRunning && selected && pending);
        rejectButton.setEnabled(!actionRunning && selected && pending);
        roleButton.setEnabled(!actionRunning && selected && active && !ownAccount);
        renameButton.setEnabled(!actionRunning && selected && !ownAccount);
        disableButton.setEnabled(!actionRunning && selected && (active || inactive) && !ownAccount);
        disableButton.setText(inactive ? "Reactivate" : "Deactivate");
        disableButton.setToolTipText(inactive
                ? "Reactivate this staff or account"
                : "Deactivate this staff or account");
        profileButton.setEnabled(!actionRunning && selected);
        deleteButton.setEnabled(!actionRunning && selected && !ownAccount);
        createButton.setEnabled(!actionRunning);
    }

    private int selectedUserId() {
        int viewRow = usersTable.getSelectedRow();
        if (viewRow < 0) {
            return 0;
        }
        int modelRow = usersTable.convertRowIndexToModel(viewRow);
        return ((Number) tableModel.getValueAt(modelRow, 0)).intValue();
    }

    private String selectedUsername() {
        int row = selectedModelRow();
        return row < 0 ? "" : String.valueOf(tableModel.getValueAt(row, 1));
    }

    private String selectedUserRole() {
        int row = selectedModelRow();
        return row < 0 ? "Staff" : String.valueOf(tableModel.getValueAt(row, 2));
    }

    private String selectedStatus() {
        int row = selectedModelRow();
        return row < 0 ? "" : String.valueOf(tableModel.getValueAt(row, 3));
    }

    private int selectedModelRow() {
        int viewRow = usersTable.getSelectedRow();
        return viewRow < 0 ? -1 : usersTable.convertRowIndexToModel(viewRow);
    }

    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm Account Action",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void showFailure(String message, Throwable failure) {
        LOGGER.log(Level.SEVERE, message, failure);
        Throwable cause = failure;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String displayMessage = message;
        if (cause instanceof IllegalArgumentException) {
            displayMessage = cause.getMessage();
        } else if (cause instanceof SQLException && ((SQLException) cause).getErrorCode() == 1062) {
            displayMessage = "That username is already in use.";
        }
        JOptionPane.showMessageDialog(this, displayMessage, "User Management Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void stylePrimaryButton(JButton button) {
        button.setBackground(ZamsTheme.PRIMARY);
        button.setForeground(ZamsTheme.SURFACE);
        button.setFont(ZamsTheme.BUTTON);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void styleSecondaryButton(JButton button) {
        button.setBackground(ZamsTheme.SURFACE);
        button.setForeground(ZamsTheme.TEXT_PRIMARY);
        button.setFont(ZamsTheme.BUTTON);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ZamsTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void styleDangerButton(JButton button) {
        button.setBackground(new java.awt.Color(0xFD, 0xF2, 0xF2));
        button.setForeground(ZamsTheme.ERROR);
    }

    private String titleCase(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private interface SqlAction {
        void run() throws SQLException;
    }
}
