/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package zams_auth;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Dimension;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.JTextField;
import javax.swing.Painter;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.border.Border;
import zams_model.LoginResult;
import zams_model.User;
import zams_model.UserDAO;
import zams_ui.DashboardForm;
import zams_ui.ZamsTheme;

public class LoginForm extends JFrame {

    private static final Color BG_CARD = ZamsTheme.SURFACE;
    private static final Color ACCENT_SAGE = ZamsTheme.PRIMARY;
    private static final Color ACCENT_SAGE_HOVER = ZamsTheme.PRIMARY_HOVER;
    private static final Color ACCENT_SAGE_PRESSED = ZamsTheme.PRIMARY_HOVER;
    private static final Color BORDER_NEUTRAL = ZamsTheme.BORDER;
    private static final Color STATUS_ERROR = ZamsTheme.ERROR;

    private static final String SIGNUP_HTML_DEFAULT =
        "<html>Don't have an account? <font color='#4A6B82'><b>Sign up</b></font></html>";
    private static final String SIGNUP_HTML_HOVER =
        "<html>Don't have an account? <font color='#3B5669'><b><u>Sign up</u></b></font></html>";

    private final char defaultEchoChar;
    private boolean authenticationInProgress;

    public LoginForm() {
        initComponents();
        this.defaultEchoChar = passwordlogin.getEchoChar();
        applyModernStyling();
        pack();
        setMinimumSize(new Dimension(960, 640));
        setSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
    }

    private void applyModernStyling() {
        jPanel1.setBackground(ZamsTheme.CANVAS);
        brandPanel.setBackground(ZamsTheme.PRIMARY);
        jPanel2.setBackground(ZamsTheme.SURFACE);
        lblBrandMark.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));
        lblBrandMark.setForeground(Color.WHITE);
        lblBrandMark.setBackground(ZamsTheme.SECONDARY_ACCENT);
        lblBrandMark.setOpaque(true);
        lblBrandMark.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandName.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 21));
        lblBrandName.setForeground(Color.WHITE);
        lblBrandKicker.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 10));
        lblBrandKicker.setForeground(new Color(0xD5, 0xE2, 0xD6));
        lblBrandHeadline.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 27));
        lblBrandHeadline.setForeground(Color.WHITE);
        lblBrandDescription.setFont(ZamsTheme.BODY);
        lblBrandDescription.setForeground(new Color(0xE4, 0xEB, 0xE5));
        lblBrandFooter.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 10));
        lblBrandFooter.setForeground(new Color(0xD5, 0xE2, 0xD6));
        lblKicker.setText("SECURE ACCOUNT ACCESS");
        jLabel1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 26));
        jLabel1.setForeground(ZamsTheme.TEXT_PRIMARY);
        lblKicker.setFont(ZamsTheme.LABEL);
        lblKicker.setForeground(ZamsTheme.SECONDARY_ACCENT);
        lblSubtitle.setFont(ZamsTheme.BODY);
        lblSubtitle.setForeground(ZamsTheme.TEXT_SECONDARY);
        jLabel2.setFont(ZamsTheme.LABEL);
        jLabel2.setForeground(ZamsTheme.TEXT_PRIMARY);
        jLabel3.setFont(ZamsTheme.LABEL);
        jLabel3.setForeground(ZamsTheme.TEXT_PRIMARY);
        chkShowPassword.setFont(ZamsTheme.BODY);
        chkShowPassword.setForeground(ZamsTheme.TEXT_SECONDARY);
        ZamsTheme.styleTextField(usernamelogin);
        ZamsTheme.styleTextField(passwordlogin);

        jPanel2.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
            BorderFactory.createMatteBorder(5, 0, 0, 0, ACCENT_SAGE)
        ));

        styleTextField(usernamelogin, "TextField");
        styleTextField(passwordlogin, "PasswordField");

        chkShowPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chkShowPassword.setFocusPainted(false);

        Loginbtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Loginbtn.setFont(ZamsTheme.BUTTON);
        Loginbtn.setForeground(Color.WHITE);
        Loginbtn.setBackground(ACCENT_SAGE);
        Loginbtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        Loginbtn.setBorderPainted(false);
        Loginbtn.setContentAreaFilled(true);
        Loginbtn.setOpaque(true);

        if (isNimbusLookAndFeel()) {
            applyNimbusButtonOverrides();
        }

        Loginbtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                Loginbtn.setBackground(ACCENT_SAGE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Loginbtn.setBackground(ACCENT_SAGE);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                Loginbtn.setBackground(ACCENT_SAGE_PRESSED);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Loginbtn.setBackground(
                    Loginbtn.getBounds().contains(e.getPoint()) ? ACCENT_SAGE_HOVER : ACCENT_SAGE
                );
            }
        });

        forsignup.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forsignup.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                forsignup.setText(SIGNUP_HTML_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                forsignup.setText(SIGNUP_HTML_DEFAULT);
            }
        });

        java.awt.event.ActionListener submitOnEnter = e -> login();
        usernamelogin.addActionListener(submitOnEnter);
        passwordlogin.addActionListener(submitOnEnter);
        getRootPane().setDefaultButton(Loginbtn);
    }

    private boolean isNimbusLookAndFeel() {
        return UIManager.getLookAndFeel() != null
            && "Nimbus".equals(UIManager.getLookAndFeel().getName());
    }

    private void applyNimbusButtonOverrides() {
        Painter<JComponent> flatSagePainter = new Painter<JComponent>() {
            @Override
            public void paint(Graphics2D g, JComponent c, int width, int height) {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(c.getBackground());
                g.fillRoundRect(0, 0, width, height, 8, 8);
            }
        };

        UIDefaults btnDefaults = new UIDefaults();
        String[] states = {
            "Enabled", "Focused", "MouseOver", "Focused+MouseOver",
            "Pressed", "Focused+Pressed", "Default", "Default+Focused",
            "Default+MouseOver", "Default+Focused+MouseOver",
            "Default+Pressed", "Default+Focused+Pressed"
        };
        for (String state : states) {
            btnDefaults.put("Button[" + state + "].backgroundPainter", flatSagePainter);
        }
        Loginbtn.putClientProperty("Nimbus.Overrides", btnDefaults);
        Loginbtn.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.TRUE);
    }

    private void styleTextField(final JTextField field, String nimbusPrefix) {
        field.setBackground(BG_CARD);
        field.setCaretColor(new Color(0x24, 0x2B, 0x26));
        field.setBorder(createInputBorder(BORDER_NEUTRAL, 1, 10));

        if (isNimbusLookAndFeel()) {
            Painter<JComponent> whitePainter = new Painter<JComponent>() {
                @Override
                public void paint(Graphics2D g, JComponent c, int width, int height) {
                    g.setColor(c.getBackground());
                    g.fillRect(0, 0, width, height);
                }
            };
            UIDefaults fieldDefaults = new UIDefaults();
            fieldDefaults.put(nimbusPrefix + "[Enabled].backgroundPainter", whitePainter);
            fieldDefaults.put(nimbusPrefix + "[Focused].backgroundPainter", whitePainter);
            field.putClientProperty("Nimbus.Overrides", fieldDefaults);
            field.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.TRUE);
        }

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(createInputBorder(ACCENT_SAGE, 2, 9));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(createInputBorder(BORDER_NEUTRAL, 1, 10));
            }
        });
    }

    private Border createInputBorder(Color lineColor, int thickness, int horizontalPadding) {
        int verticalPadding = thickness == 2 ? 5 : 6;
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(lineColor, thickness),
            BorderFactory.createEmptyBorder(verticalPadding, horizontalPadding, verticalPadding, horizontalPadding)
        );
    }

    private void clearFeedback() {
        lblError.setText(" ");
        usernamelogin.setBorder(createInputBorder(
            usernamelogin.hasFocus() ? ACCENT_SAGE : BORDER_NEUTRAL,
            usernamelogin.hasFocus() ? 2 : 1,
            usernamelogin.hasFocus() ? 9 : 10
        ));
        passwordlogin.setBorder(createInputBorder(
            passwordlogin.hasFocus() ? ACCENT_SAGE : BORDER_NEUTRAL,
            passwordlogin.hasFocus() ? 2 : 1,
            passwordlogin.hasFocus() ? 9 : 10
        ));
    }

    private void showInlineError(String message, JTextField invalidField) {
        lblError.setText(message);
        if (invalidField != null) {
            invalidField.setBorder(createInputBorder(STATUS_ERROR, 2, 9));
            invalidField.requestFocusInWindow();
        }
    }

    private void login() {
        if (authenticationInProgress) {
            return;
        }

        clearFeedback();

        final String username = usernamelogin.getText().trim();
        final char[] password = passwordlogin.getPassword();

        if (username.isEmpty()) {
            java.util.Arrays.fill(password, '\0');
            showInlineError("Please enter your username.", usernamelogin);
            return;
        }
        if (password.length == 0) {
            java.util.Arrays.fill(password, '\0');
            showInlineError("Please enter your password.", passwordlogin);
            return;
        }

        setAuthenticationInProgress(true);
        new SwingWorker<LoginResult, Void>() {
            @Override
            protected LoginResult doInBackground() throws Exception {
                return authenticateLogin(username, password);
            }

            @Override
            protected void done() {
                try {
                    LoginResult result = get();
                    if (result.getStatus() == LoginResult.Status.AUTHENTICATED
                            && result.getUser() != null) {
                        try {
                            openDashboard(result.getUser());
                        } catch (RuntimeException e) {
                            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(
                                java.util.logging.Level.SEVERE,
                                "Unable to open the authenticated dashboard.",
                                e
                            );
                            showInlineError("Sign in succeeded, but the dashboard could not be opened.", null);
                        }
                    } else if (result.getStatus() == LoginResult.Status.PENDING_APPROVAL) {
                        showInlineError("Your registration is awaiting administrator approval.", null);
                    } else if (result.getStatus() == LoginResult.Status.REJECTED) {
                        showInlineError("This registration was not approved. Contact an administrator.", null);
                    } else if (result.getStatus() == LoginResult.Status.DISABLED) {
                        showInlineError("This account is disabled. Contact an administrator.", null);
                    } else {
                        passwordlogin.setText("");
                        showInlineError("Invalid username or password.", passwordlogin);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showInlineError("Sign in was interrupted. Please try again.", null);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof SQLException) {
                        showInlineError("Database connection failed. Check MySQL and try again.", null);
                    } else {
                        java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(
                            java.util.logging.Level.SEVERE,
                            "Unexpected error while signing in.",
                            cause
                        );
                        showInlineError("Sign in could not be completed. Please try again.", null);
                    }
                } finally {
                    java.util.Arrays.fill(password, '\0');
                    passwordlogin.setText("");
                    setAuthenticationInProgress(false);
                }
            }
        }.execute();
    }

    private void setAuthenticationInProgress(boolean inProgress) {
        authenticationInProgress = inProgress;
        usernamelogin.setEnabled(!inProgress);
        passwordlogin.setEnabled(!inProgress);
        chkShowPassword.setEnabled(!inProgress);
        forsignup.setEnabled(!inProgress);
        Loginbtn.setEnabled(!inProgress);
        Loginbtn.setText(inProgress ? "Signing in..." : "Sign In");
    }

    protected User authenticateUser(String username, String password) throws SQLException {
        UserDAO userDAO = new UserDAO();
        return userDAO.authenticateForLogin(username, password);
    }

    protected LoginResult authenticateLogin(String username, char[] password) throws SQLException {
        return new UserDAO().authenticateWithStatus(username, password);
    }

    protected void openDashboard(User user) {
        DashboardForm dashboard = new DashboardForm(user.getSession());
        dashboard.setVisible(true);
        dispose();
    }

    private void togglePasswordVisibility() {
        if (chkShowPassword.isSelected()) {
            passwordlogin.setEchoChar((char) 0);
        } else {
            passwordlogin.setEchoChar(defaultEchoChar);
        }
    }

    private void openSignUpForm() {
        SignUpForm signUpForm = new SignUpForm();
        signUpForm.setVisible(true);
        this.dispose();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        brandPanel = new javax.swing.JPanel();
        lblBrandMark = new javax.swing.JLabel();
        lblBrandName = new javax.swing.JLabel();
        lblBrandKicker = new javax.swing.JLabel();
        lblBrandHeadline = new javax.swing.JLabel();
        lblBrandDescription = new javax.swing.JLabel();
        lblBrandFooter = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblKicker = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        usernamelogin = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        passwordlogin = new javax.swing.JPasswordField();
        chkShowPassword = new javax.swing.JCheckBox();
        lblError = new javax.swing.JLabel();
        Loginbtn = new javax.swing.JButton();
        forsignup = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ZAMS - Sign In");
        setResizable(true);

        jPanel1.setBackground(new java.awt.Color(247, 246, 239));

        brandPanel.setBackground(new java.awt.Color(49, 92, 69));

        lblBrandMark.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblBrandMark.setForeground(new java.awt.Color(255, 255, 255));
        lblBrandMark.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrandMark.setText("Z");

        lblBrandName.setFont(new java.awt.Font("Segoe UI", 1, 21)); // NOI18N
        lblBrandName.setForeground(new java.awt.Color(255, 255, 255));
        lblBrandName.setText("ZAMS");

        lblBrandKicker.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblBrandKicker.setForeground(new java.awt.Color(213, 226, 214));
        lblBrandKicker.setText("ZOO ANIMAL MANAGEMENT");

        lblBrandHeadline.setFont(new java.awt.Font("Segoe UI", 1, 27)); // NOI18N
        lblBrandHeadline.setForeground(new java.awt.Color(255, 255, 255));
        lblBrandHeadline.setText("<html>Care for wildlife.<br>Clarity for your team.</html>");

        lblBrandDescription.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBrandDescription.setForeground(new java.awt.Color(228, 235, 229));
        lblBrandDescription.setText("<html>Keep animal records, daily care, and history in one thoughtful workspace.</html>");

        lblBrandFooter.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblBrandFooter.setForeground(new java.awt.Color(213, 226, 214));
        lblBrandFooter.setText("ANIMAL CARE  |  RECORDS  |  OPERATIONS");

        javax.swing.GroupLayout brandPanelLayout = new javax.swing.GroupLayout(brandPanel);
        brandPanel.setLayout(brandPanelLayout);
        brandPanelLayout.setHorizontalGroup(
            brandPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(brandPanelLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(brandPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBrandMark, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBrandName, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBrandKicker, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBrandHeadline, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBrandDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBrandFooter, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(42, 42, 42))
        );
        brandPanelLayout.setVerticalGroup(
            brandPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(brandPanelLayout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addComponent(lblBrandMark, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblBrandName, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblBrandKicker, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(58, 58, 58)
                .addComponent(lblBrandHeadline, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblBrandDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 0, Short.MAX_VALUE)
                .addComponent(lblBrandFooter, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        lblKicker.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblKicker.setForeground(new java.awt.Color(111, 143, 88));
        lblKicker.setText("SECURE ACCOUNT ACCESS");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(36, 43, 38));
        jLabel1.setText("Welcome back");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(95, 107, 98));
        lblSubtitle.setText("Sign in to continue to your management dashboard");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(36, 43, 38));
        jLabel2.setText("Username");

        usernamelogin.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        usernamelogin.setForeground(new java.awt.Color(36, 43, 38));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(36, 43, 38));
        jLabel3.setText("Password");

        passwordlogin.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        passwordlogin.setForeground(new java.awt.Color(36, 43, 38));

        chkShowPassword.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        chkShowPassword.setForeground(new java.awt.Color(95, 107, 98));
        chkShowPassword.setText("Show password");
        chkShowPassword.setOpaque(false);
        chkShowPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkShowPasswordActionPerformed(evt);
            }
        });

        lblError.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblError.setForeground(new java.awt.Color(184, 74, 74));
        lblError.setText(" ");

        Loginbtn.setBackground(new java.awt.Color(49, 92, 69));
        Loginbtn.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        Loginbtn.setForeground(new java.awt.Color(255, 255, 255));
        Loginbtn.setText("Sign In");
        Loginbtn.setFocusPainted(false);
        Loginbtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LoginbtnActionPerformed(evt);
            }
        });

        forsignup.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        forsignup.setForeground(new java.awt.Color(95, 107, 98));
        forsignup.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        forsignup.setText("<html>Don't have an account? <font color='#4A6B82'><b>Sign up</b></font></html>");
        forsignup.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                forsignupMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblKicker, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblSubtitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(usernamelogin, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(passwordlogin, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                    .addComponent(chkShowPassword)
                    .addComponent(lblError, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                    .addComponent(Loginbtn, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                    .addComponent(forsignup, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE))
                .addGap(42, 42, 42))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(lblKicker)
                .addGap(4, 4, 4)
                .addComponent(jLabel1)
                .addGap(4, 4, 4)
                .addComponent(lblSubtitle)
                .addGap(24, 24, 24)
                .addComponent(jLabel2)
                .addGap(6, 6, 6)
                .addComponent(usernamelogin, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addGap(6, 6, 6)
                .addComponent(passwordlogin, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(chkShowPassword)
                .addGap(10, 10, 10)
                .addComponent(lblError, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(Loginbtn, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(forsignup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createSequentialGroup()
                .addComponent(brandPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(brandPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void LoginbtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LoginbtnActionPerformed
        login();
    }//GEN-LAST:event_LoginbtnActionPerformed

    private void chkShowPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkShowPasswordActionPerformed
        togglePasswordVisibility();
    }//GEN-LAST:event_chkShowPasswordActionPerformed

    private void forsignupMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_forsignupMouseClicked
        if (!authenticationInProgress) {
            openSignUpForm();
        }
    }//GEN-LAST:event_forsignupMouseClicked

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
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    new LoginForm().setVisible(true);
                } catch (ClassNotFoundException e) {
                    JOptionPane.showMessageDialog(null,
                        "MySQL JDBC Driver not found!\n" +
                        "Please add mysql-connector-j to your Libraries.",
                        "Driver Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Loginbtn;
    private javax.swing.JPanel brandPanel;
    private javax.swing.JLabel lblBrandDescription;
    private javax.swing.JLabel lblBrandFooter;
    private javax.swing.JLabel lblBrandHeadline;
    private javax.swing.JLabel lblBrandKicker;
    private javax.swing.JLabel lblBrandMark;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JCheckBox chkShowPassword;
    private javax.swing.JLabel forsignup;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblError;
    private javax.swing.JLabel lblKicker;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JPasswordField passwordlogin;
    private javax.swing.JTextField usernamelogin;
    // End of variables declaration//GEN-END:variables
}
