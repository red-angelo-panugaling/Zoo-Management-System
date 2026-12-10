package zams_ui;

import zams_model.Animal;
import zams_model.AnimalDAO;
import zams_model.AnimalTypeDAO;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Painter;
import javax.swing.UIDefaults;
import javax.swing.UIManager;

public class AddEditAnimalForm extends javax.swing.JFrame {

    private static final Color BG_CANVAS = new Color(0xF5, 0xF6, 0xF4);
    private static final Color BG_CARD = new Color(0xFF, 0xFF, 0xFF);
    private static final Color BG_SUBTLE = new Color(0xEB, 0xF1, 0xEA);
    private static final Color ACCENT_SAGE = new Color(0x6B, 0x8E, 0x6B);
    private static final Color ACCENT_SAGE_HOVER = new Color(0x5A, 0x7A, 0x5A);
    private static final Color TEXT_PRIMARY = new Color(0x24, 0x2B, 0x26);
    private static final Color TEXT_SECONDARY = new Color(0x5F, 0x6B, 0x62);
    private static final Color BORDER_NEUTRAL = new Color(0xDC, 0xE2, 0xDC);

    private final int currentUserId;
    private final String currentUsername;
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final AnimalTypeDAO animalTypeDAO = new AnimalTypeDAO();

    private boolean editMode = false;
    private int editingAnimalId = 0;
    private boolean submissionInProgress = false;

    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JButton back;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JButton Save;
    private javax.swing.JButton Clear;
    private javax.swing.JComboBox<String> animal_type;
    private javax.swing.JTextField Name;
    private javax.swing.JTextArea Details;
    private javax.swing.JComboBox<String> Day;
    private javax.swing.JComboBox<String> Month;
    private javax.swing.JComboBox<String> Year;
    private javax.swing.JTextField animal_id;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPaneDetails;

    public AddEditAnimalForm(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = (username != null && !username.trim().isEmpty()) ? username.trim() : "User";
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Add New Animal");
        applyModernStyling();
        initializeDateComboBoxes();
        populateAnimalTypeCombo();
        setCurrentDate();
        Name.requestFocus();
    }

    public AddEditAnimalForm(int userId) {
        this(userId, "");
    }

    public AddEditAnimalForm() {
        this(0, "Guest");
    }

    public AddEditAnimalForm(int userId, String username, Animal animal) {
        this(userId, username);
        if (animal == null) {
            return;
        }
        editMode = true;
        editingAnimalId = animal.getId();
        setTitle("Edit Animal");

        Name.setText(animal.getName());
        if (animal.getDetails() != null) {
            Details.setText(animal.getDetails());
        }
        String typeName = animal.getAnimalTypeName();
        if (typeName != null) {
            for (int i = 0; i < animal_type.getItemCount(); i++) {
                if (typeName.equals(animal_type.getItemAt(i))) {
                    animal_type.setSelectedIndex(i);
                    break;
                }
            }
        }
        if (animal.getDateArrived() != null) {
            LocalDate ld = animal.getDateArrived().toInstant()
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            setDateSelection(ld);
        }

        Save.setText("Update Animal");
        jLabel1.setText("Edit Animal");
    }

    private void applyModernStyling() {
        getContentPane().setBackground(BG_CANVAS);
        jPanel1.setBackground(BG_CANVAS);
        jPanel1.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));

        jPanel2.setBackground(ACCENT_SAGE);
        jPanel2.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 20));
        jLabel1.setForeground(Color.WHITE);

        back.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        back.setForeground(TEXT_PRIMARY);
        back.setBackground(BG_CARD);
        back.setFocusPainted(false);
        back.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        styleHover(back, BG_SUBTLE, BG_CARD);

        jPanel3.setBackground(BG_CARD);
        jPanel3.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 13);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 13);

        jLabel2.setFont(labelFont);
        jLabel2.setForeground(TEXT_PRIMARY);
        jLabel3.setFont(labelFont);
        jLabel3.setForeground(TEXT_PRIMARY);
        jLabel4.setFont(labelFont);
        jLabel4.setForeground(TEXT_PRIMARY);
        jLabel5.setFont(labelFont);
        jLabel5.setForeground(TEXT_PRIMARY);

        Name.setFont(inputFont);
        Name.setForeground(TEXT_PRIMARY);
        Name.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        Details.setFont(inputFont);
        Details.setForeground(TEXT_PRIMARY);
        Details.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        Save.setFont(new Font("Segoe UI", Font.BOLD, 13));
        Save.setForeground(Color.WHITE);
        Save.setBackground(ACCENT_SAGE);
        Save.setFocusPainted(false);
        Save.setBorderPainted(false);
        Save.setOpaque(true);
        Save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        applyNimbusSolidButtonPainter(Save, 6);
        styleHover(Save, ACCENT_SAGE_HOVER, ACCENT_SAGE);

        Clear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        Clear.setForeground(TEXT_PRIMARY);
        Clear.setBackground(BG_CARD);
        Clear.setFocusPainted(false);
        Clear.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        Clear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        styleHover(Clear, BG_SUBTLE, BG_CARD);

        animal_id.setEditable(false);
        animal_id.setVisible(false);
        jLabel6.setVisible(false);

        styleCombo(animal_type);
        styleCombo(Day);
        styleCombo(Month);
        styleCombo(Year);
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(BG_CARD);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NEUTRAL, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.setEditable(false);
    }

    private void styleHover(JButton button, Color hoverBg, Color baseBg) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseBg);
            }
        });
    }

    private boolean isNimbusLookAndFeel() {
        return UIManager.getLookAndFeel() != null
                && "Nimbus".equals(UIManager.getLookAndFeel().getName());
    }

    private void applyNimbusSolidButtonPainter(JButton button, final int radius) {
        if (!isNimbusLookAndFeel()) {
            return;
        }
        Painter<JComponent> painter = new Painter<JComponent>() {
            @Override
            public void paint(java.awt.Graphics2D g, JComponent c, int width, int height) {
                g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(c.getBackground());
                g.fillRoundRect(0, 0, width, height, radius, radius);
            }
        };
        UIDefaults defaults = new UIDefaults();
        String[] states = {
            "Enabled", "Focused", "MouseOver", "Focused+MouseOver",
            "Pressed", "Focused+Pressed", "Default", "Default+Focused",
            "Default+MouseOver", "Default+Focused+MouseOver",
            "Default+Pressed", "Default+Focused+Pressed"
        };
        for (String state : states) {
            defaults.put("Button[" + state + "].backgroundPainter", painter);
        }
        button.putClientProperty("Nimbus.Overrides", defaults);
        button.putClientProperty("Nimbus.Overrides.InheritDefaults", Boolean.TRUE);
    }

    private void initializeDateComboBoxes() {
        Day.removeAllItems();
        Day.addItem("DAY");
        for (int i = 1; i <= 31; i++) {
            Day.addItem(String.format("%02d", i));
        }

        Month.removeAllItems();
        Month.addItem("MONTH");
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                          "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        for (String month : months) {
            Month.addItem(month);
        }

        Year.removeAllItems();
        Year.addItem("YEAR");
        int currentYear = LocalDate.now().getYear();
        for (int i = 1990; i <= currentYear + 10; i++) {
            Year.addItem(String.valueOf(i));
        }
    }

    private void setCurrentDate() {
        LocalDate today = LocalDate.now();
        setDateSelection(today);
    }

    private void setDateSelection(LocalDate ld) {
        String dayStr = String.format("%02d", ld.getDayOfMonth());
        for (int i = 0; i < Day.getItemCount(); i++) {
            if (Day.getItemAt(i).equals(dayStr)) {
                Day.setSelectedIndex(i);
                break;
            }
        }

        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                              "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        String monthStr = monthNames[ld.getMonthValue() - 1];
        for (int i = 0; i < Month.getItemCount(); i++) {
            if (Month.getItemAt(i).equals(monthStr)) {
                Month.setSelectedIndex(i);
                break;
            }
        }

        String yearStr = String.valueOf(ld.getYear());
        for (int i = 0; i < Year.getItemCount(); i++) {
            if (Year.getItemAt(i).equals(yearStr)) {
                Year.setSelectedIndex(i);
                break;
            }
        }
    }

    private LocalDate getSelectedLocalDate() {
        String day = (String) Day.getSelectedItem();
        String month = (String) Month.getSelectedItem();
        String year = (String) Year.getSelectedItem();

        if (day == null || month == null || year == null ||
            "DAY".equals(day) || "MONTH".equals(month) || "YEAR".equals(year)) {
            return null;
        }

        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                          "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        int monthNum = 0;
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(month)) {
                monthNum = i + 1;
                break;
            }
        }
        if (monthNum == 0) {
            return null;
        }

        try {
            return LocalDate.of(Integer.parseInt(year), monthNum, Integer.parseInt(day));
        } catch (NumberFormatException | DateTimeException e) {
            return null;
        }
    }

    private void populateAnimalTypeCombo() {
        animal_type.removeAllItems();
        animal_type.addItem("-- Select Animal Type --");
        for (String typeName : animalTypeDAO.getAllTypeNames()) {
            animal_type.addItem(typeName);
        }
    }

    private void saveAnimal() {
        if (submissionInProgress) {
            return;
        }
        String animalType = (String) animal_type.getSelectedItem();
        String animalName = Name.getText().trim();
        String details = Details.getText().trim();

        if (animalType == null || animalType.isEmpty()
                || "-- Select Animal Type --".equals(animalType)) {
            JOptionPane.showMessageDialog(this,
                    "Please select an animal type!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            animal_type.requestFocus();
            return;
        }

        if (animalName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter an animal name!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            Name.requestFocus();
            return;
        }
        if (animalName.length() > 100) {
            JOptionPane.showMessageDialog(this,
                    "Animal name must not exceed 100 characters.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            Name.requestFocus();
            return;
        }
        if (details.length() > 45) {
            JOptionPane.showMessageDialog(this,
                    "Animal details must not exceed 45 characters.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            Details.requestFocus();
            return;
        }

        LocalDate arrivalDate = getSelectedLocalDate();
        if (arrivalDate == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a valid calendar date!",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            Day.requestFocus();
            return;
        }

        try {
            submissionInProgress = true;
            Save.setEnabled(false);
            boolean success;
            if (editMode) {
                int typeId = resolveTypeId(animalType);
                success = animalDAO.updateAnimal(
                        editingAnimalId, typeId, animalName,
                        Date.valueOf(arrivalDate), details);
                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "Animal updated successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to update animal.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                success = animalDAO.addAnimalWithType(
                        animalType, animalName, Date.valueOf(arrivalDate), details);
                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "Animal added successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to add animal.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            submissionInProgress = false;
            Save.setEnabled(true);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        back = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        Save = new javax.swing.JButton();
        Clear = new javax.swing.JButton();
        Details = new javax.swing.JTextArea();
        jScrollPaneDetails = new javax.swing.JScrollPane();
        animal_type = new javax.swing.JComboBox<>();
        Name = new javax.swing.JTextField();
        Day = new javax.swing.JComboBox<>();
        Month = new javax.swing.JComboBox<>();
        Year = new javax.swing.JComboBox<>();
        animal_id = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Add New Animal");
        setMinimumSize(new java.awt.Dimension(620, 560));
        setPreferredSize(new java.awt.Dimension(620, 560));

        jPanel1.setBackground(new java.awt.Color(245, 246, 244));

        jPanel2.setBackground(new java.awt.Color(107, 142, 107));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Add New Animal");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        back.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        back.setText("Back");
        back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backActionPerformed(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel2.setText("ANIMAL TYPE *:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel3.setText("ANIMAL NAME *:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel4.setText("ARRIVAL DATE *:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel5.setText("DETAILS :");


        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap(20, 20)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jLabel4)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel6)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(animal_id, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                    .addComponent(animal_type, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Name)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(Day, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Month, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(Year, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPaneDetails, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE))
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(Clear, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(Save, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, 20))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(animal_id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(animal_type, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Name, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Day, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Month, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Year, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jScrollPaneDetails, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Clear, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Save, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        Save.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        Save.setText("Save Animal");
        Save.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveAnimal();
            }
        });
        Clear.setFont(new java.awt.Font("Segoe UI", 1, 13));
        Clear.setText("Clear");
        Clear.setFocusPainted(false);
        Clear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearForm();
            }
        });

        Details.setColumns(20);
        Details.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        Details.setRows(3);
        jScrollPaneDetails.setViewportView(Details);

        animal_type.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        Name.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        Day.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        Month.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        Year.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        animal_id.setEditable(false);

        jLabel6.setText("jLabel6");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(back)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(back)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
        setLocationRelativeTo(null);
    }

    private int resolveTypeId(String typeName) {
        return animalTypeDAO.getAnimalTypeByName(typeName);
    }

    private void clearForm() {
        animal_type.setSelectedIndex(0);
        Name.setText("");
        Details.setText("");
        setCurrentDate();
        Name.requestFocus();
    }

    private void backActionPerformed(java.awt.event.ActionEvent evt) {
        DashboardForm dashboard = new DashboardForm(currentUserId, currentUsername);
        dashboard.setVisible(true);
        this.dispose();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException |
                 IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AddEditAnimalForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AddEditAnimalForm().setVisible(true);
            }
        });
    }
}