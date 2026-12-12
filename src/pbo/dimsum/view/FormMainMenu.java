package pbo.dimsum.view;

import java.awt.CardLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import pbo.dimsum.config.PenangananError;
import pbo.dimsum.dao.BahanBakuDAO;
import pbo.dimsum.dao.DimsumDAO;
import pbo.dimsum.dao.SupplierDAO;
import pbo.dimsum.model.Entitas;
import pbo.dimsum.model.User;

public class FormMainMenu extends JFrame {

    private final User session;
    private final JLabel lblWelcome = new JLabel();
    private final JButton btnSupplier = new JButton("Data Supplier");
    private final JButton btnBahanBaku = new JButton("Data Bahan Baku");
    private final JButton btnDimsum = new JButton("Data Dimsum");
    private final JButton btnTransaksi = new JButton("Permintaan Bahan");
    private final JButton btnRingkasan = new JButton("Ringkasan Data");
    private final JButton btnLogout = new JButton("Logout");

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);
    private JButton menuAktifSaatIni = null;

    private final FormSupplier panelSupplier = new FormSupplier();
    private final FormBahanBaku panelBahanBaku = new FormBahanBaku();
    private final FormDimsum panelDimsum = new FormDimsum();
    private final FormTransaksiBahan panelTransaksi;

    public FormMainMenu(User session) {
        this.session = session;
        this.panelTransaksi = new FormTransaksiBahan(session);
        lblWelcome.setText("Halo, " + session.getNamaKaryawan() + " [@" + session.getUsername() + "] - Role: " + session.getRole());

        cardContainer.setBackground(UiTheme.BG_DARK);
        cardContainer.add(UiLayout.buildHomePlaceholder(), "HOME");
        cardContainer.add(panelSupplier, "SUPPLIER");
        cardContainer.add(panelBahanBaku, "BAHAN");
        cardContainer.add(panelDimsum, "DIMSUM");
        cardContainer.add(panelTransaksi, "TRANSAKSI");

        UiLayout.setupFrame(this, "Sistem Manajemen Dapur Dimsum", 960, 640, JFrame.EXIT_ON_CLOSE, false);
        UiLayout.buildMainMenuShell(this, lblWelcome, btnLogout,
                new JButton[]{btnSupplier, btnBahanBaku, btnDimsum, btnTransaksi},
                cardContainer, btnRingkasan);

        daftarkanEvent();
        aturHakAkses();
    }

    private void toggleMenu(JButton tombolDiklik, String namaKartu, Runnable aksiRefresh) {
        JButton[] semuaNav = {btnSupplier, btnBahanBaku, btnDimsum, btnTransaksi};
        for (JButton btn : semuaNav) {
            UiTheme.styleNavButton(btn, false);
        }

        if (menuAktifSaatIni == tombolDiklik) {
            menuAktifSaatIni = null;
            cardLayout.show(cardContainer, "HOME");
        } else {
            menuAktifSaatIni = tombolDiklik;
            UiTheme.styleNavButton(tombolDiklik, true);
            aksiRefresh.run();
            cardLayout.show(cardContainer, namaKartu);
        }
    }

    private void daftarkanEvent() {
        btnSupplier.addActionListener(e -> toggleMenu(btnSupplier, "SUPPLIER", panelSupplier::refreshData));
        btnBahanBaku.addActionListener(e -> toggleMenu(btnBahanBaku, "BAHAN", panelBahanBaku::refreshData));
        btnDimsum.addActionListener(e -> toggleMenu(btnDimsum, "DIMSUM", panelDimsum::refreshData));
        btnTransaksi.addActionListener(e -> toggleMenu(btnTransaksi, "TRANSAKSI", panelTransaksi::refreshData));
        btnRingkasan.addActionListener(e -> tampilkanRingkasanPolimorfik());
        btnLogout.addActionListener(e -> {
            new FormLogin().setVisible(true);
            this.dispose();
        });
    }

    private void aturHakAkses() {
        menuAktifSaatIni = null;
        cardLayout.show(cardContainer, "HOME");

        if (session.isStaff()) {
            btnTransaksi.setEnabled(false);
            btnTransaksi.setToolTipText("Menu ini khusus untuk role Koki");
        } else {
            btnSupplier.setEnabled(false);
            btnBahanBaku.setEnabled(false);
            btnDimsum.setEnabled(false);
            btnSupplier.setToolTipText("Menu ini khusus untuk role Staff");
            btnBahanBaku.setToolTipText("Menu ini khusus untuk role Staff");
            btnDimsum.setToolTipText("Menu ini khusus untuk role Staff");
        }

        for (JButton btn : new JButton[]{btnSupplier, btnBahanBaku, btnDimsum, btnTransaksi}) {
            UiTheme.styleNavButton(btn, false);
        }
    }

    private void tampilkanRingkasanPolimorfik() {
        try {
            List<Entitas> semuaMaster = new ArrayList<>();
            semuaMaster.addAll(new SupplierDAO().getAll());
            semuaMaster.addAll(new BahanBakuDAO().getAll());
            semuaMaster.addAll(new DimsumDAO().getAll());

            StringBuilder sb = new StringBuilder("=== RINGKASAN SELURUH DATA MASTER ===\n\n");
            for (Entitas entitas : semuaMaster) {
                sb.append("- ").append(entitas.getInfoRingkas()).append("\n");
            }

            JTextArea area = new JTextArea(sb.toString(), 15, 42);
            area.setEditable(false);
            area.setBackground(UiTheme.BG_SURFACE);
            area.setForeground(UiTheme.ACCENT_CYAN);
            area.setFont(UiTheme.FONT_MONO);
            area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

            JScrollPane scroll = new JScrollPane(area);
            scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_COLOR));
            JOptionPane.showMessageDialog(this, scroll,
                    "Ringkasan Data", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            PenangananError.tampilKesalahan(this, "Gagal memuat ringkasan data", "Periksa koneksi database.", ex);
        }
    }
}
