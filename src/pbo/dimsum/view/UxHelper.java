package pbo.dimsum.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import pbo.dimsum.config.Koneksi;

public final class UxHelper {

    private static final DefaultListModel<String> SHARED_QUERY_LOG = new DefaultListModel<>();

    static {
        Koneksi.setQueryListener(sql -> SwingUtilities.invokeLater(() -> {
            SHARED_QUERY_LOG.add(0, sql);
            if (SHARED_QUERY_LOG.size() > 50) {
                SHARED_QUERY_LOG.removeElementAt(SHARED_QUERY_LOG.size() - 1);
            }
        }));
    }

    private UxHelper() {
    }

    public static void bindEnterToAction(JTextField field, JButton targetButton, String tooltip) {
        field.setToolTipText(tooltip);
        field.addActionListener(e -> targetButton.doClick());
    }

    public static void bindLoginEnterFlow(JFrame frame, JTextField fieldUser, JPasswordField fieldPass, JButton btnLogin) {
        fieldUser.addActionListener(e -> fieldPass.requestFocus());
        fieldPass.addActionListener(e -> btnLogin.doClick());
        frame.getRootPane().setDefaultButton(btnLogin);
    }

    public static void lockTableEditing(JTable tabel) {
        tabel.setDefaultEditor(Object.class, null);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        if (tabel.getColumnModel().getColumnCount() > 0) {
            tabel.getColumnModel().getColumn(0).setPreferredWidth(65);
            tabel.getColumnModel().getColumn(0).setMaxWidth(95);
        }
    }

    public static void enableComboMarquee(JComboBox<?> combo) {
        final int[] offset = {0};
        final int[] pauseTicks = {8};
        final int maxChars = 28;

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? UiTheme.ACCENT_BLUE : UiTheme.BG_SURFACE);
                setForeground(isSelected ? Color.WHITE : UiTheme.FG_BRIGHT);
                setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));

                if (value != null) {
                    String fullText = value.toString();
                    if (index == -1 && !combo.isPopupVisible() && fullText.length() > maxChars) {
                        String padded = fullText + "   •   " + fullText;
                        int start = offset[0] % (fullText.length() + 7);
                        setText(padded.substring(start));
                    } else {
                        setText(fullText);
                    }
                }
                return this;
            }
        });

        combo.addActionListener(e -> {
            offset[0] = 0;
            pauseTicks[0] = 8;
            Object selected = combo.getSelectedItem();
            combo.setToolTipText(selected != null ? selected.toString() : null);
        });

        Timer timer = new Timer(180, e -> {
            if (!combo.isShowing() || combo.isPopupVisible()) {
                return;
            }
            Object selected = combo.getSelectedItem();
            if (selected != null && selected.toString().length() > maxChars) {
                if (pauseTicks[0] > 0) {
                    pauseTicks[0]--;
                } else {
                    offset[0]++;
                    combo.repaint();
                }
            }
        });
        timer.start();
    }

    public static JPanel createSqlLogPanel() {
        JPanel panelKanan = new JPanel(new BorderLayout(0, 6));
        panelKanan.setBackground(UiTheme.BG_DARK);
        panelKanan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, UiTheme.BORDER_COLOR),
                new EmptyBorder(0, 16, 0, 0)
        ));

        JList<String> listLog = new JList<>(SHARED_QUERY_LOG);
        listLog.setFont(UiTheme.FONT_MONO);
        listLog.setBackground(UiTheme.BG_SURFACE);
        listLog.setForeground(UiTheme.ACCENT_GREEN);
        listLog.setSelectionBackground(UiTheme.ACCENT_BLUE);
        listLog.setSelectionForeground(Color.WHITE);

        JScrollPane scrollLog = new JScrollPane(listLog);
        UiTheme.styleScrollPane(scrollLog);
        scrollLog.getViewport().setBackground(UiTheme.BG_SURFACE);
        scrollLog.setBorder(UiTheme.createTitledDarkBorder("Live SQL Query Log (JDBC / PreparedStatement)"));
        scrollLog.setPreferredSize(new Dimension(0, 115));

        JButton btnClearLog = new JButton("Bersihkan Log");
        UiTheme.styleButton(btnClearLog, UiTheme.BG_SURFACE);
        btnClearLog.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)
        ));
        btnClearLog.setBorderPainted(true);
        btnClearLog.setFont(UiTheme.FONT_MONO);
        btnClearLog.addActionListener(e -> SHARED_QUERY_LOG.clear());

        JPanel footerLog = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerLog.setBackground(UiTheme.BG_DARK);
        footerLog.add(btnClearLog);

        panelKanan.add(scrollLog, BorderLayout.CENTER);
        panelKanan.add(footerLog, BorderLayout.SOUTH);
        return panelKanan;
    }
}
