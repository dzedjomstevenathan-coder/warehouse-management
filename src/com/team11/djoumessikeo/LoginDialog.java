// Author: Djoumessi Keo (Team 11) | Part: ui
package com.team11.djoumessikeo;

import com.team11.mballandzana.AppContext;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Login screen. Shown before the main window. */
public class LoginDialog extends JDialog {
    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);
    private final JLabel message = new JLabel(" ");
    private boolean success = false;

    public LoginDialog() {
        super((java.awt.Frame) null, "Warehouse Management - Login", true);
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Warehouse Management", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Username"));
        form.add(userField);
        form.add(new JLabel("Password"));
        form.add(passField);
        root.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 4, 6));
        message.setForeground(Color.RED);
        message.setHorizontalAlignment(JLabel.CENTER);
        JButton login = new JButton("Login");
        login.addActionListener(e -> doLogin());
        passField.addActionListener(e -> doLogin());
        userField.addActionListener(e -> passField.requestFocus());
        bottom.add(message);
        bottom.add(login);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void doLogin() {
        if (AppContext.auth.login(userField.getText(), new String(passField.getPassword())) != null) {
            success = true;
            dispose();
        } else {
            message.setText("Wrong username or password.");
            passField.setText("");
        }
    }

    /** Shows the dialog and waits. Returns true if the login worked. */
    public boolean showDialog() {
        setVisible(true);
        return success;
    }
}
