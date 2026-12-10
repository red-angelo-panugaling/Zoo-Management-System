# Stage 1: Animal History Inspection and UI/UX Redesign Blueprint

- **Project**: ZAMSDB (`ZAMS` - Zoo Animal Management System)
- **Target Form**: `src/zams_ui/AnimalHistoryForm.java`
- **Companion GUI File**: `src/zams_ui/AnimalHistoryForm.form`
- **Supporting Classes**: `AnimalHistoryDAO`, `AnimalHistory`, `DeathRecordDAO`, `DeathRecord`, `TransferRecordDAO`, `TransferRecord`
- **Technology**: Java 8, Java Swing `JFrame`, NetBeans 8.2 GUI Builder
- **Status**: Planning only - no implementation or database changes

## 1. Existing Form Inspection

### 1.1 Component Structure

`AnimalHistoryForm` is a `JFrame` with a bright-green legacy layout:

```text
AnimalHistoryForm (JFrame)
  + jPanel1
      + back button
      + jPanel2 (legacy title panel)
      |   + ANIMAL HISTORY title
      + DiedPanel
      |   + DiedRefresh button
      |   + Death history JTable
      + TransferredPanel
      |   + TransRefresh button
      |   + Transfer history JTable
      + DELETE button
```

The form uses NetBeans `GroupLayout`, and both event types are always displayed in separate panels. The frame uses `EXIT_ON_CLOSE`, while child forms normally return by constructing a new dashboard and disposing themselves.

### 1.2 Existing Navigation

The dashboard's **Animal History** button opens `AnimalHistoryForm(currentUserId, currentUsername)` and disposes `DashboardForm`. Back navigation constructs a new dashboard with the preserved user ID and username. This connection is defined in `DashboardForm.java`.

### 1.3 Existing Interactions

- Loads all death records into the top table on construction.
- Loads all transfer records into the bottom table on construction.
- Refreshes each table independently.
- Allows selecting one row in one table at a time.
- Deletes the selected history row after a confirmation dialog.
- Returns to `DashboardForm`.
- Refresh and delete controls use `mouseClicked` handlers, with no keyboard-friendly `ActionListener` implementation.

## 2. Existing Functionality and Data Mapping

### 2.1 Death Records

`AnimalHistoryDAO.getDiedAnimals()` retrieves:

```sql
SELECT d.id, d.animal_id, t.type_name, a.name, a.arrival_date,
       d.death_date, d.cause
FROM animal_died d
JOIN animals a ON d.animal_id = a.id
JOIN animal_types t ON a.type_id = t.id
ORDER BY d.death_date DESC, d.id DESC
```

The current death table displays:

| Column | Model Source | Database Column |
|---|---|---|
| ID | `AnimalHistory.id` | `animal_died.id` |
| ANIMAL | `AnimalHistory.animalType` | `animal_types.type_name` |
| NAME | `AnimalHistory.animalName` | `animals.name` |
| ARRIVE | `AnimalHistory.arriveDate` | `animals.arrival_date` |
| DIED | `AnimalHistory.date` | `animal_died.death_date` |
| REASON | `AnimalHistory.reason` | `animal_died.cause` |

Death insertion is performed transactionally by `AnimalDAO.recordDeath()`:

1. Update `animals.status = 'deceased'` where the animal is currently alive.
2. Insert `animal_id`, `death_date`, and `cause` into `animal_died`.

`DeathRecordDAO` delegates creation to `AnimalDAO.recordDeath()`. It exposes read methods by wrapping `AnimalHistoryDAO.getDiedAnimals()`, but no edit or update method exists.

### 2.2 Transfer Records

`AnimalHistoryDAO.getTransferredAnimals()` retrieves:

```sql
SELECT tr.id, tr.animal_id, t.type_name, a.name, a.arrival_date,
       tr.transfer_date, tr.destination, tr.reason
FROM animal_transferred tr
JOIN animals a ON tr.animal_id = a.id
JOIN animal_types t ON a.type_id = t.id
ORDER BY tr.transfer_date DESC, tr.id DESC
```

The current transfer table displays:

| Column | Model Source | Database Column |
|---|---|---|
| ID | `AnimalHistory.id` | `animal_transferred.id` |
| ANIMAL | `AnimalHistory.animalType` | `animal_types.type_name` |
| NAME | `AnimalHistory.animalName` | `animals.name` |
| ARRIVE | `AnimalHistory.arriveDate` | `animals.arrival_date` |
| TRANSFERRED | `AnimalHistory.date` | `animal_transferred.transfer_date` |
| PLACE | `AnimalHistory.place` | `animal_transferred.destination` |

Transfer insertion is performed transactionally by `AnimalDAO.recordTransfer()`:

1. Update `animals.status = 'transferred'` where the animal is currently alive.
2. Insert `animal_id`, `transfer_date`, `destination`, and `reason` into `animal_transferred`.

`TransferRecordDAO` delegates creation to `AnimalDAO.recordTransfer()` and retrieval to `AnimalHistoryDAO`. It provides one delete delegate to `AnimalHistoryDAO`, but no edit or update method exists.

### 2.3 Verified Database Fields

Read-only MySQL metadata confirms the relevant schema:

- `animal_died`: `id`, `animal_id`, `death_date`, `cause`, `notes`, `created_at`
- `animal_transferred`: `id`, `animal_id`, `transfer_date`, `destination`, `reason`, `created_at`
- `animals`: `id`, `name`, `type_id`, `arrival_date`, `status`, `details`, `created_at`
- Both history tables have `ON DELETE CASCADE` foreign keys referencing `animals.id`.

The existing history Java mapping does not retrieve `notes`, `created_at`, or transfer `created_at`. It also does not retrieve animal `details`. The proposed redesign must not add these fields unless the implementation intentionally extends the DAO and is separately approved.

### 2.4 Existing Edit and Delete Behavior

- Neither table uses editable cells.
- No history edit method exists.
- Physical deletion exists only for individual history rows:
  - `AnimalHistoryDAO.deleteDeathRecord(id)` -> `DELETE FROM animal_died WHERE id = ?`
  - `AnimalHistoryDAO.deleteTransferRecord(id)` -> `DELETE FROM animal_transferred WHERE id = ?`
- A combined delete button determines the selected table and then physically deletes that history record after confirmation.
- Deleting a history row does not delete or restore the associated animal row.
- Deleting an animal row would cascade-delete its history row because of `ON DELETE CASCADE`.

## 3. Current UI Problems

1. The bright neon-green canvas and panel colors conflict with the approved soft-light palette.
2. `Tahoma` mixed with lowercase legacy labels is inconsistent with the established `Segoe UI` redesign.
3. The title, two large panels, refresh controls, and delete button consume excessive vertical space.
4. The separate 119px and 127px tables are cramped and provide little room for readable names or details.
5. The UI has no search field, event filter, or date filter.
6. There are two independent event tables and refresh buttons rather than one consistent history view.
7. There is no row-details view or readable empty state.
8. The generic `DELETE` button creates a high-risk, ambiguous destructive action.
9. Selection is split across two tables, making delete behavior easy to misinterpret.
10. Buttons rely on `mouseClicked`, so keyboard activation is inconsistent.
11. The code has no result count, combined event indicator, or sort controls.
12. The `.form` uses placeholder table rows and separate legacy layout code that must remain compatible with NetBeans GUI Builder if Stage 2 implementation is approved.

## 4. Proposed UI Redesign

### 4.1 Recommended Layout

Use the simplest architecture: one table in a soft-light shell, with an event-type filter and search field. Keep death and transfer information separate by a readable event indicator rather than introducing two separate tables.

```text
+--------------------+--------------------------------------------------+
|  SIDEBAR (220px)   |  HEADER / PAGE TITLE                             |
|  ZAMS              |  Animal History                                  |
|  [Dashboard]       |  Review deceased and transferred animal records |
|  [Add Animal]      |  [Refresh]                                       |
|  [Animal History]  |                                                  |
|  [About System]    |  FILTER TOOLBAR                                  |
|                    |  Search [Animal / type]  Event [All | Died | ...]|
|                    |  From [date]  To [date]  [Clear]                 |
|                    +--------------------------------------------------+
|                    |  HISTORY TABLE                                   |
|                    |  Event | Record ID | Animal | Name | Arrival |   |
|                    |         Event Date | Details                    |
|                    |                                                  |
|                    |  Empty state / row count                         |
+--------------------+--------------------------------------------------+
```

A width of approximately `1120 x 700` px is consistent with the dashboard redesign direction.

### 4.2 Event-Type Filter

The simplest supported filter options are:

- **All History**
- **Death Records**
- **Transfer Records**

Death and transfer filters should control the currently loaded table and its result count. A separate combined table will not invent or merge database fields.

### 4.3 Search Field

Search should filter locally on currently returned records by:

- Animal name
- Animal type
- Destination, for transfer records
- Death cause, for death records

At Stage 2, search can be implemented with the existing records already loaded by `AnimalHistoryDAO`, avoiding any new DAO query.

### 4.4 Date Filter

Date filtering is supported for `death_date` and `transfer_date`. A date range is useful but should be an optional enhancement after core redesign. The existing Java code only displays both event dates as `yyyy-MM-dd`.

### 4.5 Recommended Table Columns

For the death view:

| Column |
|---|
| Event |
| Record ID |
| Animal Type |
| Animal Name |
| Arrival Date |
| Death Date |
| Cause |

For the transfer view:

| Column |
|---|
| Event |
| Record ID |
| Animal Type |
| Animal Name |
| Arrival Date |
| Transfer Date |
| Destination |
| Reason |

For the combined all-history view, the cleanest common columns are:

| Column |
|---|
| Event |
| Record ID |
| Animal Type |
| Animal Name |
| Arrival Date |
| Event Date |
| Details |

The Details column may display `cause` for death records and `destination + reason` for transfer records. Do not surface `notes`, `created_at`, or other fields unless the DAO is explicitly extended to support them.

## 5. Historical Record Details

A details dialog or right-side details panel is optional where a selected row is supported. It should show only verified fields:

### Common

- Animal record ID
- Animal name
- Animal type
- Arrival date
- Event type

### Death

- Death record ID
- Death date
- Cause

### Transfer

- Transfer record ID
- Transfer date
- Destination
- Reason

The following model fields must not be presented as database-backed details until implemented and verified:

- Authorized or recorded-by user
- Body disposition
- Detailed reason
- Record timestamps
- Database `notes`
- Animal details

The current `DeathRecord` and `TransferRecord` model classes contain fields for user attribution and timestamps, but the actual history tables and DAOs do not populate or join those fields.

## 6. Color and Typography

- Canvas: `#F5F6F4`
- Surface: `#FFFFFF`
- Primary sage: `#6B8E6B`
- Sage hover: `#5A7A5A`
- Muted blue: `#4A6B82`
- Primary text: `#242B26`
- Secondary text: `#5F6B62`
- Borders: `#DCE2DC`
- Error/destructive: `#B84A4A`
- Typography: Segoe UI
- Page title: 22-24pt, bold
- Section/table labels: 13-14pt, semibold
- Table body: 13pt
- Buttons: 12-13pt, semibold

Recommended event indicators:

- Death: muted error or neutral text/badge
- Transfer: muted blue badge
- Shared table selection: subtle sage highlight

## 7. Data Integrity and Safety Review

### 7.1 Existing Deletion Risk

The redesign must not make physical deletion more prominent or easier to trigger accidentally.

The current behavior is not a soft-delete or archive policy:

- Death deletion permanently removes the `animal_died` row.
- Transfer deletion permanently removes the `animal_transferred` row.
- Neither operation changes `animals.status`.
- The animal remains with its previous status and is not restored or reactivated.
- The combined delete button is ambiguous because it infers the event type from table selection.

### 7.2 Foreign Keys

Both history tables use `ON DELETE CASCADE` for `animal_id -> animals.id`. Deleting a live animal could remove associated history records even though no new void/archive policy is part of this redesign.

### 7.3 Stage 1 Safety Decision

Do not implement deletion, void, archive, or status restoration during Stage 2.

Preserve existing behavior only if explicitly approved later. If the deletion control is retained, implementation should:

- Disable the control when no row is selected.
- Keep the event type explicit.
- Require a two-step confirmation that names the record ID and event.
- Do not interpret an animal status change or add a restoration workflow.
- Keep the confirmation copy separate for death and transfer records.

Historical deletion should remain a controlled, secondary action. The redesign should not introduce a global "Clear All" action.

### 7.4 Conflict with the Approved Database Plan

The model classes contain possible future fields such as `recordedByUserId`, `authorizedByUserId`, `detailedReason`, `bodyDisposition`, and timestamps, but the actual database queries do not support those fields. These fields must be treated as unsupported, not visual placeholders.

The existing physical-delete design conflicts with a history-preservation expectation because it permanently removes audit records. Stage 1 documents this conflict only; it does not change the policy.

## 8. Implementation Order for Stage 2

1. Create an approved layout shell for `AnimalHistoryForm.java` and align `AnimalHistoryForm.form`.
2. Preserve the `(currentUserId, currentUsername)` session fields and dashboard navigation.
3. Replace legacy mouse-only handlers with standard `ActionListener` actions.
4. Keep `AnimalHistoryDAO.getDiedAnimals()` and `getTransferredAnimals()` as the data sources.
5. Introduce one combined table model or separate tab models based on implementation simplicity.
6. Add the event filter.
7. Add local search over loaded records.
8. Add the optional date range only after core filtering is verified.
9. Add a details view using only fields verified above.
10. Apply `#F5F6F4`, `#FFFFFF`, sage, blue, border, error, and Segoe UI styles.
11. Replace hardcoded/neon colors and cramped panels.
12. Preserve existing refresh behavior.
13. Leave physical delete behavior unchanged until a separate deletion-policy approval.

No changes should be made to any other form, DAO policy, database schema, or database record during Stage 2 unless explicitly approved.

## 9. Stage 1 Testing Checklist

- [ ] `AnimalHistoryForm.java` and `.form` open in NetBeans GUI Builder.
- [ ] Back navigation opens `DashboardForm` with the current session values.
- [ ] Death records load with the exact six current columns.
- [ ] Transfer records load with the exact six current columns.
- [ ] Death and transfer event dates display in `yyyy-MM-dd`.
- [ ] Search matches animal name and animal type.
- [ ] Transfer search optionally matches destination and reason.
- [ ] Death search optionally matches cause.
- [ ] All History, Death Records, and Transfer Records filters are accurate.
- [ ] Date range filtering is inclusive and does not alter database rows.
- [ ] A combined table preserves the source event type and record ID.
- [ ] Selecting a row shows only verified details.
- [ ] Empty-state text appears when no records match.
- [ ] Refresh re-loads the table without clearing session values.
- [ ] No edit controls are exposed.
- [ ] Existing delete behavior remains unavailable until separately approved or is visually secondary and explicitly confirmed.
- [ ] No DAO or schema policy is changed during redesign.
- [ ] The form compiles under Java 8.
- [ ] Keyboard Tab and Enter/Space activation work for navigation and actions.
