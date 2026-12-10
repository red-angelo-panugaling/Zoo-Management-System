package zams_ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

public final class ZamsTheme {

    public static final Color PRIMARY = new Color(0x31, 0x5C, 0x45);
    public static final Color PRIMARY_HOVER = new Color(0x27, 0x4A, 0x37);
    public static final Color SECONDARY_ACCENT = new Color(0x6F, 0x8F, 0x58);
    public static final Color CANVAS = new Color(0xF7, 0xF6, 0xEF);
    public static final Color SECONDARY_BACKGROUND = new Color(0xE8, 0xE2, 0xD2);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(0x26, 0x33, 0x2B);
    public static final Color TEXT_SECONDARY = new Color(0x65, 0x71, 0x68);
    public static final Color BORDER = new Color(0xDC, 0xE2, 0xDC);
    public static final Color SUCCESS = new Color(0x54, 0x84, 0x5B);
    public static final Color ERROR = new Color(0xB8, 0x4A, 0x4A);
    public static final Color WARNING = new Color(0xB5, 0x8A, 0x42);
    public static final Color INFORMATION = new Color(0x4A, 0x6B, 0x82);

    public static final Font PAGE_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font SECTION_TITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font BUTTON = new Font("Segoe UI", Font.BOLD, 12);

    public static final int SPACE_4 = 4;
    public static final int SPACE_8 = 8;
    public static final int SPACE_12 = 12;
    public static final int SPACE_16 = 16;
    public static final int SPACE_20 = 20;
    public static final int SPACE_24 = 24;

    private ZamsTheme() {
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(SPACE_16, SPACE_16, SPACE_16, SPACE_16));
    }

    public static Border inputBorder(Color line) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(line, 1),
                BorderFactory.createEmptyBorder(SPACE_8, SPACE_12, SPACE_8, SPACE_12));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE);
        field.setBorder(inputBorder(BORDER));
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(SURFACE);
        combo.setBorder(inputBorder(BORDER));
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
        button.setBorder(BorderFactory.createEmptyBorder(SPACE_8, SPACE_16, SPACE_8, SPACE_16));
        button.setFocusPainted(false);
        button.setOpaque(true);
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON);
        button.setForeground(TEXT_PRIMARY);
        button.setBackground(SURFACE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(SPACE_8, SPACE_16, SPACE_8, SPACE_16)));
        button.setFocusPainted(false);
        button.setOpaque(true);
        return button;
    }

    public static void styleTable(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0xEF, 0xF0, 0xE9));
        header.setForeground(TEXT_PRIMARY);
        header.setFont(LABEL);
        table.setFont(BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setRowHeight(34);
        table.setSelectionBackground(new Color(0xE8, 0xEE, 0xE4));
        table.setSelectionForeground(TEXT_PRIMARY);
    }

    public static Icon navigationIcon(final int iconType) {
        return new Icon() {
            public int getIconWidth() {
                return 18;
            }

            public int getIconHeight() {
                return 18;
            }

            public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.6f));

                switch (iconType) {
                    case 0:
                        g2.drawRect(x + 3, y + 3, 12, 12);
                        g2.drawLine(x + 9, y + 3, x + 9, y + 15);
                        g2.drawLine(x + 3, y + 9, x + 15, y + 9);
                        break;
                    case 1:
                        g2.drawRect(x + 3, y + 5, 12, 10);
                        g2.drawLine(x + 6, y + 9, x + 12, y + 9);
                        g2.drawLine(x + 6, y + 12, x + 12, y + 12);
                        break;
                    case 2:
                        g2.drawLine(x + 3, y + 13, x + 15, y + 13);
                        g2.drawRect(x + 5, y + 4, 8, 9);
                        g2.drawLine(x + 9, y + 1, x + 9, y + 4);
                        break;
                    case 3:
                        g2.drawOval(x + 4, y + 3, 10, 10);
                        g2.drawLine(x + 9, y + 13, x + 9, y + 16);
                        g2.drawLine(x + 6, y + 16, x + 12, y + 16);
                        break;
                    default:
                        g2.drawLine(x + 4, y + 9, x + 13, y + 9);
                        g2.drawPolyline(new int[]{x + 10, x + 14, x + 10},
                                new int[]{y + 5, y + 9, y + 13}, 3);
                        break;
                }
                g2.dispose();
            }
        };
    }
}
