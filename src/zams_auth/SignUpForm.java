package zams_auth;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import zams_model.UserDAO;
import zams_ui.ZamsTheme;

public class SignUpForm extends javax.swing.JFrame {
    private static final Logger LOGGER = Logger.getLogger(SignUpForm.class.getName());
    private final UserDAO userDAO = new UserDAO();
    private JPanel rootPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton createButton;
    private JLabel statusLabel;
    private boolean submissionInProgress;

    public SignUpForm() {
        initComponents();
        buildPage();
        setSize(new Dimension(520, 530));
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Create Staff Account");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(480, 480));
        rootPanel = new JPanel(new BorderLayout());
        setContentPane(rootPanel);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                openLogin();
            }
        });
    }

    private void buildPage() {
        rootPanel.setBackground(ZamsTheme.CANVAS);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setOpaque(false);
        rootPanel.add(page, BorderLayout.CENTER);

        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 7));
        heading.setOpaque(false);
        JLabel brand = new JLabel("ZAMSDB  |  ZOO MANAGEMENT SYSTEM");
        brand.setFont(ZamsTheme.LABEL);
        brand.setForeground(ZamsTheme.PRIMARY);
        JLabel title = new JLabel("Request a Staff Account");
        title.setFont(ZamsTheme.PAGE_TITLE);
        title.setForeground(ZamsTheme.TEXT_PRIMARY);
        JLabel description = new JLabel(
                "New accounts are reviewed by an administrator before sign-in.");
        description.setFont(ZamsTheme.BODY);
        description.setForeground(ZamsTheme.TEXT_SECONDARY);
        heading.add(brand);
        heading.add(title);
        heading.add(description);
        page.add(heading, BorderLayout.NORTH);

        JPanel card = new JPanel(new GridLayout(0, 1, 0, 9));
        card.setBackground(ZamsTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ZamsTheme.BORDER),
                BorderFactory.createEmptyBorder(22, 22, 20, 22)));

        card.add(label("Username"));
        usernameField = new JTextField();
        ZamsTheme.styleTextField(usernameField);
        card.add(usernameField);

        card.add(label("Password"));
        passwordField = new JPasswordField();
        ZamsTheme.styleTextField(passwordField);
        card.add(passwordField);

        card.add(label("Confirm password"));
        confirmPasswordField = new JPasswordField();
        ZamsTheme.styleTextField(confirmPasswordField);
        card.add(confirmPasswordField);

        statusLabel = new JLabel(" ", SwingConstants.LEFT);
        statusLabel.setFont(ZamsTheme.BODY);
        statusLabel.setForeground(ZamsTheme.ERROR);
        card.add(statusLabel);

        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.setOpaque(false);
        JButton backButton = ZamsTheme.secondaryButton("Back to Sign In");
        backButton.addActionListener(event -> openLogin());
        createButton = ZamsTheme.primaryButton("Submit for Approval");
        createButton.addActionListener(event -> submitRegistration());
        actions.add(backButton, BorderLayout.WEST);
        actions.add(createButton, BorderLayout.EAST);
        card.add(actions);
        page.add(card, BorderLayout.CENTER);
        getRootPane().setDefaultButton(createButton);
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ZamsTheme.LABEL);
        label.setForeground(ZamsTheme.TEXT_PRIMARY);
        return label;
    }

    private void submitRegistration() {
        if (submissionInProgress) {
            return;
        }
        final String username = usernameField.getText().trim();
        final char[] password = passwordField.getPassword();
        final char[] confirmation = confirmPasswordField.getPassword();

        if (!username.matches("^[a-zA-Z0-9_]{3,20}$")) {
            clearPasswords(password, confirmation);
            showStatus("Username must be 3-20 characters using letters, numbers, or underscore.");
            usernameField.requestFocusInWindow();
            return;
        }
        if (password.length < 6) {
            clearPasswords(password, confirmation);
            showStatus("Password must be at least 6 characters long.");
            passwordField.requestFocusInWindow();
            return;
        }
        if (!Arrays.equals(password, confirmation)) {
            clearPasswords(password, confirmation);
            showStatus("Passwords do not match.");
            confirmPasswordField.requestFocusInWindow();
            return;
        }

        submissionInProgress = true;
        createButton.setEnabled(false);
        createButton.setText("Submitting...");
        statusLabel.setText(" ");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                userDAO.registerStaff(username, password);
                return null;
            }

            @Override
            protected void done() {
                clearPasswords(password, confirmation);
                passwordField.setText("");
                confirmPasswordField.setText("");
                submissionInProgress = false;
                createButton.setEnabled(true);
                createButton.setText("Submit for Approval");
                try {
                    get();
                    JOptionPane.showMessageDialog(SignUpForm.this,
                            "Registration submitted. An administrator must approve your account before you can sign in.",
                            "Approval Required", JOptionPane.INFORMATION_MESSAGE);
                    openLogin();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showStatus("Registration was interrupted. Please try again.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    LOGGER.log(Level.SEVERE, "Unable to submit staff registration.", cause);
                    if (cause instanceof java.sql.SQLException
                            && ((java.sql.SQLException) cause).getErrorCode() == 1062) {
                        showStatus("That username is already in use.");
                    } else {
                        showStatus("Registration could not be completed. Check the database connection.");
                    }
                }
            }
        }.execute();
    }

    private void clearPasswords(char[] password, char[] confirmation) {
        Arrays.fill(password, '\0');
        Arrays.fill(confirmation, '\0');
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
    }

    private void openLogin() {
        new LoginForm().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new SignUpForm().setVisible(true));
    }
}
