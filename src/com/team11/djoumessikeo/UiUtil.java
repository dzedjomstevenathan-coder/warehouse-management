// Author: Djoumessi Keo (Team 11) | Part: ui
package com.team11.djoumessikeo;

import java.awt.Component;
import java.util.Locale;
import javax.swing.JOptionPane;

/** Small helpers shared by all screens. */
public class UiUtil {
    public static String money(double v) {
        return String.format(Locale.US, "%,.2f", v);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Asks for a whole number > 0. Returns null if cancelled or invalid. */
    public static Integer askQuantity(Component parent, String message) {
        String s = JOptionPane.showInputDialog(parent, message);
        if (s == null) {
            return null;
        }
        try {
            int q = Integer.parseInt(s.trim());
            if (q <= 0) {
                error(parent, "Quantity must be greater than 0.");
                return null;
            }
            return q;
        } catch (NumberFormatException e) {
            error(parent, "Please enter a whole number.");
            return null;
        }
    }
}
