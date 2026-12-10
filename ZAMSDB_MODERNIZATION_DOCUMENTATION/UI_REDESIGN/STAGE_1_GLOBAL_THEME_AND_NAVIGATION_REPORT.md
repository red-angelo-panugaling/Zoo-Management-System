# Stage 1: Global Theme and Main Navigation Report

- **Module**: Global theme and application shell
- **Implementation date**: 2026-12-02
- **Application entry point**: `zams_auth.LoginForm`
- **Technology**: Java 8, Java Swing, NetBeans 8.2, Apache Ant, MySQL
- **Status**: Implemented and compiled

## Existing Architecture Inspected

The following project areas were inspected:

- `src/zams_auth/LoginForm.java`
- `src/zams_auth/LoginForm.form`
- `src/zams_auth/SignUpForm.java`
- `src/zams_ui/DashboardForm.java`
- `src/zams_ui/DashboardForm.form`
- `src/zams_ui/AddEditAnimalForm.java`
- `src/zams_ui/AddAnimalForm.java`
- `src/zams_ui/AnimalHistoryForm.java`
- `src/zams_ui/AboutSystemForm.java`
- `src/zams_model/DbConnection.java`
- `src/zams_model/UserDAO.java`
- `src/zams_model/User.java`
- `nbproject/project.properties`

### Entry Point

`nbproject/project.properties` sets:

```text
main.class=zams_auth.LoginForm
```

Therefore, `LoginForm` owns the authentication entry point. Successful login creates `DashboardForm(userId, firstName)` and disposes the login frame.

### Main Application Shell

`DashboardForm` is the current authenticated main JFrame. It already has:

- A persistent left sidebar.
- A top header.
- A dashboard content area.
- Animal management, history, and about-system navigation handlers.
- Existing logout confirmation and login return behavior.

### Navigation Architecture

The existing architecture uses separate JFrames for child screens:

- Dashboard -> `DashboardForm`
- Add/Animal Management -> `AddEditAnimalForm`
- Animal History -> `AnimalHistoryForm`
- About System -> `AboutSystemForm`
- Logout -> `LoginForm`

The separate-frame navigation was preserved. A full `CardLayout` shell rewrite was not used because it would require moving working forms and business handlers across window boundaries.

## Backup

Timestamped backup:

`ZAMSDB_MODERNIZATION_DOCUMENTATION/BACKUPS/STAGE_GLOBAL_THEME_20261202_004457`

Backed up files:

- `src/zams_ui/DashboardForm.java`
- `src/zams_ui/DashboardForm.form`
- `src/zams_auth/LoginForm.java`
- `src/zams_auth/LoginForm.form`

Previous backups remain preserved.

## Files Created

- `src/zams_ui/ZamsTheme.java`
- `ZAMSDB_MODERNIZATION_DOCUMENTATION/UI_REDESIGN/STAGE_1_GLOBAL_THEME_AND_NAVIGATION_REPORT.md`

## Files Modified

- `src/zams_ui/DashboardForm.java`
- `src/zams_auth/LoginForm.java`

No database, DAO, schema, authentication, or permission files were modified.

## Palette Implemented

| Purpose | Hex |
|---|---|
| Primary brand | `#315C45` |
| Primary hover | `#274A37` |
| Secondary accent | `#6F8F58` |
| Main background | `#F7F6EF` |
| Secondary background | `#E8E2D2` |
| Surface / cards | `#FFFFFF` |
| Primary text | `#26332B` |
| Secondary text | `#657168` |
| Borders | `#DCE2DC` |
| Success | `#54845B` |
| Error | `#B84A4A` |
| Warning | `#B58A42` |
| Information | `#4A6B82` |

## Theme Utility

`zams_ui.ZamsTheme` provides reusable Java 8-compatible helpers for:

- Exact global color constants.
- Segoe UI font constants.
- Standard spacing constants.
- Card borders.
- Input borders.
- Text-field styling.
- Combo-box styling.
- Primary and secondary button factories.
- Table styling.
- Lightweight navigation icons drawn with `Graphics2D`.

No third-party UI dependency was introduced.

## Main Window and Sidebar

Updated the Dashboard shell with:

- A forest-green 220px sidebar.
- Light text and subtle hover/active states.
- ZAMSDB brand title and "Zoo Animal Management" subtitle.
- Dashboard, Add Animal, Animal History, and About System menu items.
- Lightweight professional line icons.
- A visually separated logout action.
- Existing top header and welcome text.
- A warm cream workspace background.
- Existing statistics cards and management content retained.

## Navigation and Authentication Preservation

Preserved:

- Login database availability check.
- Existing `UserDAO.authenticate()` call.
- Existing first-name welcome behavior.
- Existing logout confirmation.
- Existing child form navigation.
- Existing `(currentUserId, currentUsername)` session values passed to child frames.
- Existing sign-up flow.
- Existing permission/user restrictions; none are altered.

The application shell remains a separate authenticated JFrame architecture. Child forms dispose and reopen the Dashboard as before.

## Tests Performed

### Compilation

- Java 8 JDK `1.8.0_351`
- Apache Ant clean build via NetBeans 8.2 Ant distribution
- Command: `ant clean jar`
- Result: **BUILD SUCCESSFUL**
- Source files compiled: 24
- JAR: `dist/ZAMS.jar`

### Login Window

- Direct launched `dist/ZAMS.jar`.
- Window title: **ZAMS - Sign In**
- Login process remained visible and started successfully.
- Database listener test: MySQL 3306 reachable.

### Database Account Discovery

- Existing user account discovered:
  - User ID: 1
  - Username: `qweqwe`
- Password was not logged or exposed.
- Credential values were not modified.

### Window and Runtime

- Java 8 runtime launched the rebuilt JAR.
- Main login frame opened with the new theme constants.
- Dashboard minimum size remains `980 x 620`.
- Existing child navigation handlers compile and remain present.

### Static Navigation Verification

- Confirmed four sidebar destinations exist:
  - Dashboard
  - Add/Edit Animal
  - Animal History
  - About System
- Confirmed logout opens `LoginForm` after confirmation.
- Confirmed child navigation does not bypass authentication.

### Not Fully Executed

The following could not be completed through unattended automation:

- Visual login with password credentials.
- Manual Dashboard login navigation.
- Click-by-click sidebar highlighting.
- Live logout interaction.
- Manual window resize observation.
- Manual NetBeans Design View opening.

No test credentials or passwords were inferred or printed.

## Known Limitations

- Navigation still creates/disposes separate JFrames for each module. Sidebar persistence exists in the Dashboard shell but is not retained across child windows.
- The four destinations do not yet share one `CardLayout`; Stage 1 establishes the theme foundation and existing navigation consistency, not a full shell rewrite.
- Individual Login, Dashboard, Add/Edit, History, and About pages are not all fully migrated to `ZamsTheme` helpers.
- `ZamsTheme.navigationIcon()` is a lightweight hand-drawn line icon set and is not a third-party icon library.
