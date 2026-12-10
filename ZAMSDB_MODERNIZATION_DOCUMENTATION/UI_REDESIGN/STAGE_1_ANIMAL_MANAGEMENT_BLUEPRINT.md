# ZAMSDB — Animal Management UI Redesign Blueprint
## Stage 1: Existing UI Inspection and Redesign Blueprint

**Project:** ZAMSDB (Zoo Animal Management System)  
**Stage:** Stage 1 — Animal Management Module  
**Mode:** Planning Only — No source code, `.form`, configuration, or database files modified  
**Java Target:** Java 8  
**Framework:** Java Swing (NetBeans GUI Builder)  
**Date:** 12/1/2026  

---

## 1. Forms Inspected — Animal Management Module

The following forms were identified by inspecting actual project source files:

| # | File | Package | Role | Animal Management Related? |
|---|------|---------|------|---------------------------|
| 1 | `DashboardForm.java` | `zams_ui` | Main dashboard — animal list, search, add, death/transfer triggers | **YES** — Primary animal management form |
| 2 | `AddAnimalForm.java` | `zams_ui` | Add new animal record | **YES** — Add animal form |
| 3 | `guestdashboard.java` | `user` | Guest/read-only animal browsing | **YES** — Read-only animal list |
| 4 | `AnimalHistoryForm.java` | `zams_ui` | Death and transfer history | Related — deferred to Stage 2 |
| 5 | `AboutSystemForm.java` | `zams_ui` | Application about/info | No |
| 6 | `LoginForm.java` | `zams_auth` | Authentication | No |
| 7 | `SignUpForm.java` | `zams_auth` | User registration | No |

### Forms NOT Found (do not exist in codebase)

- **Edit Animal form** — No `EditAnimalForm.java` or equivalent exists.
- **Animal Details/View form** — No dedicated details form exists; details are shown in a `JTextArea` inside `DashboardForm`.
- **Animal dialog** — No `JDialog`-based animal add/edit dialog exists; all forms are `JFrame`.

---


## 2. Existing Functionality Inspection

### 2.1 DashboardForm (`zams_ui.DashboardForm`)

**Structure:** `JFrame` with NetBeans GroupLayout. Two constructors:
- `DashboardForm(int userId, String username)` — authenticated user
- `DashboardForm()` — guest defaults (userId=0, username="Guest")

**Component Hierarchy:**
- `jPanel1` (root, `#009900` background)
  - `jPanel4` — header panel with `jLabel1` ("ZOO TRACKER SYSTEM")
  - `jPanel2` — navigation sidebar (`#66FF00`, bevel border) containing:
    - `jLabel3` ("DASHBOARD")
    - `AddAnimal` button ("ADD ANIMAL")
    - `AnimalHistory` button ("ANIMAL HISTORY")
    - `AboutSystem` button ("ABOUT SYSTEM")
  - `SearchFunctionPanel` (`#00FF00`, bevel border) containing:
    - `jLabel2` ("SEARCH ANIMALS")
    - `jLabel4` ("SEARCH ANIMALS :")
    - `typeanimalsarea` — `JComboBox<String>` for animal type filter
    - `animalssearch` — JButton ("search")
    - `resultofanimalssearch` — `JTable` inside `jScrollPane1`
    - `DetailsofAnimals` — `JTextArea` inside `jScrollPane2`
    - `ShowDetailsofanimals` — JButton ("show details")
    - `Removeandmovetodeadhistory` — JButton ("remove")
    - `Transfermovetotransferredhistory` — JButton ("transfer")
    - `totalofanimalssearchresult` — `JTextField` (read-only)
    - `totalofallanimals` — `JTextField` (read-only)
  - `logout` — JButton ("logout")

**Layout Manager:** `javax.swing.GroupLayout` throughout.

**Event Handlers:**
- `AddAnimalMouseClicked` — opens `new AddAnimalForm()` (no userId passed), hides dashboard
- `AnimalHistoryMouseClicked` — opens `new AnimalHistoryForm()`, disposes dashboard
- `AboutSystemMouseClicked` — opens `new AboutSystemForm()`, disposes dashboard
- `typeanimalsareaActionPerformed` — empty (no-op)
- `animalssearchMouseClicked` — calls `searchAnimals(selectedType)`
- `ShowDetailsofanimalsMouseClicked` — calls `showSelectedAnimalDetails()`
- `TransfermovetotransferredhistoryMouseClicked` — shows transfer dialog, calls `recordAnimalTransfer()`
- `RemoveandmovetodeadhistoryMouseClicked` — shows death dialog, calls `recordAnimalDeath()`
- `logoutMouseClicked` — confirms, opens `LoginForm`, disposes dashboard

**Data Access:** Direct JDBC (`java.sql.*`) — does NOT use `AnimalDAO` class. Opens its own `Connection` via `DbConnection.getConnection()` in every method.

**Database Queries & Column Names:**
- `SELECT COUNT(*) as total FROM animals WHERE status = 'alive'`
- `SELECT COUNT(*) as alive FROM animals WHERE status = 'alive'`
- `SELECT COUNT(*) as types FROM animal_types`
- `SELECT a.id, a.name, t.type_name, a.status, a.arrival_date FROM animals a LEFT JOIN animal_types t ON a.type_id = t.id WHERE a.status = 'alive' ORDER BY a.arrival_date DESC`
- `SELECT type_name FROM animal_types ORDER BY type_name`
- Search: `SELECT t.type_name, a.name, DATE_FORMAT(a.arrival_date, '%Y-%m-%d') ... FROM animals a JOIN animal_types t ON a.type_id = t.id WHERE a.status = 'alive' ...`
- Details: `SELECT a.id as animal_id, a.name as animal_name, t.type_name, a.arrival_date, a.details, DATE_FORMAT(a.arrival_date, '%M %d, %Y') as formatted_arrival FROM animals a JOIN animal_types t ON a.type_id = t.id WHERE a.name = ? AND t.type_name = ?`
- Death: `SELECT a.id FROM animals a JOIN animal_types t ON a.type_id = t.id WHERE a.name = ? AND t.type_name = ? AND a.status = 'alive'` → `INSERT INTO animal_died (animal_id, death_date, cause) VALUES (?, ?, ?)` → `UPDATE animals SET status = 'deceased' WHERE id = ?`
- Transfer: `INSERT INTO animal_transferred (animal_id, transfer_date, destination, reason) VALUES (?, ?, ?, ?)` → `UPDATE animals SET status = 'transferred' WHERE id = ?`

**Actual `animals` table columns (inferred):** `id`, `type_id`, `name`, `arrival_date`, `status`, `details`  
**Actual `animal_types` table columns (inferred):** `id`, `type_name`  
**Status values:** `'alive'`, `'deceased'`, `'transferred'`

**Navigation Behavior:**
- Add Animal → opens new `JFrame`, dashboard hidden (`setVisible(false)`, NOT disposed)
- Animal History → opens new `JFrame`, dashboard disposed
- About → opens new `JFrame`, dashboard disposed
- Logout → opens `LoginForm`, dashboard disposed

**Validation Logic:**
- `isValidDate(String date)` — parses `YYYY-MM-DD` via `java.time.LocalDate.parse()`

**Current UI Problems (Dashboard):**
1. Table model mismatch: `setupAnimalsTable()` creates model with columns `["ANIMAL", "NAME", "DATE ARRIVE"]`, but `loadAnimalsIntoTable()` replaces it with `["ID", "Name", "Type", "Status", "Arrival Date"]` — column count/header mismatch.
2. Direct JDBC usage instead of `AnimalDAO` — duplicates data access logic, bypasses DAO layer.
3. `showSelectedAnimalDetails()` queries by `name + type_name` — non-unique, can return wrong animal if duplicates exist.
4. Death/transfer dialogs use `JTextField` for date with no date picker — users must type `YYYY-MM-DD` manually.
5. No Edit Animal capability exists anywhere in the application.
6. No dedicated Animal Details view — details shown in a read-only `JTextArea`.
7. `AddAnimalMouseClicked` creates `AddAnimalForm()` with no-arg constructor (userId=0) even when authenticated.
8. Dashboard title says "ZOO TRACKER SYSTEM" while app is "ZAMS" — branding inconsistency.

### 2.2 AddAnimalForm (`zams_ui.AddAnimalForm`)

**Structure:** `JFrame` with NetBeans GroupLayout. Two constructors:
- `AddAnimalForm(int userId)` — stores `currentUserId`
- `AddAnimalForm()` — delegates to `this(0)`

**Component Hierarchy:**
- `jPanel1` (root, `#009900`, line border)
  - `jPanel2` — header (`#00CC00`, etched border) with `jLabel1` ("ADD ANIMAL")
  - `back` — JButton ("back")
  - `jPanel3` — form panel (`#00FF00`, soft bevel border) containing:
    - `jLabel6` / `animal_id` — readonly `JTextField` (hidden/unused)
    - `jLabel2` ("ANIMAL :") / `animal_type` — `JTextField`
    - `jLabel3` ("NAME :") / `Name` — `JTextField`
    - `jLabel4` ("DATE ARRIVE :") / `Day`, `Month`, `Year` — three `JComboBox<String>`
    - `jLabel5` ("DETAILS :") / `Details` — `JTextField`
    - `Save` — JButton ("save")

**Layout Manager:** `javax.swing.GroupLayout`.

**Event Handlers:**
- `backMouseClicked` — opens `new DashboardForm(currentUserId, "")`, disposes current form
- `SaveMouseClicked` — calls `saveAnimal()`

**Data Access:** Direct JDBC (`java.sql.Connection`, `PreparedStatement`, `ResultSet`, `Statement`) — does NOT use `AnimalDAO`.

**`saveAnimal()` Logic (BROKEN):**
1. Reads `animal_type` (text), `Name` (text), date from 3 combo boxes, `Details` (text).
2. Validates: type, name, and date must be non-empty.
3. Opens connection, queries `SELECT id FROM animal_types WHERE type_name = ?`.
4. **BUG:** If type exists, `typeId` is set. If type does NOT exist:
   - Falls into else block: prepares `INSERT INTO animals (type_id, name, arrival_date, status, details) VALUES (?, ?, ?, 'alive', ?)` — **but passes `animalType` STRING as parameter 1 (type_id INT)**, then calls `executeUpdate()`, then `getGeneratedKeys()` to get `typeId`. This is semantically wrong — inserting an animal record just to get a type ID.
   - Closes `pstmt`.
5. **SECOND INSERT:** Prepares ANOTHER `INSERT INTO animals (type_id, name, arrival_date, details) VALUES (?, ?, ?, ?)` (no status column!) with the actual `typeId`, name, date, details. Executes it.
6. **Result:** When type doesn't exist, TWO animal records are inserted (one broken, one correct). When type exists, only the second insert runs.

**Current UI Problems (AddAnimalForm):**
1. **Critical bug:** Double-insert logic when animal type doesn't exist.
2. **Critical bug:** When type doesn't exist, `animalType` string is bound to `type_id` INT column — will throw SQLException or insert garbage.
3. Missing `status` column in second INSERT — relies on DB default.
4. No status field in UI — status is hardcoded `'alive'`.
5. Date input via 3 separate combo boxes — poor UX, no date picker.
6. `animal_type` is a free-text `JTextField` — no validation that type exists, no dropdown from `animal_types`.
7. No use of `AnimalDAO` — bypasses `addAnimalWithType()` transaction logic.
8. `animal_id` field is readonly and unused.
9. Back navigation passes `""` as username to Dashboard.

### 2.3 guestdashboard (`user.guestdashboard`)

**Structure:** `JFrame` with NetBeans GroupLayout. No-arg constructor only.

**Component Hierarchy:**
- `jPanel1` (root)
  - `jLabel1` ("animal type")
  - `jLabel2` (unlabeled in code)
  - `animaltypesearch` — `JComboBox<String>` (default model: "Item 1", "Item 2", "Item 3", "Item 4")
  - `search` — JButton ("search")
  - `animaldisplay` — `JTable` inside `jScrollPane1`
  - `fordetails` — `JTextArea` inside `jScrollPane2`

**Layout Manager:** `javax.swing.GroupLayout`.

**Event Handlers:**
- `searchActionPerformed` — calls `searchAnimals()`
- Table selection listener — calls `loadSelectedAnimalDetails()`

**Data Access:** Uses `AnimalDAO` and `AnimalTypeDAO` properly (good pattern).

**Database Queries (via DAO):**
- `AnimalTypeDAO.getAllTypeNames()` → `SELECT id, type_name FROM animal_types ORDER BY type_name`
- `AnimalDAO.getAllAnimals()` → `SELECT ... FROM animals a JOIN animal_types t ... WHERE a.status = 'alive' ORDER BY a.arrival_date DESC, a.id DESC`
- `AnimalDAO.getAnimalsByTypeName(typeName)` → same with `WHERE t.type_name = ? AND a.status = 'alive'`
- `AnimalDAO.getAnimalById(id)` → `SELECT ... WHERE a.id = ?`

**Current UI Problems (guestdashboard):**
1. `searchAnimals()` checks `if (selectedType == null || "Item 1".equals(selectedType))` — hardcodes `"Item 1"` as the "All Animals" sentinel, but the combo is repopulated with `"All Animals"` in `loadAnimalTypesComboBox()`. Fragile and inconsistent.
2. Table columns: `["ID", "ANIMAL TYPE", "ANIMAL NAME", "DATE ARRIVE"]` — good.
3. No Add/Edit/Delete buttons (read-only, by design for guest).
4. No status filter (only alive shown by DAO).

---

## 3. Data Model Review

### 3.1 `AnimalDAO` — Methods Available

| Method | SQL Operation | Status |
|--------|--------------|--------|
| `addAnimal(Animal)` | `INSERT INTO animals (type_id, name, arrival_date, status, details)` | Working |
| `addAnimalWithType(typeName, name, date, details)` | Transaction: get/create type + insert animal | Working (not used by UI) |
| `getAllAnimals()` | `SELECT ... WHERE status = 'alive'` | Working |
| `getAnimalsByTypeName(typeName)` | `SELECT ... WHERE type_name = ? AND status = 'alive'` | Working |
| `getAnimalsByType(typeId)` | `SELECT ... WHERE type_id = ? AND status = 'alive'` | Working |
| `getAnimalById(id)` | `SELECT ... WHERE id = ?` | Working |
| `recordDeath(animalId, date, cause)` | Transaction: update status + insert into `animal_died` | Working |
| `recordTransfer(animalId, date, destination, reason)` | Transaction: update status + insert into `animal_transferred` | Working |
| `getTotalAnimals()` | `COUNT(*) WHERE status = 'alive'` | Working |
| `getAnimalsCountByType(typeId)` | `COUNT(*) WHERE type_id = ? AND status = 'alive'` | Working |

### 3.2 `Animal` Model Fields

| Field | Type | DB Column | Notes |
|-------|------|-----------|-------|
| `id` | int | `id` | PK |
| `animalTypeId` | int | `type_id` | FK to `animal_types` |
| `animalTypeName` | String | `type_name` | Joined, not in `animals` table |
| `name` | String | `name` | |
| `dateArrived` | Date | `arrival_date` | |
| `details` | String | `details` | Nullable |
| `status` | String | `status` | `'alive'`, `'deceased'`, `'transferred'` |

### 3.3 `AnimalType` Model Fields

| Field | Type | DB Column | Notes |
|-------|------|-----------|-------|
| `id` | int | `id` | PK |
| `typeName` | String | `type_name` | |

### 3.4 Status Values Used

| Value | Meaning | Used In |
|-------|---------|---------|
| `'alive'` | Animal currently in zoo | `animals.status`, all list queries filter on this |
| `'deceased'` | Animal has died | Set by `recordDeath()`, `AnimalDAO.recordDeath()` |
| `'transferred'` | Animal moved to another facility | Set by `recordTransfer()`, `AnimalDAO.recordTransfer()` |

---

## 4. Proposed UI Redesign — Animal Management

### 4.1 Visual Style Specifications (Approved ZAMSDB Soft-Light)

| Token | Value | Usage |
|-------|-------|-------|
| Canvas | `#F5F6F4` | Window/content background |
| Surface | `#FFFFFF` | Cards, panels, table backgrounds |
| Soft Sage | `#6B8E6B` | Primary buttons, active states |
| Sage Hover | `#5A7A5A` | Button hover |
| Muted Blue | `#4A6B82` | Secondary buttons, links |
| Primary Text | `#242B26` | Headings, labels, body text |
| Secondary Text | `#5F6B62` | Helper text, captions, disabled text |
| Border | `#DCE2DC` | Input borders, dividers, card borders |
| Error | `#B84A4A` | Error messages, validation |

**Typography (Java 8 compatible system fonts):**
- Headings: `Tahoma` or `Segoe UI`, bold, 18–24pt
- Labels: `Tahoma` or `Segoe UI`, plain, 12pt
- Input fields: `Tahoma` or `Segoe UI`, plain, 12pt
- Table: `Tahoma` or `Segoe UI`, plain, 12pt
- Helper text: `Tahoma` or `Segoe UI`, plain, 10pt, `#5F6B62`

---

### 4.2 Proposed Form: Animal Management Dashboard

**File:** `DashboardForm.java` (redesigned, same class name)

**Layout:** `BorderLayout` with nested panels

**Sections:**

| Section | Component | Specifications |
|---------|-----------|----------------|
| Header | Title label | "Animal Management", 20pt bold, `#242B26` |
| Header | Subtitle | "Track and manage zoo animals", 12pt, `#5F6B62` |
| Toolbar | Search field | `JTextField`, placeholder "Search animals by name or type...", border `#DCE2DC` |
| Toolbar | Type filter | `JComboBox<String>` — "All Types" + list from `AnimalTypeDAO` |
| Toolbar | Status filter | `JComboBox<String>` — "All Statuses", "Alive", "Deceased", "Transferred" |
| Toolbar | Add button | `JButton` "+ Add Animal", background `#6B8E6B`, text `#FFFFFF` |
| Main | Animal table | `JTable`, columns: ID, Name, Type, Status, Arrival Date, Details; row selection; alternating row colors |
| Main | Status bar | Label showing "X animals found", `#5F6B62` |
| Side panel | Details card | Surface `#FFFFFF`, border `#DCE2DC`, shows selected animal's full details |
| Side panel | Actions | View / Edit / Record Death / Record Transfer buttons |

**Behavior:**
- Table loads all alive animals on open.
- Search filters by name (case-insensitive partial match).
- Type filter limits to selected animal type.
- Status filter toggles between alive/deceased/transferred/all.
- Row selection populates details card.
- Add button opens Add/Edit Animal form (modal dialog preferred).
- Edit button (enabled on selection) opens Add/Edit Animal form pre-filled.
- Record Death / Transfer buttons open date/reason dialogs (preserving existing `animal_died`/`animal_transferred` logic).

---

### 4.3 Proposed Form: Add / Edit Animal (Unified)

**File:** New `AddEditAnimalForm.java` OR modify `AddAnimalForm.java`

**Layout:** `GridBagLayout` or `GroupLayout`, single-column form, max width ~450px

**Fields (based on actual `animals` table columns — no invented fields):**

| Field | Component | Validation | DB Mapping |
|-------|-----------|------------|------------|
| Animal Name | `JTextField` | Required, 1–100 chars | `animals.name` |
| Animal Type | `JComboBox<String>` | Required, populated from `animal_types.type_name` | `animals.type_id` (lookup) |
| Arrival Date | `JTextField` with `YYYY-MM-DD` or 3 combo boxes (preserve existing) | Required, valid date | `animals.arrival_date` |
| Details | `JTextArea` (3 rows) | Optional | `animals.details` |

**Status field:** NOT exposed in UI. Status is always `'alive'` on insert (preserving existing behavior). Status changes only happen via Death/Transfer actions.

**Buttons:**
- "Save Animal" — primary, `#6B8E6B`
- "Cancel" — secondary, `#4A6B82` or outline

**Validation Rules (preserved from existing):**
- Animal name required.
- Animal type required (must exist in `animal_types`, or be created via `addAnimalWithType` logic).
- Arrival date required, valid `YYYY-MM-DD`.
- Details optional.

---

## 5. Current UI Problems — Consolidated

### Critical Bugs

| # | Location | Problem | Impact |
|---|----------|---------|--------|
| 1 | `AddAnimalForm.saveAnimal()` lines 157–178 | Double-insert when animal type doesn't exist; first insert binds string to INT column | Data corruption / SQLException |
| 2 | `AddAnimalForm.saveAnimal()` line 171 | Second INSERT omits `status` column | Relies on DB default; inconsistent |
| 3 | `DashboardForm.setupAnimalsTable()` vs `loadAnimalsIntoTable()` | Table model column mismatch (`["ANIMAL","NAME","DATE ARRIVE"]` vs `["ID","Name","Type","Status","Arrival Date"]`) | Table displays wrong columns |
| 4 | `DashboardForm.showSelectedAnimalDetails()` | Queries by `name + type_name` (non-unique) | May show wrong animal details |
| 5 | `guestdashboard.searchAnimals()` | Checks `"Item 1"` sentinel instead of `"All Animals"` | Search/filter broken after combo repopulation |

### Architectural Issues

| # | Location | Problem | Impact |
|---|----------|---------|--------|
| 6 | `DashboardForm` | Uses direct JDBC instead of `AnimalDAO` | Duplicated data access logic, bypasses DAO layer |
| 7 | `AddAnimalForm` | Uses direct JDBC instead of `AnimalDAO` | Bypasses `addAnimalWithType()` transaction safety |
| 8 | Entire app | No `EditAnimalForm` or update method in `AnimalDAO` | Animals cannot be edited after creation |
| 9 | Entire app | No dedicated `AnimalDetailsView` | Details crammed into `JTextArea` |
| 10 | `AddAnimalForm` | `animal_type` is free-text `JTextField` | No referential integrity guidance; typos create duplicate types |

### UX / Visual Issues

| # | Location | Problem | Impact |
|---|----------|---------|--------|
| 11 | `AddAnimalForm` | Date via 3 separate combo boxes | Poor UX; error-prone |
| 12 | `DashboardForm` | Title says "ZOO TRACKER SYSTEM" | Branding inconsistency |
| 13 | `DashboardForm` | No status filter in table | Can only view alive animals easily |
| 14 | `AboutSystemForm` | `backMouseClicked` opens `DashboardForm()` with no userId | Loses authenticated user context |
| 15 | All forms | NetBeans GroupLayout with hardcoded colors | Does not match approved soft-light palette |

**Mode handling:**
- **Add mode:** All fields empty, "Save Animal" inserts new record.
- **Edit mode:** Fields pre-filled from selected `Animal` object, "Save Animal" updates record (requires DAO update method — currently missing from `AnimalDAO`, see Section 6).

---

### 4.4 Proposed Form: Guest Animal Dashboard (`guestdashboard`)

**Minimal visual changes only — preserve read-only nature:**
- Apply color palette (`#F5F6F4` canvas, `#6B8E6B` accents).
- Fix `"Item 1"` sentinel → use `"All Animals"`.
- Improve table styling (borders, padding, header background).
- Keep `JTextArea` details panel.

---

## 6. Data Source Mapping (No Database Changes)

| UI Element | Source | DAO Method | Table / Column |
|------------|--------|------------|----------------|
| Animal table rows | `AnimalDAO.getAllAnimals()` | `getAllAnimals()` | `animals` JOIN `animal_types` |
| Type filter dropdown | `AnimalTypeDAO.getAllTypeNames()` | `getAllTypeNames()` | `animal_types.type_name` |
| Search results | `AnimalDAO.getAnimalsByTypeName()` | `getAnimalsByTypeName()` | `animals`, `animal_types` |
| Animal details | `AnimalDAO.getAnimalById()` | `getAnimalById()` | `animals.id` |
| Add animal | `AnimalDAO.addAnimal()` or `addAnimalWithType()` | `addAnimalWithType()` | `animals`, `animal_types` |
| Record death | `AnimalDAO.recordDeath()` | `recordDeath()` | `animals.status`, `animal_died` |
| Record transfer | `AnimalDAO.recordTransfer()` | `recordTransfer()` | `animals.status`, `animal_transferred` |

**No new database columns or tables are required for Stage 1.**

---

## 7. Known Dependencies

- `DbConnection.getConnection()` — MySQL `zams_db`, default `root`/`root`
- `PasswordUtil` — not used in animal module (auth only)
- `AnimalDAO` — primary data access for animals (underused by UI)
- `AnimalTypeDAO` — lookup for animal types
- `mysql-connector-j` — bundled in `dist/lib/`
- NetBeans `.form` files — all UI forms are GUI Builder managed

---

## 8. Implementation Order (Recommended)

| Priority | Task |
|----------|------|
| 1 | Fix `AddAnimalForm.saveAnimal()` double-insert bug |
| 2 | Fix `DashboardForm` table model column mismatch |
| 3 | Fix `DashboardForm.showSelectedAnimalDetails()` to query by `id` |
| 4 | Fix `guestdashboard` `"Item 1"` sentinel |
| 5 | Create `AddEditAnimalForm` (unified add/edit) with proper validation |
| 6 | Add `updateAnimal()` method to `AnimalDAO` |
| 7 | Redesign `DashboardForm` visual layout with approved color palette |
| 8 | Redesign `AddEditAnimalForm` visual layout with approved color palette |
| 9 | Update `guestdashboard` visual layout (minor) |
| 10 | Update navigation to pass `userId` correctly between forms |

---

## 9. Testing Checklist

### Functional Tests
- [ ] Add new animal with existing type → record inserted, status = 'alive'
- [ ] Add new animal with new type → type auto-created, animal inserted (single record only)
- [ ] Add animal with missing name → validation error shown
- [ ] Add animal with invalid date → validation error shown
- [ ] Edit existing animal (once implemented) → record updated
- [ ] Search animals by name → filtered results
- [ ] Filter by animal type → filtered results
- [ ] Filter by status → shows deceased/transferred animals
- [ ] Record death → status changes to 'deceased', row appears in `animal_died`
- [ ] Record transfer → status changes to 'transferred', row appears in `animal_transferred`
- [ ] Guest dashboard → read-only, no add/edit buttons

### Visual Tests
- [ ] Canvas background = `#F5F6F4`
- [ ] Primary buttons = `#6B8E6B`, hover = `#5A7A5A`
- [ ] Primary text = `#242B26`, secondary = `#5F6B62`
- [ ] Borders = `#DCE2DC`
- [ ] Error text = `#B84A4A`
- [ ] Table has alternating row colors or clear borders
- [ ] All text readable at 12pt on surface `#FFFFFF`

### Edge Cases
- [ ] Duplicate animal names allowed (no uniqueness constraint in code)
- [ ] Animal type with special characters
- [ ] Very long details text
- [ ] Null details (empty `JTextArea`)
- [ ] Database connection failure → error dialog shown

---

## 10. Stage 1 Scope Boundary

**Included:**
- Animal Management Dashboard redesign
- Add/Edit Animal form redesign
- Guest dashboard minor fixes
- Bug fixes in `AddAnimalForm` and `DashboardForm` data access

**Excluded (Stage 2+):**
- Animal History (death/transfer history viewing) — `AnimalHistoryForm`
- Enclosure management — `EnclosureDAO` exists but no UI
- User management UI changes
- Database schema changes
- New DAO methods beyond `updateAnimal()`

---

**End of Stage 1 Blueprint.**  
No source code, `.form`, configuration, or database files have been modified.  
Awaiting approval before proceeding to implementation.