package pbo.dimsum.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class UiTheme {
                                                                                                                          // Hex warna
    public static final Color BG_DARK = new Color(0, 43, 54);                     // #002B36
    public static final Color BG_SURFACE = new Color(7, 54, 66);              // #073642
    public static final Color BG_LOCKED = new Color(0, 31, 39);                // #001F27
    public static final Color BORDER_COLOR = new Color(88, 110, 117);  // #586E75
    public static final Color FG_BRIGHT = new Color(238, 232, 213);         // #EEE8D5
    public static final Color FG_PRIMARY = new Color(147, 161, 161);       // #93A1A1
    public static final Color FG_MUTED = new Color(88, 110, 117);            // #586E75
    public static final Color ACCENT_BLUE = new Color(38, 139, 210);      // #268BD2
    public static final Color ACCENT_CYAN = new Color(42, 161, 152);      // #2AA198
    public static final Color ACCENT_GREEN = new Color(133, 153, 0);     // #859900
    public static final Color ACCENT_YELLOW = new Color(181, 137, 0);   // #B58900
    public static final Color ACCENT_RED = new Color(220, 50, 47);          // #DC322F

    public static final Font FONT_UI = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 11);

    private UiTheme() {
    }

    public static void styleContainer(Container container) {
        container.setBackground(BG_DARK);
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel lbl) {
                lbl.setForeground(FG_PRIMARY);
                lbl.setFont(FONT_UI);
            } else if (comp instanceof JPanel pnl) {
                styleContainer(pnl);
            }
        }
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(BG_SURFACE);
        combo.setForeground(FG_BRIGHT);
        combo.setFont(FONT_UI);
        combo.setBorder(BorderFactory.createLineBorder(ACCENT_CYAN, 1));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? ACCENT_BLUE : BG_SURFACE);
                setForeground(isSelected ? Color.WHITE : FG_BRIGHT);
                setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
                return this;
            }
        });
    }

    public static void styleInput(JComponent field, boolean editable) {
        field.setFont(FONT_UI);
        if (editable) {
            field.setBackground(BG_SURFACE);
            field.setForeground(FG_BRIGHT);
            if (field instanceof JTextField tf) {
                tf.setCaretColor(ACCENT_CYAN);
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_CYAN, 1),
                        BorderFactory.createEmptyBorder(4, 7, 4, 7)
                ));
            } else if (field instanceof JComboBox<?> cb) {
                styleComboBox(cb);
            }
        } else {
            field.setBackground(BG_LOCKED);
            field.setForeground(FG_MUTED);
            if (field instanceof JTextField tf) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(35, 55, 62), 1),
                        BorderFactory.createEmptyBorder(4, 7, 4, 7)
                ));
            }
        }
    }

    public static void styleButton(JButton btn, Color accentColor) {
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(accentColor);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleNavButton(JButton btn, boolean active) {
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);

        if (!btn.isEnabled()) {
            btn.setBackground(BG_LOCKED);
            btn.setForeground(FG_MUTED);
            btn.setBorder(BorderFactory.createLineBorder(new Color(30, 50, 58), 1));
            btn.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        } else if (active) {
            btn.setBackground(ACCENT_BLUE);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(FG_BRIGHT, 1));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            btn.setBackground(BG_SURFACE);
            btn.setForeground(FG_BRIGHT);
            btn.setBorder(BorderFactory.createLineBorder(ACCENT_CYAN, 1));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setOpaque(true);
        scrollPane.setBackground(BG_DARK);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.getVerticalScrollBar().setUI(createDarkScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(createDarkScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));

        JPanel corner = new JPanel();
        corner.setBackground(BG_DARK);
        scrollPane.setCorner(JScrollPane.LOWER_RIGHT_CORNER, corner);
    }

    private static BasicScrollBarUI createDarkScrollBarUI() {
        return new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = BORDER_COLOR;
                this.thumbDarkShadowColor = BG_SURFACE;
                this.thumbHighlightColor = ACCENT_CYAN;
                this.trackColor = BG_DARK;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                btn.setMinimumSize(new Dimension(0, 0));
                btn.setMaximumSize(new Dimension(0, 0));
                return btn;
            }
        };
    }

    public static void styleTable(JTable tabel, JScrollPane scrollPane) {
        tabel.setBackground(BG_DARK);
        tabel.setForeground(FG_PRIMARY);
        tabel.setSelectionBackground(ACCENT_BLUE);
        tabel.setSelectionForeground(Color.WHITE);
        tabel.setGridColor(BG_SURFACE);
        tabel.setRowHeight(26);
        tabel.setFont(FONT_UI);

        JTableHeader header = tabel.getTableHeader();
        header.setBackground(BG_SURFACE);
        header.setForeground(ACCENT_CYAN);
        header.setFont(FONT_BOLD);
        header.setReorderingAllowed(false);

        styleScrollPane(scrollPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String colName = table.getColumnName(column).toLowerCase();
                setHorizontalAlignment((colName.contains("stok") || colName.contains("jumlah"))
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_DARK : BG_SURFACE);
                    c.setForeground(FG_PRIMARY);
                    if (colName.contains("stok") && value instanceof Number num && num.intValue() <= 5) {
                        c.setForeground(ACCENT_RED);
                        setFont(FONT_BOLD);
                    }
                }
                return c;
            }
        };

        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    public static Border createTitledDarkBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                title,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                FONT_BOLD,
                ACCENT_CYAN
        );
    }
}
