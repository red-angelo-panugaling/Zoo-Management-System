# Stage 1: `DashboardForm` Inspection and UI/UX Redesign Blueprint

- **Project**: ZAMSDB (`ZAMS` — Zoo Animal Management System)
- **Target Form**: `src/zams_ui/DashboardForm.java` & `src/zams_ui/DashboardForm.form`
- **Technology Stack**: Java 8, Java Swing (`JFrame`), NetBeans 8.2 GUI Builder, Nimbus Look & Feel
- **Design Direction**: Soft-light visual style matching the approved `LoginForm` redesign (`#F5F6F4` warm white canvas, `#FFFFFF` cards, `#6B8E6B` soft sage primary accents, `#4A6B82` muted blue secondary accents, `#DCE2DC` hairline borders)
- **Status**: Planning Only — awaiting approval before modifying any `.java` or `.form` files

---

## 1. Existing UI Inspection

### 1.1 Files Inspected
- `src/zams_ui/DashboardForm.java` (739 lines)
- `src/zams_ui/DashboardForm.form` (486 lines)
- `src/zams_model/AnimalDAO.java`, `src/zams_model/Animal.java`
- `src/zams_model/AnimalTypeDAO.java`, `src/zams_model/AnimalType.java`
- `src/zams_model/AnimalHistoryDAO.java`, `src/zams_model/AnimalHistory.java`
- Navigation targets: `src/zams_ui/AddAnimalForm.java`, `src/zams_ui/AnimalHistoryForm.java`, `src/zams_ui/AboutSystemForm.java`, `src/zams_auth/LoginForm.java`, `src/user/guestdashboard.java`

### 1.2 Current Dimensions & Layout Managers
- **Close Operation**: `JFrame.EXIT_ON_CLOSE` (`defaultCloseOperation = 3`)
- **Size Policy**: `formSizePolicy = 1` (`pack()`) with `generateCenter = true` (`setLocationRelativeTo(null)`).
- **Layout Managers**: NetBeans `GroupLayout` (`LayoutCodeTarget = 1`) on the content pane, `jPanel1`, `jPanel2`, `jPanel4`, and `SearchFunctionPanel`.
- **Actual Window Sizing Bug in `.form`**: `getContentPane()` constrains `jPanel1` vertically with `PREFERRED_SIZE, 347` (`DashboardForm.form:31`, `DashboardForm.java:517`), while `jPanel1Layout` includes a `280px` trailing vertical gap (`DashboardForm.java:506`). This severely compresses the center content area (`resultofanimalssearch` and `DetailsofAnimals`).

### 1.3 Existing Component Hierarchy
```text
DashboardForm (JFrame, title: "Zoo Management System - Dashboard")
└── jPanel1 (JPanel, bg: #009900)
    ├── logout (JButton, text: "logout", top-right corner)
    ├── jPanel4 (JPanel, bg: #00FF33, EtchedBorder)
    │   └── jLabel1 (JLabel, text: "ZOO TRACKER SYSTEM", Tahoma Bold 36pt)
    ├── jPanel2 (JPanel, bg: #66FF00, SoftBevelBorder — left sidebar)
    │   ├── jLabel3 (JLabel, text: "DASHBOARD", Tahoma Bold 12pt)
    │   ├── AddAnimal (JButton, text: "ADD ANIMAL")
    │   ├── AnimalHistory (JButton, text: "ANIMAL HISTORY")
    │   └── AboutSystem (JButton, text: "ABOUT SYSTEM")
    └── SearchFunctionPanel (JPanel, bg: #00FF00, SoftBevelBorder — main body)
        ├── jLabel2 (JLabel, ".form" text: "SEARCH ANIMALS" -> overwritten with Welcome text)
        ├── jLabel4 (JLabel, text: "SEARCH ANIMALS :")
        ├── typeanimalsarea (JComboBox<String>)
        ├── animalssearch (JButton, text: "search")
        ├── jScrollPane1 -> resultofanimalssearch (JTable)
        ├── jScrollPane2 -> DetailsofAnimals (JTextArea, Comic Sans MS Italic 8pt, 135x74px)
        ├── ShowDetailsofanimals (JButton, text: "show details")
        ├── jLabel5 / totalofanimalssearchresult (JTextField, editable=false)
        ├── jLabel6 / totalofallanimals (JTextField, editable=false)
        ├── Removeandmovetodeadhistory (JButton, text: "remove")
        └── Transfermovetotransferredhistory (JButton, text: "transfer")
```

### 1.4 Current Session & User Handling
- `DashboardForm(int userId, String username)` receives `currentUserId` and `currentUsername` (from `LoginForm` or Back buttons in child forms; defaults to `(0, "Guest")` in `DashboardForm()`).
- Sets `jLabel2` to `"Welcome, " + this.currentUsername + "!"` (or `"Welcome, Guest! Please login for full access."` in the no-arg constructor).

---

## 2. Existing Functionality & Data Source Mapping

| Dashboard Element | Current Backing Method | Actual SQL / Data Source | Verified Accuracy |
| :--- | :--- | :--- | :--- |
| **Total Animals (`totalofallanimals`)** | `animalDAO.getTotalAnimals()` | `SELECT COUNT(*) AS total FROM animals WHERE status = 'alive'` | Accurate count of active (`alive`) animals |
| **Filtered Count (`totalofanimalssearchresult`)** | `populateAnimalsTable(...)` | `animals.size()` of rows currently displayed in `animalsTableModel` | Accurate for active table rows |
| **Animal Type Dropdown (`typeanimalsarea`)** | `animalTypeDAO.getAllTypeNames()` | `SELECT id, type_name FROM animal_types ORDER BY type_name` (+ `"All Animals"`) | Accurate |
| **Animals Table (`resultofanimalssearch`)** | `animalDAO.getAllAnimals()` / `getAnimalsByTypeName(type)` | `animals a JOIN animal_types t ON a.type_id = t.id WHERE a.status = 'alive'` ordered by `arrival_date DESC, id DESC` | Accurate (`ID`, `ANIMAL`, `NAME`, `DATE ARRIVE`) |
| **Animal Details (`DetailsofAnimals`)** | `animalDAO.getAnimalById(animalId)` | `animals a JOIN animal_types t ON a.type_id = t.id WHERE a.id = ?` | Accurate (`id`, `type_name`, `name`, `arrival_date`, `details`) |
| **Record Death (`Removeandmovetodeadhistory`)** | `animalDAO.recordDeath(id, date, reason)` | Transaction: `UPDATE animals SET status = 'deceased' WHERE id = ? AND status = 'alive'` + `INSERT INTO animal_died` | Accurate & transactional |
| **Record Transfer (`Transfermovetotransferredhistory`)** | `animalDAO.recordTransfer(id, date, dest, reason)` | Transaction: `UPDATE animals SET status = 'transferred' WHERE id = ? AND status = 'alive'` + `INSERT INTO animal_transferred` | Accurate & transactional |

### Additional Verified Data Available for Dashboard Statistics & Recent Activity
Without modifying the database schema or inventing data, `zams_model` already provides:
- `animalTypeDAO.getAllTypeNames().size()` — count of registered animal types (`animal_types`).
- `animalHistoryDAO.getDiedAnimals()` — deceased records ordered by `death_date DESC, id DESC` (`animal_died` + `animals` + `animal_types`).
- `animalHistoryDAO.getTransferredAnimals()` — transfer records ordered by `transfer_date DESC, id DESC` (`animal_transferred` + `animals` + `animal_types`).

---

## 3. Existing Navigation Mapping

All navigation destinations verified in `src/`:

| Control | Current Event | Destination | Behavior Preserved |
| :--- | :--- | :--- | :--- |
| `AddAnimal` | `AddAnimalMouseClicked` | `new AddAnimalForm(currentUserId, currentUsername)` | Opens `AddAnimalForm` and disposes `DashboardForm` |
| `AnimalHistory` | `AnimalHistoryMouseClicked` | `new AnimalHistoryForm(currentUserId, currentUsername)` | Opens `AnimalHistoryForm` and disposes `DashboardForm` |
| `AboutSystem` | `AboutSystemMouseClicked` | `new AboutSystemForm(currentUserId, currentUsername)` | Opens `AboutSystemForm` and disposes `DashboardForm` |
| `logout` | `logoutMouseClicked` | `JOptionPane` confirm -> `new zams_auth.LoginForm()` | Prompts `"Are you sure you want to logout?"`; on Yes opens `LoginForm` and disposes `DashboardForm` |

- **Not linked**: `src/user/guestdashboard.java` exists as an independent guest JFrame with its own `main()` method and is not connected to `LoginForm` or `DashboardForm`. No unimplemented navigation buttons exist, and none will be invented.

---

## 4. Current UX Problems & Known Bugs

1. **Severely Compressed Main Panel & Table (`.form` Layout Bug)**:
   - `DashboardForm.form:31` sets `jPanel1` preferred height to `347` while `jPanel1Layout` has a `280px` bottom gap (`DashboardForm.java:506`). As a result, `resultofanimalssearch` and `DetailsofAnimals` (`135 × 74` px) are cramped and difficult to read.
2. **Repurposed Welcome Label (`jLabel2`)**:
   - `jLabel2` starts as `"SEARCH ANIMALS"` in `.form`, but the constructor overwrites it with `"Welcome, <username>!"`, eliminating the section heading for the search panel.
3. **Harsh Colors, Clashing Borders & Inconsistent Typography**:
   - Neon green surfaces (`#009900`, `#66FF00`, `#00FF00`, `#00FF33`), `SoftBevelBorder`/`EtchedBorder`, `Tahoma` `10pt` lowercase buttons (`"search"`, `"remove"`, `"transfer"`, `"logout"`), and `Comic Sans MS` `8pt` Italic inside `DetailsofAnimals` break visual hierarchy and clash with the redesigned `LoginForm`.
4. **All Buttons Use `MouseClicked` Instead of `ActionPerformed`**:
   - All 8 buttons (`AddAnimal`, `AnimalHistory`, `AboutSystem`, `animalssearch`, `ShowDetailsofanimals`, `Removeandmovetodeadhistory`, `Transfermovetotransferredhistory`, `logout`) listen to `mouseClicked` instead of `actionPerformed`, preventing standard keyboard activation (`Tab` + `Space`/`Enter`).
5. **`.form` vs. Runtime Table Schema Mismatch**:
   - `DashboardForm.form:312-317` defines 3 columns (`ANIMAL TYPE, NAME, DATE ARRIVE`), while `setupAnimalsTable()` sets 4 columns (`ID, ANIMAL, NAME, DATE ARRIVE`). NetBeans Design View displays outdated columns.
6. **Filter Reset & Dead String Check in Search**:
   - `animalssearchMouseClicked` checks `!selectedType.equals("No animal types found")` (a string `loadAnimalTypesComboBox()` never inserts).
   - `refreshDashboard()` reloads `typeanimalsarea`, resetting the user's chosen filter back to `"All Animals"` after recording a death or transfer instead of preserving it if still valid.
7. **Details Inspection UX Friction**:
   - Selecting a row in `resultofanimalssearch` does not preview details automatically (requires clicking `show details`), and after recording death/transfer `DetailsofAnimals` becomes blank (`""`) instead of showing a clean instructional prompt.
8. **Silent DB Failure Feedback on Dashboard Refresh**:
   - If MySQL goes offline after login, `AnimalDAO` returns `0` / empty lists after `DbConnection`'s error dialog; `DashboardForm` has no status indicator or manual refresh button.
9. **Duplicate Nimbus Look & Feel Loop in `main()`**:
   - `DashboardForm.java:664-695` runs the Nimbus Look & Feel installation loop twice.

---

## 5. Proposed Soft-Light Dashboard Layout

The redesigned `DashboardForm` uses a clean **two-zone desktop shell (`1120 × 700` px)** aligned with `LoginForm`: a fixed `220px` white navigation sidebar on the left and a warm `#F5F6F4` workspace on the right containing a header bar, four KPI summary cards, and a two-column workspace (Active Animals directory + Animal Details & Recent Activity).

```text
+--------------------+------------------------------------------------------------------+
|  SIDEBAR (220px)   |  TOP HEADER BAR (68px, #FFFFFF)                                  |
|  #FFFFFF           |  Dashboard                          Welcome, <username>!  [Refresh]|
|                    +------------------------------------------------------------------+
|  ZAMS              |  STATISTICS CARDS (4 equal cards, 86px high, 16px gap)           |
|  Zoo Management    |  +--------------+ +--------------+ +--------------+ +------------+ |
|                    |  | Active       | | Animal       | | Deceased     | | Transferred| |
|  NAVIGATION        |  | Animals:  42 | | Types:    12 | | Records:   3 | | Records: 5 | |
|  [| Dashboard    ] |  +--------------+ +--------------+ +--------------+ +------------+ |
|  [  Add Animal   ] |                                                                  |
|  [  Animal Hist. ] |  MAIN WORKSPACE (2 columns, 16px gap)                            |
|  [  About System ] |  +------------------------------------+ +----------------------+ |
|                    |  | ACTIVE ANIMALS (62% width)         | | ANIMAL DETAILS       | |
|                    |  | Type: [All Animals v] [Filter]     | | ID / Type / Name /   | |
|                    |  | +--------------------------------+ | | Arrival / Notes...   | |
|                    |  | | ID | Animal | Name | Arrived   | | |                      | |
|                    |  | | 12 | Lion   | Leo  | 2026-10-1 | | | [Record Death]       | |
|                    |  | | 11 | Tiger  | Raj  | 2026-09-2 | | | [Transfer]           | |
|                    |  | +--------------------------------+ | +----------------------+ |
|                    |  | Showing X active  [Show Details]   | | RECENT ACTIVITY      | |
|  ----------------  |  |                                    | | • Arrived: Leo (Lion)| |
|  [  Logout       ] |  |                                    | | • Transferred: ...   | |
+--------------------+---------------------------------------+--------------------------+
```

### Layout Principles
1. **Sidebar Navigation (`220px`)**: Houses ZAMS brand identity, active `Dashboard` state indicator, existing navigation actions (`Add Animal`, `Animal History`, `About System`), and bottom-pinned `Logout`.
2. **Top Header Area (`68px`)**: Clear page title `"Dashboard"`, dedicated welcome message (`"Welcome, <username>!"`), and a compact `Refresh` button to reload statistics, table, and activity without re-logging in.
3. **Animal Statistics Cards (4 cards)**: Concise, live counts backed strictly by existing tables (`Active Animals`, `Animal Types`, `Deceased Records`, `Transferred Records`).
4. **Main Content — Active Animals Directory**: Generous scrollable table (`ID`, `Animal Type`, `Name`, `Arrival Date`) with type filter dropdown, `Search`/`Filter` button (plus optional immediate combo filtering), filtered count readout, and `Show Details` button.
5. **Details & Lifecycle Actions Panel**: Readable read-only details card (updates on row selection *and* on `Show Details` click) paired with clear `Record Death` and `Transfer` buttons.
6. **Recent Activity Card**: Compact read-only feed showing up to 5 recent events derived from existing queries (newest arrivals from `AnimalDAO.getAllAnimals()` plus most recent death/transfer events from `AnimalHistoryDAO`), providing immediate situational awareness without duplicating `AnimalHistoryForm`'s full tables or delete actions.

---

## 6. Color Palette & Typography (Consistent with `LoginForm`)

### 6.1 Color Palette

| Role | Token | HEX | RGB | Dashboard Usage |
| :--- | :--- | :--- | :--- | :--- |
| **Workspace Canvas** | `BG_CANVAS` | `#F5F6F4` | `(245, 246, 244)` | Main content background, alternating table tint |
| **Card / Sidebar Surface** | `BG_CARD` | `#FFFFFF` | `(255, 255, 255)` | Sidebar, top header, KPI cards, table & detail cards |
| **Subtle Surface / Active Nav** | `BG_SUBTLE` | `#EBF1EA` | `(235, 241, 234)` | Active sidebar item (`Dashboard`), selected table row |
| **Neutral Surface** | `BG_NEUTRAL` | `#F0F2EF` | `(240, 242, 239)` | Table header background, read-only detail well |
| **Primary Accent (Soft Sage)** | `ACCENT_SAGE` | `#6B8E6B` | `(107, 142, 107)` | `Search`/`Filter` button, active indicators, focus rings |
| **Sage Hover / Pressed** | `ACCENT_SAGE_HOVER` / `PRESSED` | `#5A7A5A` / `#4E6B4E` | `(90,122,90)` / `(78,107,78)` | Hover/press states on sage buttons |
| **Secondary Accent (Muted Blue)** | `ACCENT_BLUE` | `#4A6B82` | `(74, 107, 130)` | `Transfer` button, `Show Details` / `Animal Types` accent |
| **Secondary Hover** | `ACCENT_BLUE_HOVER` | `#3B5669` | `(59, 86, 105)` | Hover state on muted-blue buttons |
| **Primary Text** | `TEXT_PRIMARY` | `#242B26` | `(36, 43, 38)` | Headings, KPI numbers, table text, labels |
| **Secondary Text** | `TEXT_SECONDARY` | `#5F6B62` | `(95, 107, 98)` | Welcome subtitle, card captions, kicker labels |
| **Border / Divider** | `BORDER_NEUTRAL` | `#DCE2DC` | `(220, 226, 220)` | Card borders, sidebar divider, table gridlines |
| **Destructive / Death Action** | `STATUS_ERROR` | `#B84A4A` | `(184, 74, 74)` | `Record Death` outline/text & `Logout` hover accent |

### 6.2 Typography (`Segoe UI`)

| Element | Font Family | Style | Size | Color |
| :--- | :--- | :--- | :--- | :--- |
| **Sidebar Brand Title (`ZAMS`)** | `Segoe UI` | Bold | `18pt` | `#242B26` |
| **Header Page Title (`Dashboard`)** | `Segoe UI` | Bold | `20pt` | `#242B26` |
| **Welcome Message** | `Segoe UI` | Plain | `13pt` | `#5F6B62` |
| **Sidebar Section Kicker** | `Segoe UI` | Bold | `10.5pt` (`11pt`) | `#5F6B62` |
| **Sidebar Nav Buttons** | `Segoe UI` | Bold / SemiBold | `13pt` | `#242B26` (Active: `#5A7A5A`) |
| **KPI Card Label** | `Segoe UI` | Bold | `11.5pt` (`12pt`) | `#5F6B62` |
| **KPI Card Value** | `Segoe UI` | Bold | `24pt` | `#242B26` |
| **Card Section Heading** | `Segoe UI` | Bold | `15pt` | `#242B26` |
| **Table Header** | `Segoe UI` | Bold | `12pt` | `#242B26` |
| **Table Rows & Details Text** | `Segoe UI` | Plain | `12.5pt` (`13pt`) | `#242B26` |
| **Action Buttons** | `Segoe UI` | Bold | `12.5pt` (`13pt`) | `#FFFFFF` (or `#242B26`/`#B84A4A` on neutral) |

---

## 7. Component Specifications

### 7.1 Frame & Layout Geometry
- **`DashboardForm` (`JFrame`)**:
  - Target packed size: **`1120 × 700` px** (`minimumSize` `980 × 620`, `resizable = true`, centered via `setLocationRelativeTo(null)`).
  - Outer layout: `BorderLayout` (or `GroupLayout` in `.form`) with `jPanel2` (Sidebar) at `WEST` and main workspace at `CENTER`.
- **Sidebar (`jPanel2`)**:
  - Width: **`220px`** (`preferredSize` `[220, 700]`), `#FFFFFF` background, `MatteBorder(0, 0, 0, 1, #DCE2DC)`.
  - Horizontal inner margin: `16px` left/right; navigation buttons: `188 × 40` px, `8px` vertical gap.
- **Top Header Bar (`jPanel4`)**:
  - Height: **`68px`**, `#FFFFFF` background, `MatteBorder(0, 0, 1, 0, #DCE2DC)`, horizontal padding `24px`.
  - Contains `jLabel1` (`"Dashboard"`), dedicated `lblWelcome` (`"Welcome, " + currentUsername + "!"`), and `btnRefresh` (`92 × 34` px).
- **Main Content Canvas (`jPanel1` / workspace container)**:
  - Background: `#F5F6F4`, outer padding `20px 24px 24px 24px`, `16px` vertical gap between sections.
- **Statistics Cards Row (`GridLayout(1, 4, 16, 0)`)**:
  - Card height: **`88px`**, approximate width `~202px` each at `1120px` window width.
  - Background: `#FFFFFF`, border `CompoundBorder(LineBorder(#DCE2DC, 1), MatteBorder(3, 0, 0, 0, accentColor))`, inner padding `12px 16px`.
  - `totalofallanimals` rendered as a clean KPI value label (or read-only borderless `JTextField` if keeping existing variable compatibility, styled as `24pt` Bold `#242B26`).
- **Active Animals Card (`SearchFunctionPanel`, Left ~62% width)**:
  - Background: `#FFFFFF`, `1px` `#DCE2DC` border, `16px` inner padding.
  - Filter row: `typeanimalsarea` (`210 × 36` px), `animalssearch` (`"Search"`, `96 × 36` px, `#6B8E6B` fill, `#FFFFFF` text), right-aligned filtered count (`totalofanimalssearchresult` / `"Showing N active"`).
  - `jScrollPane1` -> `resultofanimalssearch` (`JTable`): fills remaining vertical space (`~360px` tall at `700px` frame height); row height `32px`; column widths: `ID` (`55px`), `Animal Type` (`140px`), `Name` (`180px`), `Date Arrived` (`120px`).
  - Footer row: `ShowDetailsofanimals` (`"Show Details"`, `120 × 36` px, neutral outline `#FFFFFF` bg / `#DCE2DC` border / `#242B26` text).
- **Right Column (`~310–330px` width, `16px` vertical gap)**:
  - **Details Card**: `#FFFFFF`, `1px` `#DCE2DC` border, `16px` padding.
    - `jScrollPane2` -> `DetailsofAnimals` (`JTextArea`): `~185px` tall, `lineWrap = true`, `wrapStyleWord = true`, `#F5F6F4` subtle background, `10px` inner padding, default prompt `"Select an animal from the table to inspect details."`.
    - Action buttons row (`GridLayout(1, 2, 10, 0)`):
      - `Removeandmovetodeadhistory` (`"Record Death"`, height `38px`, `#FDF2F2` or `#FFFFFF` bg, `#B84A4A` text/border)
      - `Transfermovetotransferredhistory` (`"Transfer"`, height `38px`, `#4A6B82` bg, `#FFFFFF` text)
  - **Recent Activity Card**: `#FFFFFF`, `1px` `#DCE2DC` border, `16px` padding, `~180px` tall, read-only list (`JList` or `JTextArea` / compact table) showing up to 5 recent arrivals/departures.

### 7.2 Button Specifications Summary

| Button Variable | Label | Size (px) | Style | Action |
| :--- | :--- | :--- | :--- | :--- |
| `btnNavDashboard` *(optional active indicator)* | `"Dashboard"` | `188 × 40` | Active nav (`#EBF1EA` fill, `#5A7A5A` text) | Current view (no-op) |
| `AddAnimal` | `"Add Animal"` | `188 × 40` | Ghost nav (`#FFFFFF` -> `#F0F2EF` hover) | Opens `AddAnimalForm` |
| `AnimalHistory` | `"Animal History"` | `188 × 40` | Ghost nav (`#FFFFFF` -> `#F0F2EF` hover) | Opens `AnimalHistoryForm` |
| `AboutSystem` | `"About System"` | `188 × 40` | Ghost nav (`#FFFFFF` -> `#F0F2EF` hover) | Opens `AboutSystemForm` |
| `logout` | `"Logout"` | `188 × 38` | Outlined neutral (`#DCE2DC` border, `#B84A4A` hover) | Confirm + return to `LoginForm` |
| `btnRefresh` | `"Refresh"` | `92 × 34` | Outlined neutral (`#FFFFFF` bg, `#DCE2DC` border) | Calls `refreshDashboard()` |
| `animalssearch` | `"Search"` | `96 × 36` | Primary sage (`#6B8E6B`, hover `#5A7A5A`) | Filters table by `typeanimalsarea` |
| `ShowDetailsofanimals` | `"Show Details"` | `120 × 36` | Outlined neutral (`#FFFFFF` bg, `#DCE2DC` border) | Displays selected animal details |
| `Removeandmovetodeadhistory` | `"Record Death"` | `~138 × 38` | Soft destructive (`#FDF2F2` bg, `#B84A4A` text/border) | Opens death modal -> `recordAnimalDeath` |
| `Transfermovetotransferredhistory` | `"Transfer"` | `~138 × 38` | Secondary blue (`#4A6B82`, hover `#3B5669`, `#FFFFFF` text) | Opens transfer modal -> `recordAnimalTransfer` |

---

## 8. Implementation Recommendations (NetBeans 8.2 + Java 8 + Nimbus)

1. **Preserve `.form` & GUI Builder Sync**:
   - Build the structural panels (`BorderLayout`, `GridLayout`, `GroupLayout`) using standard Swing components in `DashboardForm.form` so NetBeans Design View stays 100% editable.
   - Keep custom borders, table cell padding/renderer, Nimbus `"Nimbus.Overrides"` button painters (guarded by `"Nimbus".equals(UIManager.getLookAndFeel().getName())`), and hover listeners inside an `applyModernStyling()` method called right after `initComponents()`.
2. **Switch Buttons from `MouseClicked` to `ActionPerformed`**:
   - Bind all navigation, search, refresh, detail, death, transfer, and logout buttons via `ActionPerformed` in `DashboardForm.form` so keyboard navigation works reliably.
3. **Fix `.form` Table Model & Label Names**:
   - Align the placeholder table model in `DashboardForm.form` to the 4 actual columns (`ID`, `Animal Type`, `Name`, `Date Arrived`).
   - Separate the `"Dashboard"` / `"Active Animals"` header labels from a dedicated `lblWelcome` label so `jLabel2` is no longer overwritten.
4. **Preserve Selected Filter on `refreshDashboard()`**:
   - Capture the currently selected item in `typeanimalsarea` before reloading `animal_types`, restore it if still present, and reload the matching table view (`searchAnimals(selectedType)`).
5. **Auto-Preview Details on Table Row Selection**:
   - Add a `ListSelectionListener` to `resultofanimalssearch` (`if (!e.getValueIsAdjusting())`) to automatically populate `DetailsofAnimals` on row click while keeping `ShowDetailsofanimals` working explicitly with its selection-required prompt if no row is selected.
6. **Clean Up `main()`**:
   - Remove the duplicate Nimbus Look & Feel installation block in `DashboardForm.main()`.
7. **Keep Scope Strictly Isolated**:
   - When implementing Stage 2 for `DashboardForm`, modify only `DashboardForm.java` and `DashboardForm.form` (plus read-only calls to existing `AnimalDAO`, `AnimalTypeDAO`, `AnimalHistoryDAO`), without altering database tables or other forms.

---

## 9. Stage 1 Testing Checklist (For Stage 2 Verification)

- [ ] **NetBeans Design View**: `DashboardForm.form` is valid XML and opens cleanly in NetBeans GUI Builder.
- [ ] **Window Sizing & Resizing**: Opens centered around `1120 × 700` via `pack()`/`preferredSize`, with no crushed table (`jPanel1` `347px` bug resolved) and responsive resizing down to `980 × 620`.
- [ ] **Visual Consistency with `LoginForm`**: `#F5F6F4` canvas, `#FFFFFF` cards, `#DCE2DC` borders, `#6B8E6B` sage primary controls, `#4A6B82` muted blue accents, and `Segoe UI` typography render accurately under Nimbus.
- [ ] **Session Welcome Display**: Logged-in user displays `"Welcome, <firstName>!"` in `lblWelcome`; no-arg constructor displays `"Welcome, Guest! Please login for full access."`.
- [ ] **KPI Statistics Accuracy**: Cards display live counts matching `animals (alive)`, `animal_types`, `animal_died`, and `animal_transferred`.
- [ ] **Table Filtering & Search**: `typeanimalsarea` loads `"All Animals"` plus `animal_types`; clicking `Search` filters `resultofanimalssearch` accurately and updates the filtered count.
- [ ] **Details Preview & Button**: Clicking a table row or `Show Details` displays complete formatted animal details; clicking `Show Details` with no selection shows the warning prompt.
- [ ] **Death & Transfer Workflows**: Recording a death or transfer updates `animals.status`, inserts into `animal_died`/`animal_transferred`, refreshes KPIs/table/recent activity, and resets `DetailsofAnimals` to the neutral prompt.
- [ ] **Navigation Preservation**: `Add Animal`, `Animal History`, and `About System` pass `(currentUserId, currentUsername)` and dispose `DashboardForm`; `Logout` prompts confirmation and returns to `LoginForm`.
- [ ] **Java 8 Compilation**: Project compiles cleanly under JDK 1.8 with zero errors.
