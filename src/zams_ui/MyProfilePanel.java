package zams_ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import zams_model.UserProfile;
import zams_model.UserProfileDAO;
import zams_model.UserSession;

public final class MyProfilePanel extends JPanel {
    private final UserSession session;
    private final UserProfileDAO profileDAO = new UserProfileDAO();
    private final JLabel statusLabel = new JLabel("Loading profile...");
    private final JPanel content = new JPanel();
    private UserProfile loadedProfile;

    public MyProfilePanel(UserSession session) {
        if (session == null || !session.isActive()) {
            throw new IllegalArgumentException("An active authenticated session is required.");
        }
        this.session = session;
        buildInterface();
        refreshProfile();
    }

    private void buildInterface() {
        setLayout(new BorderLayout(0, 16));
        setBackground(ZamsTheme.CANVAS);

        JPanel heading = new JPanel(new BorderLayout(12, 6));
        heading.setOpaque(false);
        JLabel title = new JLabel("My Profile");
        title.setFont(ZamsTheme.PAGE_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel description = new JLabel("View and update your personal staff information.");
        description.setFont(ZamsTheme.BODY);
        description.setForeground(ZamsTheme.TEXT_SECONDARY);
        heading.add(title, BorderLayout.NORTH);
        heading.add(description, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);

        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        statusLabel.setFont(ZamsTheme.BODY);
        statusLabel.setForeground(ZamsTheme.TEXT_SECONDARY);
        javax.swing.JButton editButton = ZamsTheme.primaryButton("Edit Profile");
        editButton.setPreferredSize(new Dimension(140, 38));
        editButton.addActionListener(event -> openProfileEditor());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(editButton);
        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    public void refreshProfile() {
        statusLabel.setText("Loading profile...");
        new SwingWorker<UserProfile, Void>() {
            @Override
            protected UserProfile doInBackground() throws Exception {
                return profileDAO.getOwnProfile(session);
            }

            @Override
            protected void done() {
                try {
                    loadedProfile = get();
                    renderProfile(loadedProfile);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Profile loading was interrupted.");
                } catch (ExecutionException e) {
                    statusLabel.setText("Profile could not be loaded.");
                    content.removeAll();
                    content.add(createNoticeCard("Profile unavailable",
                            "Verify your account access and database connection, then refresh."));
                    content.revalidate();
                    content.repaint();
                }
            }
        }.execute();
    }

    private void renderProfile(UserProfile profile) {
        content.removeAll();
        if (profile == null) {
            profile = new UserProfile();
            profile.setUserId(session.getUserId());
            profile.setUsername(session.getUsername());
            profile.setRole(session.getRole());
            profile.setAccountStatus(zams_model.AccountStatus.APPROVED);
            statusLabel.setText("No profile has been created. Edit the fields to create it.");
        } else {
            statusLabel.setText(profile.isIncomplete()
                    ? "Profile incomplete"
                    : "Profile information is complete");
        }

        content.add(createHeader(profile));
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        content.add(createTwoColumnSection("Personal Information",
                new String[]{"First name", "Middle name", "Last name",
                    "Contact number", "Email address"},
                new String[]{
                    display(profile.getFirstName()),
                    display(profile.getMiddleName()),
                    display(profile.getLastName()),
                    display(profile.getContactNumber()),
                    display(profile.getEmail())
                }));
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        content.add(createTwoColumnSection("Employment Information",
                new String[]{"Position", "Department"},
                new String[]{
                    display(profile.getPosition()),
                    display(profile.getDepartment())
                }));
        content.add(Box.createVerticalStrut(ZamsTheme.SPACE_16));
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM d, yyyy");
        content.add(createTwoColumnSection("Account Information",
                new String[]{"Username", "Role", "Account status", "Created"},
                new String[]{
                    display(profile.getUsername()),
                    titleCase(profile.getRole() == null ? "—" : profile.getRole().name()),
                    titleCase(profile.getAccountStatus() == null
                            ? "—" : profile.getAccountStatus().name()),
                    profile.getAccountCreatedAt() == null
                            ? "—" : dateFormat.format(profile.getAccountCreatedAt())
                }));

        content.revalidate();
        content.repaint();
    }

    private JPanel createHeader(UserProfile profile) {
        JPanel card = new JPanel(new BorderLayout(18, 8));
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

        String fullName = profile.getFullName();
        if (fullName.isEmpty()) {
            fullName = "Name not provided";
        }
        JLabel avatar = new JLabel(initials(fullName), JLabel.CENTER);
        avatar.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 21));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(ZamsTheme.PRIMARY);
        avatar.setPreferredSize(new Dimension(72, 72));
        avatar.setBorder(BorderFactory.createLineBorder(ZamsTheme.PRIMARY_HOVER));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(fullName);
        name.setFont(ZamsTheme.SECTION_TITLE);
        name.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel account = new JLabel("@" + display(profile.getUsername())
                + "  •  " + titleCase(profile.getRole() == null ? "—" : profile.getRole().name())
                + "  •  " + titleCase(profile.getAccountStatus() == null
                        ? "—" : profile.getAccountStatus().name()));
        account.setFont(ZamsTheme.BODY);
        account.setForeground(ZamsTheme.TEXT_SECONDARY);
        identity.add(name);
        identity.add(Box.createVerticalStrut(6));
        identity.add(account);
        card.add(avatar, BorderLayout.WEST);
        card.add(identity, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTwoColumnSection(String title, String[] labels, String[] values) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ZamsTheme.SECTION_TITLE);
        titleLabel.setForeground(ZamsTheme.TEXT_PRIMARY);
        card.add(titleLabel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        for (int i = 0; i < labels.length; i++) {
            GridBagConstraints labelConstraints = new GridBagConstraints();
            labelConstraints.gridx = 0;
            labelConstraints.gridy = i;
            labelConstraints.weightx = 0.28;
            labelConstraints.fill = GridBagConstraints.HORIZONTAL;
            labelConstraints.insets = new Insets(4, 0, 4, 18);
            JLabel label = new JLabel(labels[i]);
            label.setFont(ZamsTheme.LABEL);
            label.setForeground(ZamsTheme.TEXT_SECONDARY);
            grid.add(label, labelConstraints);

            GridBagConstraints valueConstraints = new GridBagConstraints();
            valueConstraints.gridx = 1;
            valueConstraints.gridy = i;
            valueConstraints.weightx = 0.72;
            valueConstraints.fill = GridBagConstraints.HORIZONTAL;
            valueConstraints.insets = new Insets(4, 0, 4, 0);
            JLabel valueLabel = new JLabel(values[i]);
            valueLabel.setFont(ZamsTheme.BODY);
            valueLabel.setForeground(ZamsTheme.TEXT_PRIMARY);
            grid.add(valueLabel, valueConstraints);
        }
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel createNoticeCard(String title, String message) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(ZamsTheme.cardBorder());
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ZamsTheme.SECTION_TITLE);
        titleLabel.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(ZamsTheme.BODY);
        messageLabel.setForeground(ZamsTheme.TEXT_SECONDARY);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(messageLabel, BorderLayout.CENTER);
        return card;
    }

    private void openProfileEditor() {
        UserProfile profile = loadedProfile == null ? new UserProfile() : loadedProfile;
        JTextField firstName = new JTextField(profile.getFirstName(), 24);
        JTextField middleName = new JTextField(profile.getMiddleName(), 24);
        JTextField lastName = new JTextField(profile.getLastName(), 24);
        JTextField contactNumber = new JTextField(profile.getContactNumber(), 24);
        JTextField email = new JTextField(profile.getEmail(), 24);
        for (JTextField field : new JTextField[]{
                firstName, middleName, lastName, contactNumber, email}) {
            ZamsTheme.styleTextField(field);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        String[] labels = {"First name", "Middle name", "Last name",
            "Contact number", "Email address"};
        JTextField[] fields = {firstName, middleName, lastName, contactNumber, email};
        for (int i = 0; i < labels.length; i++) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = i;
            constraints.anchor = GridBagConstraints.WEST;
            constraints.insets = new Insets(5, 0, 5, 12);
            JLabel label = new JLabel(labels[i]);
            label.setFont(ZamsTheme.LABEL);
            form.add(label, constraints);
            constraints.gridx = 1;
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.insets = new Insets(5, 0, 5, 0);
            form.add(fields[i], constraints);
        }

        int choice = JOptionPane.showConfirmDialog(this, form,
                "Edit My Profile", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        final UserProfile updated = new UserProfile();
        updated.setFirstName(firstName.getText());
        updated.setMiddleName(middleName.getText());
        updated.setLastName(lastName.getText());
        updated.setContactNumber(contactNumber.getText());
        updated.setEmail(email.getText());

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                profileDAO.saveOwnPersonalProfile(session, updated);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MyProfilePanel.this,
                            "Your profile has been updated.",
                            "My Profile", JOptionPane.INFORMATION_MESSAGE);
                    refreshProfile();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Profile update was interrupted.");
                } catch (ExecutionException e) {
                    Throwable failure = e.getCause() == null ? e : e.getCause();
                    JOptionPane.showMessageDialog(MyProfilePanel.this,
                            failure.getMessage() == null
                                    ? "The profile could not be updated."
                                    : failure.getMessage(),
                            "Profile Validation", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private static String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parts.length && i < 2; i++) {
            if (!parts[i].isEmpty()) {
                result.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return result.length() == 0 ? "?" : result.toString();
    }

    private static String display(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value.trim();
    }

    private static String titleCase(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        String lower = value.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
