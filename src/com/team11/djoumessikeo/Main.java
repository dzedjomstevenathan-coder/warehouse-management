// Author: Djoumessi Keo (Team 11) | Part: app
package com.team11.djoumessikeo;

import com.team11.mballandzana.AppContext;

import com.team11.djoumessikeo.LoginDialog;
import com.team11.djoumessikeo.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** START HERE. Run this class to open the application. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // keep the default look
            }
            try {
                AppContext.init();
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null, "Could not start: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            showLogin();
        });
    }

    /** Shows login; if it works, opens the main window. Also used again after Logout. */
    public static void showLogin() {
        LoginDialog login = new LoginDialog();
        if (!login.showDialog()) {
            System.exit(0);
        }
        new MainFrame(Main::showLogin).setVisible(true);
    }
}
