# Stage 1: `LoginForm` Inspection and UI/UX Redesign Blueprint

- **Project**: ZAMSDB (`ZAMS` — Zoo Animal Management System)
- **Target Form**: `src/zams_auth/LoginForm.java` & `src/zams_auth/LoginForm.form`
- **Technology Stack**: Java 8, Java Swing (`JFrame`), NetBeans 8.2 GUI Builder (`GroupLayout`), Nimbus Look & Feel
- **Design Direction**: Soft-light visual style (warm white surfaces, soft sage green primary accents, muted slate-blue secondary accents, comfortable spacing, clear hierarchy, minimal clutter)
- **Status**: Planning Only — awaiting approval before modifying any `.java` or `.form` files

---

## 1. Existing UI Inspection

### 1.1 Files Inspected
- `src/zams_auth/LoginForm.java` (245 lines)
- `src/zams_auth/LoginForm.form` (178 lines)
- `src/zams_model/UserDAO.java`
- `src/zams_model/User.java`
- `src/zams_model/PasswordUtil.java`
- `src/zams_model/DbConnection.java`
- Verified across `src/` that **no shared theme, palette, or styling helper classes** currently exist; all colors, fonts, and borders are defined inline inside each form's `initComponents()`.

### 1.2 Window Dimensions & Layout
- **Close Operation**: `JFrame.EXIT_ON_CLOSE` (`defaultCloseOperation = 3`)
- **Form Size Policy**: `.form` specifies `formSizePolicy = 1` (`pack()`) with `generateCenter = true`.
- **Constructor Override**: `LoginForm()` calls `initComponents()` (which calls `pack()`), then explicitly overrides the size with `setSize(400, 400)` and `setLocationRelativeTo(null)`, leaving unused vertical space below the form controls.
- **Resizable**: Defaults to `true`, allowing the fixed `GroupLayout` content to stretch awkwardly or leave uneven margins.
- **Layout Manager**: NetBeans `GroupLayout` (`LayoutCodeTarget = 1`).

### 1.3 Component Hierarchy
```text
LoginForm (JFrame, 400x400, title: "ZAMS - Login")
└── jPanel1 (JPanel, bg: #00CC00)
    ├── jPanel2 (JPanel, bg: #00FF00)
    │   └── jLabel1 (JLabel, text: "ZOO SYSTEM", Tahoma Bold Italic 24pt)
    ├── jLabel2 (JLabel, text: "USER", default font)
    ├── usernamelogin (JTextField, width: 105px)
    ├── jLabel3 (JLabel, text: "PASSWORD", default font)
    ├── passwordlogin (JPasswordField, width: 105px)
    ├── Loginbtn (JButton, text: "login")
    └── forsignup (JLabel, text: "noacc?signup")
```

### 1.4 Existing Login Workflow, Validation & Navigation
1. **Triggers**: Clicking `Loginbtn` (`MouseClicked` -> `LoginbtnMouseClicked`) or pressing `Enter` inside `passwordlogin` (`ActionListener` added in constructor) invokes `login()`.
2. **Input Extraction**: Trims `usernamelogin.getText()` and reads `new String(passwordlogin.getPassword())`.
3. **Validation**: If `username.isEmpty()` or `password.isEmpty()`, displays `JOptionPane.showMessageDialog(this, "Please enter username and password")` and returns.
4. **Authentication**: Calls `new UserDAO().authenticate(username, password)`:
   - Connects via `DbConnection.getConnection()`.
   - Queries `users` by `username` and verifies via `PasswordUtil.verifyPassword(password, storedPassword)` (supports PBKDF2-HMAC-SHA256 and legacy plaintext with auto-rehash on match).
   - Populates and returns a `User` object (`id`, `firstname`, `lastname`, `middlename`, `mobilenumber`, `address`, `age`, `username`).
5. **Post-Login Navigation**:
   - **Success**: Shows `JOptionPane.showMessageDialog(this, "Login successful! Welcome " + user.getFirstName())`, opens `new DashboardForm(user.getId(), user.getFirstName())`, and disposes `LoginForm`.
   - **Failure**: Shows `JOptionPane.showMessageDialog(this, "Invalid username or password")` and clears `passwordlogin`.
6. **Sign-Up Navigation**: Clicking `forsignup` (`MouseClicked` -> `forsignupMouseClicked`) calls `openSignUpForm()`, opening `new SignUpForm()` and disposing `LoginForm`.
7. **Startup Driver Check (`main`)**: Applies the `Nimbus` Look & Feel and checks `Class.forName("com.mysql.cj.jdbc.Driver")` before showing `LoginForm` (note: the catch message still references `mysql-connector-j-8.2.0.jar`, whereas `dist/lib/` bundles `mysql-connector-j-9.7.0.jar`).

---

## 2. Current Visual & UX Problems

| Area | Current Issue | Impact |
| :--- | :--- | :--- |
| **Color & Contrast** | Saturated neon greens (`#00CC00` body, `#00FF00` header) with black text | Harsh visual fatigue; dated, aggressive look |
| **Layout & Margins** | Top `ContainerGap` above `jPanel2` creates a disconnected green strip; `setSize(400, 400)` leaves empty space at the bottom | Unbalanced proportions and accidental gaps |
| **Input Sizing** | `usernamelogin` and `passwordlogin` are only `105px` wide at default ~24px height | Cramped typing area; disproportionate to a `400px` window |
| **Typography & Copy** | `Tahoma` Bold Italic 24pt header `"ZOO SYSTEM"`, raw uppercase labels `"USER"` / `"PASSWORD"`, lowercase `"login"`, informal `"noacc?signup"` | Inconsistent hierarchy and unpolished copy |
| **Affordance & Accessibility** | `Loginbtn` uses `MouseClicked` instead of `ActionPerformed` (doesn't activate on keyboard Space/Enter when button is focused); `forsignup` has no hand cursor or link styling; no show/hide password option | Poor keyboard accessibility and unclear interactive elements |
| **Error Feedback** | Blocking `JOptionPane` popups for simple empty-field/invalid-credential feedback; DB connection error triggers `DbConnection` modal followed by `"Invalid username or password"` modal | Interruptive flow and duplicate dialogs on DB outage |

---

## 3. Proposed Redesigned Layout

The redesigned `LoginForm` uses a **centered card on a warm-light canvas** (`460 x 540` px). It eliminates clutter while giving clear structure to branding, form inputs, primary action, and secondary sign-up navigation.

```text
+------------------------------------------------------+
|  Outer Canvas (#F5F6F4, 28px padding)                |
|  +------------------------------------------------+  |
|  |============ 4px Sage Top Accent (#6B8E6B) =====|  |
|  |                                                |  |
|  |   ZOO ANIMAL MANAGEMENT SYSTEM (10.5pt Sage)   |  |
|  |   Welcome back                                 |  |
|  |   Sign in to access ZAMS                       |  |
|  |                                                |  |
|  |   Username                                     |  |
|  |   +----------------------------------------+   |  |
|  |   |                                        |   |  |
|  |   +----------------------------------------+   |  |
|  |                                                |  |
|  |   Password                                     |  |
|  |   +----------------------------------------+   |  |
|  |   |                                        |   |  |
|  |   +----------------------------------------+   |  |
|  |   [ ] Show password                            |  |
|  |                                                |  |
|  |   (Inline validation/feedback area, 18px)      |  |
|  |                                                |  |
|  |   +----------------------------------------+   |  |
|  |   |                Sign In                 |   |  |
|  |   +----------------------------------------+   |  |
|  |                                                |  |
|  |         Don't have an account? Sign up         |  |
|  |                                                |  |
|  +------------------------------------------------+  |
+------------------------------------------------------+
```

### Key UX Improvements
- **Clear Identity**: Retains ZAMS branding with a concise kicker (`ZOO ANIMAL MANAGEMENT SYSTEM`), welcoming heading (`Welcome back` or `Sign in to ZAMS`), and calm subtitle (`Enter your staff credentials to continue`).
- **Comfortable Vertical Form**: Stacks labels directly above full-width (`332px`) inputs rather than squeezing narrow `105px` fields beside labels.
- **Show/Hide Password**: Clean `Show password` checkbox (`JCheckBox`) directly below `passwordlogin`, toggling `echoChar` cleanly without needing custom embedded-button painting inside the text field.
- **Inline Validation & Error Feedback**: Reserves a compact `18px` inline error label above the `Sign In` button for immediate non-blocking feedback on empty fields or invalid credentials, while keeping `DbConnection` error handling intact and avoiding duplicate modals. *(Optionally, the login-success popup can be preserved or kept brief—see Section 7.)*
- **Accessible Interactive Controls**: Uses `ActionPerformed` on `Loginbtn` (supporting mouse click, Space, and `rootPane.setDefaultButton(Loginbtn)` for Enter anywhere in the form) and adds `Cursor.HAND_CURSOR` + hover feedback on both `Loginbtn` and `forsignup`.

---

## 4. Soft-Light Color Palette

| Role | Token Name | HEX | RGB | Usage |
| :--- | :--- | :--- | :--- | :--- |
| **Window Canvas** | `BG_CANVAS` | `#F5F6F4` | `(245, 246, 244)` | `jPanel1` outer background |
| **Card Surface** | `BG_CARD` | `#FFFFFF` | `(255, 255, 255)` | `jPanel2` central card & input backgrounds |
| **Soft Surface** | `BG_SUBTLE` | `#EBF1EA` | `(235, 241, 234)` | Optional subtle sage tint / header pill |
| **Primary Accent (Sage)** | `ACCENT_SAGE` | `#6B8E6B` | `(107, 142, 107)` | `Loginbtn` fill, card top accent bar, input focus border |
| **Primary Hover** | `ACCENT_SAGE_HOVER` | `#5A7A5A` | `(90, 122, 90)` | `Loginbtn` hover state & kicker text |
| **Primary Pressed** | `ACCENT_SAGE_PRESSED` | `#4E6B4E` | `(78, 107, 78)` | `Loginbtn` pressed state |
| **Secondary Accent (Muted Blue)** | `ACCENT_BLUE` | `#4A6B82` | `(74, 107, 130)` | `"Sign up"` link text |
| **Secondary Hover** | `ACCENT_BLUE_HOVER` | `#3B5669` | `(59, 86, 105)` | `"Sign up"` link hover state |
| **Text Primary** | `TEXT_PRIMARY` | `#242B26` | `(36, 43, 38)` | Heading, field labels, input text |
| **Text Secondary** | `TEXT_SECONDARY` | `#5F6B62` | `(95, 107, 98)` | Subtitle, checkbox, helper text |
| **Border Default** | `BORDER_NEUTRAL` | `#DCE2DC` | `(220, 226, 220)` | Card hairline border, default input border |
| **Error Text / Border** | `STATUS_ERROR` | `#B84A4A` | `(184, 74, 74)` | Inline error label & invalid field border |

---

## 5. Typography Specifications

All fonts use `Segoe UI` (native on Windows Java 8; cleanly maps or falls back to `SansSerif` on non-Windows systems).

| Element | Component | Font Family | Style | Size | Color |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Brand Kicker** | `lblKicker` (`JLabel`) | `Segoe UI` | Bold | `10.5pt` (`11pt` in GUI Builder) | `#5A7A5A` |
| **Main Title** | `jLabel1` (`JLabel`) | `Segoe UI` | Bold | `22pt` | `#242B26` |
| **Subtitle** | `lblSubtitle` (`JLabel`) | `Segoe UI` | Plain | `13pt` | `#5F6B62` |
| **Field Labels** | `jLabel2`, `jLabel3` (`JLabel`) | `Segoe UI` | Bold | `12pt` | `#242B26` |
| **Inputs** | `usernamelogin`, `passwordlogin` | `Segoe UI` | Plain | `13pt` | `#242B26` |
| **Show Password** | `chkShowPassword` (`JCheckBox`) | `Segoe UI` | Plain | `11.5pt` (`12pt`) | `#5F6B62` |
| **Error Message** | `lblError` (`JLabel`) | `Segoe UI` | Plain | `11.5pt` (`12pt`) | `#B84A4A` |
| **Login Button** | `Loginbtn` (`JButton`) | `Segoe UI` | Bold | `13pt` | `#FFFFFF` |
| **Sign-Up Link** | `forsignup` (`JLabel`) | `Segoe UI` | Plain + Bold link | `12pt` | `#5F6B62` / `#4A6B82` |

---

## 6. Component Specifications

### 6.1 Frame & Containers
- **`LoginForm` (`JFrame`)**:
  - Size: `460 x 540` px (packed cleanly via `.form` `GroupLayout` without a mismatched `setSize` override)
  - Title: `"ZAMS - Sign In"`
  - `resizable`: `false`
  - `locationRelativeTo`: `null` (centered)
- **`jPanel1` (Outer Canvas `JPanel`)**:
  - Background: `#F5F6F4`
  - Padding around `jPanel2`: `28px` left/right, `28px` top/bottom
- **`jPanel2` (Login Card `JPanel`)**:
  - Size: `404 x 484` px
  - Background: `#FFFFFF`
  - Border: Outer `1px` line `#DCE2DC` + Inner `4px` top matte border `#6B8E6B` (`BorderFactory.createCompoundBorder(...)`)
  - Inner Horizontal Padding: `36px` left and `36px` right (content width = `332px`)

### 6.2 Header & Branding Components
- **`lblKicker` (`JLabel`)**: `"ZOO ANIMAL MANAGEMENT SYSTEM"`, aligned left inside the `332px` column, `28px` below top card edge.
- **`jLabel1` (`JLabel`)**: `"Sign in to ZAMS"`, `4px` below `lblKicker`.
- **`lblSubtitle` (`JLabel`)**: `"Enter your credentials to access the dashboard"`, `4px` below `jLabel1`.

### 6.3 Form Inputs & Controls
- **`jLabel2` (`JLabel`)**: `"Username"`, `24px` below `lblSubtitle`.
- **`usernamelogin` (`JTextField`)**:
  - Dimensions: `332 x 38` px (`preferredSize` & `minimumSize`)
  - Spacing: `6px` below `jLabel2`
  - Background: `#FFFFFF`, Caret color: `#242B26`
  - Border: `CompoundBorder(LineBorder(#DCE2DC, 1), EmptyBorder(6, 10, 6, 10))`
  - Focus state: Outer border changes to `#6B8E6B` (`1.5px` or `2px` via `FocusListener`, adjusting inner padding by 1px so text does not shift)
- **`jLabel3` (`JLabel`)**: `"Password"`, `16px` below `usernamelogin`.
- **`passwordlogin` (`JPasswordField`)**:
  - Dimensions: `332 x 38` px
  - Spacing: `6px` below `jLabel3`
  - Same background, border, padding, and focus styling as `usernamelogin`
- **`chkShowPassword` (`JCheckBox`)**:
  - Text: `"Show password"`
  - Spacing: `8px` below `passwordlogin`, left-aligned (or right-aligned) within `332px`
  - Background: transparent (`setOpaque(false)`), Cursor: `HAND_CURSOR`
  - Behavior: Captures `defaultEchoChar = passwordlogin.getEchoChar()` at initialization; toggles `passwordlogin.setEchoChar((char) 0)` when selected and restores `defaultEchoChar` when deselected.
- **`lblError` (`JLabel`)**:
  - Dimensions: `332 x 18` px (always occupies layout height so the card never jumps when an error appears)
  - Initial text: `" "` (single space or empty with fixed height)
  - Spacing: `10px` below `chkShowPassword`
- **`Loginbtn` (`JButton`)**:
  - Text: `"Sign In"`
  - Dimensions: `332 x 42` px
  - Spacing: `10px` below `lblError`
  - Background: `#6B8E6B`, Foreground: `#FFFFFF`
  - Border: `EmptyBorder(8, 16, 8, 16)` (no thick bevel/outline), `focusPainted = false`, `Cursor.HAND_CURSOR`
  - Hover / Pressed: `#5A7A5A` on mouse enter, `#4E6B4E` on press
- **`forsignup` (`JLabel`)**:
  - Text: `"<html>Don't have an account? <font color='#4A6B82'><b>Sign up</b></font></html>"`
  - Alignment: Centered horizontally (`332px` span), `18px` below `Loginbtn`, `28px` above bottom card edge
  - Cursor: `HAND_CURSOR`; hover updates underline or `#3B5669`

---

## 7. Authentication Functionality That Must Be Preserved

1. **Variable Names & Event Flow**:
   - Keep `usernamelogin`, `passwordlogin`, `Loginbtn`, and `forsignup` variable names intact so existing handlers remain clean and recognizable.
2. **Validation & Feedback**:
   - Empty `username` or empty `password` must block authentication, inform the user clearly, and focus the first empty field.
   - Invalid credentials must clear `passwordlogin`, keep `username` populated, and restore focus to `passwordlogin` (or `usernamelogin` if appropriate).
3. **Authentication Service Integration**:
   - Continue calling `new UserDAO().authenticate(username, password)` — preserving PBKDF2 password verification, legacy plaintext migration, and `User` object creation.
   - Handle `DbConnection` failures gracefully without showing a misleading `"Invalid username or password"` error when the database is unreachable (note: a lightweight `DbConnection.canConnect()` or distinguishing connection failure vs bad credentials can prevent double-popups while keeping `DbConnection` unchanged or backward-compatible).
4. **Navigation**:
   - On successful login: open `new DashboardForm(user.getId(), user.getFirstName()).setVisible(true);` and `dispose()` `LoginForm`. *(Recommendation: retain or optionally remove the blocking `"Login successful!"` popup depending on user preference—keeping the welcome message in `DashboardForm` `"Welcome, <firstName>!"` makes login feel snappier, or the popup can be preserved if required for classroom/project demos.)*
   - On clicking `forsignup`: open `new SignUpForm().setVisible(true);` and `dispose()` `LoginForm`.
5. **Keyboard Shortcuts**:
   - Pressing `Enter` in `usernamelogin` or `passwordlogin` (via `getRootPane().setDefaultButton(Loginbtn)`) triggers `login()`.
6. **JDBC Driver Check**:
   - Preserve the `Class.forName("com.mysql.cj.jdbc.Driver")` check in `main()` (updating the outdated `"mysql-connector-j-8.2.0.jar"` text to `"mysql-connector-j"` to match the bundled `9.7.0` JAR).

---

## 8. NetBeans GUI Builder & Java 8 Compatibility

### 8.1 Preserving `.form` Compatibility
- NetBeans GUI Builder manages everything inside `//GEN-BEGIN:initComponents` ... `//GEN-END:initComponents` from `LoginForm.form`.
- **Rule**: Never manually hand-edit code inside `initComponents()` without matching edits in `LoginForm.form` (or editing directly in NetBeans Design View).
- **Recommended Split**:
  1. **In `LoginForm.form` (NetBeans Design View / XML)**:
     - Define the component hierarchy (`jPanel1`, `jPanel2`, `lblKicker`, `jLabel1`, `lblSubtitle`, `jLabel2`, `usernamelogin`, `jLabel3`, `passwordlogin`, `chkShowPassword`, `lblError`, `Loginbtn`, `forsignup`), `GroupLayout` gaps/sizes, font families/sizes, and `ActionPerformed` on `Loginbtn` + `ActionPerformed` on `chkShowPassword` + `MouseClicked` on `forsignup`.
  2. **In `LoginForm.java` constructor (`applyModernStyling()` helper called right after `initComponents()`)**:
     - Apply compound borders (`LineBorder` + `EmptyBorder`), `FocusListener` focus highlights on text fields, `MouseAdapter` hover states on `Loginbtn` and `forsignup`, `getRootPane().setDefaultButton(Loginbtn)`, and `defaultEchoChar` tracking.

### 8.2 Nimbus Look & Feel Quirk (Critical for Java 8)
- `LoginForm.main()` currently activates **Nimbus** Look & Feel. Under Nimbus, `JButton.setBackground(new Color(...))` is often ignored or tinted by Nimbus's painter unless overridden.
- **Safe, `.form`-compatible solutions**:
  - **Option A (Recommended)**: Apply a per-component `UIDefaults` override via `Loginbtn.putClientProperty("Nimbus.Overrides", btnDefaults)` and `Loginbtn.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.FALSE)` inside `applyModernStyling()`, OR switch `LoginForm`'s button painter via a tiny reusable `Theme` utility in `zams_ui`. This keeps `Loginbtn` as a standard `javax.swing.JButton` in `LoginForm.form` with **zero custom subclasses** that could break NetBeans Design View!
  - **Option B**: If rounded corners on buttons/cards are strongly desired later, use a standard `JPanel`/`JButton` in `.form` or a `Border` implementation applied in `applyModernStyling()`—avoid replacing components inside `.form` with custom classes (`CustomButton`, `RoundedPanel`) unless registered in the NetBeans Palette, because unregistered custom bean classes can cause `.form` loading errors in NetBeans GUI Builder.

### 8.3 Future Reusability Across Forms
- Before implementing Stage 2+, introduce a lightweight `Theme.java` constants/helper class (e.g., in `zams_ui`) holding the `#F5F6F4` / `#FFFFFF` / `#6B8E6B` / `#4A6B82` palette and helper methods (`stylePrimaryButton`, `styleTextField`, `styleCardPanel`) so `SignUpForm`, `DashboardForm`, `AddAnimalForm`, `AnimalHistoryForm`, `AboutSystemForm`, and `guestdashboard` share an identical soft-light look.

---

## 9. Implementation Recommendations

1. **No custom Swing component subclasses in `.form`**: Use standard `JPanel`, `JLabel`, `JTextField`, `JPasswordField`, `JCheckBox`, and `JButton` so NetBeans 8.2 GUI Builder loads and edits `LoginForm.form` smoothly.
2. **Use `ActionPerformed` for `Loginbtn`**: Replace `MouseClicked` with `ActionPerformed` on `Loginbtn` (and set it as the frame's default button) so keyboard navigation (`Tab` + `Space`/`Enter`) works reliably.
3. **Remove `setSize(400, 400)` in constructor**: Let `GroupLayout` + `pack()` size the frame accurately to `460 x 540` px.
4. **Keep `LoginForm.java` focused on UI**: Keep authentication logic in `UserDAO` / `PasswordUtil`.
5. **Confirm preference on post-login dialog**: Confirm whether to keep the `"Login successful! Welcome <Name>"` `JOptionPane` before opening `DashboardForm` or transition directly to `DashboardForm` (which already displays `"Welcome, <Name>!"`).

---

## 10. Stage 1 Testing Checklist (For Verification After Implementation)

- [ ] **NetBeans GUI Builder Check**: Open `LoginForm.form` in NetBeans Design View and confirm it loads with zero component/layout errors.
- [ ] **Visual Layout Check**: Window opens centered at ~`460 x 540`, `resizable = false`, with balanced `28px` outer margin, `4px` sage accent bar, and crisp `332px` inputs.
- [ ] **Typography & Colors Check**: Soft sage `#6B8E6B` button renders cleanly under Nimbus (not overridden by default blue/gray Nimbus gradient), text contrast is legible, and cursor changes to hand on `Sign In`, `Show password`, and `Sign up`.
- [ ] **Empty Field Validation**: Submitting with empty username and/or password shows clear feedback and focuses the missing field without querying the DB.
- [ ] **Show/Hide Password**: Checking `Show password` reveals typed characters; unchecking restores masking characters.
- [ ] **Invalid Credentials**: Entering wrong username/password clears the password field, preserves username, focuses password field, and displays clear error feedback.
- [ ] **Keyboard Accessibility**: Pressing `Enter` in `usernamelogin` or `passwordlogin` and `Tab` -> `Space` on `Sign In` triggers login.
- [ ] **Successful Login Flow**: Valid credentials authenticate via `UserDAO`, open `DashboardForm(user.getId(), user.getFirstName())`, and dispose `LoginForm`.
- [ ] **Sign-Up Navigation**: Clicking `Sign up` opens `SignUpForm` and disposes `LoginForm`.
- [ ] **Java 8 Compilation**: Project compiles cleanly under JDK 1.8 (`javac`) with no warnings or errors.
