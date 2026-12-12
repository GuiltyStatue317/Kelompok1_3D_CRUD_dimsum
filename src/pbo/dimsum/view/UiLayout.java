package pbo.dimsum.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class UiLayout {

    private UiLayout() {
    }

    public static void setupFrame(JFrame frame, String judul, int lebar, int tinggi, int closeOp, boolean resizable) {
        frame.setTitle(judul);
        frame.setSize(lebar, tinggi);
        frame.setMinimumSize(new Dimension(lebar, tinggi));
        frame.setDefaultCloseOperation(closeOp);
        frame.setLocationRelativeTo(null);
        frame.setResizable(resizable);
    }

    public static void buildLoginLayout(JFrame frame, JTextField fieldUser, JPasswordField fieldPass, JButton btnLogin) {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(UiTheme.BG_DARK);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel labelJudul = new JLabel("DAPUR DIMSUM", SwingConstants.CENTER);
        labelJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        labelJudul.setForeground(UiTheme.ACCENT_CYAN);

        JLabel labelSub = new JLabel("Silakan Login ke Akun Anda", SwingConstants.CENTER);
        labelSub.setForeground(UiTheme.FG_MUTED);

        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 0, 4));
        panelJudul.setBackground(UiTheme.BG_DARK);
        panelJudul.add(labelJudul);
        panelJudul.add(labelSub);

        JPanel panelForm = new JPanel(new GridLayout(2, 2, 10, 12));
        panelForm.setBackground(UiTheme.BG_DARK);
        panelForm.add(new JLabel("Username:"));
        panelForm.add(fieldUser);
        panelForm.add(new JLabel("Password:"));
        panelForm.add(fieldPass);

        UiTheme.styleContainer(panelForm);
        UiTheme.styleInput(fieldUser, true);
        UiTheme.styleInput(fieldPass, true);
        UiTheme.styleButton(btnLogin, UiTheme.ACCENT_BLUE);
        btnLogin.setPreferredSize(new Dimension(0, 36));

        UxHelper.bindLoginEnterFlow(frame, fieldUser, fieldPass, btnLogin);

        mainPanel.add(panelJudul, BorderLayout.NORTH);
        mainPanel.add(panelForm, BorderLayout.CENTER);
        mainPanel.add(btnLogin, BorderLayout.SOUTH);
        frame.setContentPane(mainPanel);
    }

    public static JPanel buildHomePlaceholder() {
        JPanel homePanel = new JPanel(new BorderLayout());
        homePanel.setBackground(UiTheme.BG_DARK);
        JLabel lblInfo = new JLabel("Silakan pilih salah satu menu di atas untuk mulai mengelola data.", SwingConstants.CENTER);
        lblInfo.setFont(new Font("SansSerif", Font.ITALIC, 14));
        lblInfo.setForeground(UiTheme.FG_MUTED);
        homePanel.add(lblInfo, BorderLayout.CENTER);
        return homePanel;
    }

    public static void buildMainMenuShell(JFrame frame, JLabel lblWelcome, JButton btnLogout,
            JButton[] navButtons, JPanel cardContainer, JButton btnRingkasan) {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UiTheme.BG_DARK);
        root.setBorder(new EmptyBorder(12, 15, 12, 15));

        Dimension ukuranTombolKanan = new Dimension(175, 28);
        btnLogout.setPreferredSize(ukuranTombolKanan);
        btnRingkasan.setPreferredSize(ukuranTombolKanan);
        UiTheme.styleButton(btnLogout, UiTheme.ACCENT_RED);
        UiTheme.styleButton(btnRingkasan, UiTheme.ACCENT_CYAN);

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setBackground(UiTheme.BG_DARK);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiTheme.BG_DARK);
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblWelcome.setForeground(UiTheme.ACCENT_GREEN);
        topBar.add(lblWelcome, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);

        JPanel navBar = new JPanel(new GridLayout(1, navButtons.length, 10, 0));
        navBar.setBackground(UiTheme.BG_DARK);
        for (JButton btn : navButtons) {
            btn.setPreferredSize(new Dimension(0, 32));
            UiTheme.styleNavButton(btn, false);
            navBar.add(btn);
        }

        header.add(topBar, BorderLayout.NORTH);
        header.add(navBar, BorderLayout.SOUTH);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UiTheme.BG_DARK);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER_COLOR),
                new EmptyBorder(8, 0, 0, 0)
        ));
        footer.add(btnRingkasan, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(cardContainer, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        frame.setContentPane(root);
    }

    public static void buildMasterCrudLayout(JPanel panel, String[] labels, JComponent[] fields,
            JButton[] actionButtons, String searchLabel,
            JTextField searchField, JButton btnCari,
            JButton btnRefresh, JLabel lblJumlah, JTable tabel) {
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBackground(UiTheme.BG_DARK);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        UxHelper.lockTableEditing(tabel);
        UxHelper.bindEnterToAction(searchField, btnCari, "Ketik kata kunci lalu tekan Enter untuk mencari");

        JPanel splitAtas = new JPanel(new GridLayout(1, 2, 16, 0));
        splitAtas.setBackground(UiTheme.BG_DARK);

        JPanel formGrid = new JPanel(new GridLayout(labels.length, 2, 10, 8));
        formGrid.setBackground(UiTheme.BG_DARK);
        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setForeground(UiTheme.FG_PRIMARY);
            formGrid.add(lbl);

            boolean editable = !(fields[i] instanceof JTextField tf && !tf.isEditable());
            UiTheme.styleInput(fields[i], editable);
            formGrid.add(fields[i]);
        }

        Color[] btnColors = {UiTheme.ACCENT_GREEN, UiTheme.ACCENT_YELLOW, UiTheme.ACCENT_RED, UiTheme.BG_SURFACE};
        JPanel panelTombol = new JPanel(new GridLayout(1, actionButtons.length, 8, 0));
        panelTombol.setBackground(UiTheme.BG_DARK);
        panelTombol.setBorder(new EmptyBorder(10, 0, 0, 0));
        for (int i = 0; i < actionButtons.length; i++) {
            actionButtons[i].setPreferredSize(new Dimension(0, 28));
            UiTheme.styleButton(actionButtons[i], i < btnColors.length ? btnColors[i] : UiTheme.ACCENT_BLUE);
            panelTombol.add(actionButtons[i]);
        }

        JPanel panelKiri = new JPanel(new BorderLayout());
        panelKiri.setBackground(UiTheme.BG_DARK);
        panelKiri.add(formGrid, BorderLayout.NORTH);
        panelKiri.add(panelTombol, BorderLayout.SOUTH);

        splitAtas.add(panelKiri);
        splitAtas.add(UxHelper.createSqlLogPanel());

        JPanel panelCari = new JPanel(new BorderLayout());
        panelCari.setBackground(UiTheme.BG_DARK);
        JPanel kiriCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiriCari.setBackground(UiTheme.BG_DARK);
        kiriCari.setBorder(new EmptyBorder(0, -8, 0, 0));

        UiTheme.styleInput(searchField, true);
        searchField.setPreferredSize(new Dimension(190, 26));
        btnCari.setPreferredSize(new Dimension(75, 26));
        btnRefresh.setPreferredSize(new Dimension(85, 26));
        UiTheme.styleButton(btnCari, UiTheme.ACCENT_BLUE);
        UiTheme.styleButton(btnRefresh, UiTheme.BG_SURFACE);

        JLabel lblSearch = new JLabel(searchLabel);
        lblSearch.setForeground(UiTheme.FG_PRIMARY);
        lblJumlah.setFont(UiTheme.FONT_BOLD);
        lblJumlah.setForeground(UiTheme.ACCENT_CYAN);

        kiriCari.add(lblSearch);
        kiriCari.add(searchField);
        kiriCari.add(btnCari);
        kiriCari.add(btnRefresh);
        kiriCari.add(lblJumlah);
        panelCari.add(kiriCari, BorderLayout.WEST);

        JScrollPane scrollTabel = new JScrollPane(tabel);
        UiTheme.styleTable(tabel, scrollTabel);

        panel.add(splitAtas, BorderLayout.NORTH);
        panel.add(scrollTabel, BorderLayout.CENTER);
        panel.add(panelCari, BorderLayout.SOUTH);
    }

    public static void buildTransaksiLayout(JPanel panel, JTextField fieldNoTrx, JTextField fieldPetugas,
            JComboBox<?> comboBahan, JTextField fieldJumlah,
            JButton[] itemButtons, JLabel lblTotalItem,
            JButton btnRiwayat, JButton btnSimpan, JTable tabel) {
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBackground(UiTheme.BG_DARK);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        UxHelper.lockTableEditing(tabel);
        if (itemButtons.length > 0) {
            UxHelper.bindEnterToAction(fieldJumlah, itemButtons[0], "Masukkan jumlah lalu tekan Enter");
        }

        JPanel splitAtas = new JPanel(new GridLayout(1, 2, 16, 0));
        splitAtas.setBackground(UiTheme.BG_DARK);

        JPanel formGrid = new JPanel(new GridLayout(4, 2, 10, 8));
        formGrid.setBackground(UiTheme.BG_DARK);
        formGrid.add(new JLabel("No. Transaksi:"));
        formGrid.add(fieldNoTrx);
        formGrid.add(new JLabel("Petugas:"));
        formGrid.add(fieldPetugas);
        formGrid.add(new JLabel("Pilih Bahan:"));
        formGrid.add(comboBahan);
        formGrid.add(new JLabel("Jumlah Ambil:"));
        formGrid.add(fieldJumlah);

        UiTheme.styleContainer(formGrid);
        UiTheme.styleInput(fieldNoTrx, false);
        UiTheme.styleInput(fieldPetugas, false);
        UiTheme.styleInput(comboBahan, true);
        UiTheme.styleInput(fieldJumlah, true);
        UxHelper.enableComboMarquee(comboBahan);

        Color[] itemColors = {UiTheme.ACCENT_BLUE, UiTheme.ACCENT_RED, UiTheme.BG_SURFACE};
        JPanel panelTombol = new JPanel(new GridLayout(1, itemButtons.length, 8, 0));
        
        panelTombol.setBackground(UiTheme.BG_DARK);
        panelTombol.setBorder(new EmptyBorder(10, 0, 0, 0));
        for (int i = 0; i < itemButtons.length; i++) {
            itemButtons[i].setPreferredSize(new Dimension(0, 28));
            UiTheme.styleButton(itemButtons[i], i < itemColors.length ? itemColors[i] : UiTheme.ACCENT_BLUE);
            panelTombol.add(itemButtons[i]);
        }
        
        JPanel panelKiri = new JPanel(new BorderLayout());
        panelKiri.setBackground(UiTheme.BG_DARK);
        panelKiri.add(formGrid, BorderLayout.NORTH);
        panelKiri.add(panelTombol, BorderLayout.SOUTH);
        
        splitAtas.add(panelKiri);
        splitAtas.add(UxHelper.createSqlLogPanel());
        
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(UiTheme.BG_DARK);
        JPanel kananBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananBawah.setBackground(UiTheme.BG_DARK);
        kananBawah.setBorder(new EmptyBorder(0, 0, 0, -8));
        
        btnRiwayat.setPreferredSize(new Dimension(150, 26));
        btnSimpan.setPreferredSize(new Dimension(160, 26));
        UiTheme.styleButton(btnRiwayat, UiTheme.ACCENT_YELLOW);
        UiTheme.styleButton(btnSimpan, UiTheme.ACCENT_GREEN);
        
        lblTotalItem.setFont(UiTheme.FONT_BOLD);
        lblTotalItem.setForeground(UiTheme.ACCENT_CYAN);
        kananBawah.add(btnRiwayat);
        kananBawah.add(btnSimpan);
        
        panelBawah.add(lblTotalItem, BorderLayout.WEST);
        panelBawah.add(kananBawah, BorderLayout.EAST);
        
        JScrollPane scrollTabel = new JScrollPane(tabel);
        UiTheme.styleTable(tabel, scrollTabel);
        
        panel.add(splitAtas, BorderLayout.NORTH);
        panel.add(scrollTabel, BorderLayout.CENTER);
        panel.add(panelBawah, BorderLayout.SOUTH);
    }
}
