package pbo.dimsum.view;

import java.sql.SQLException;
import javax.swing.*;
import pbo.dimsum.config.PenangananError;
import pbo.dimsum.dao.UserDAO;
import pbo.dimsum.model.User;

public class FormLogin extends JFrame {

    private final JTextField fieldUsername = new JTextField();
    private final JPasswordField fieldPassword = new JPasswordField();
    private final JButton tombolLogin = new JButton("LOGIN");
    private final UserDAO userDao = new UserDAO();

    public FormLogin() {
        UiLayout.setupFrame(this, "Login - Sistem Manajemen Dapur Dimsum", 400, 270, JFrame.EXIT_ON_CLOSE, false);
        UiLayout.buildLoginLayout(this, fieldUsername, fieldPassword, tombolLogin);
        tombolLogin.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String user = fieldUsername.getText().trim();
        String pass = new String(fieldPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password wajib diisi.");
            return;
        }

        try {
            User inputUser = new User(0, user, pass, "Guest", "Koki");
            User session = userDao.login(inputUser.getUsername(), inputUser.getPassword());
            if (session != null) {
                JOptionPane.showMessageDialog(this, "Selamat datang, " + session.getNamaKaryawan());
                new FormMainMenu(session).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah.", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            PenangananError.tampilKesalahan(this, "Gagal terhubung ke database", "Periksa koneksi database.", ex);
        }
    }
}
