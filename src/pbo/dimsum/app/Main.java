package pbo.dimsum.app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import pbo.dimsum.view.FormLogin;
import pbo.dimsum.view.UiTheme;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("OptionPane.background", UiTheme.BG_DARK);
            UIManager.put("Panel.background", UiTheme.BG_DARK);
            UIManager.put("OptionPane.messageForeground", UiTheme.FG_BRIGHT);
            UIManager.put("Button.background", UiTheme.BG_SURFACE);
            UIManager.put("Button.foreground", UiTheme.FG_BRIGHT);
        } catch (Exception ex) {
            System.out.println("Look and feel default digunakan.");
        }

        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}
