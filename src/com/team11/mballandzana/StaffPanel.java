// Author: Mballa Ndzana (Team 11) | Part: ui
package com.team11.mballandzana;

import com.team11.djoumessikeo.UiUtil;

import com.team11.mballandzana.AppContext;
import com.team2.cindy.User;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Staff management (admin only). */
public class StaffPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Username", "Full name", "Phone", "Role"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public StaffPanel() {
        setLayout(new BorderLayout(8, 8));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton add = new JButton("Add staff");
        JButton reset = new JButton("Reset password");
        JButton delete = new JButton("Delete");
        buttons.add(add);
        buttons.add(reset);
        buttons.add(delete);
        add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> addStaff());
        reset.addActionListener(e -> resetPassword());
        delete.addActionListener(e -> deleteStaff());
    }

    public void refresh() {
        model.setRowCount(0);
        for (User u : AppContext.staff.list()) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getPhone(), u.getRole()});
        }
    }

    private Integer selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Please select a person in the table first.");
            return null;
        }
        return Integer.parseInt(String.valueOf(table.getValueAt(row, 0)));
    }

    private void addStaff() {
        JTextField username = new JTextField();
        JTextField fullName = new JTextField();
        JTextField phone = new JTextField();
        JComboBox<String> role = new JComboBox<>(new String[]{User.STAFF, User.ADMIN});
        JPasswordField pass = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Full name"));
        form.add(fullName);
        form.add(new JLabel("Phone"));
        form.add(phone);
        form.add(new JLabel("Role"));
        form.add(role);
        form.add(new JLabel("Password"));
        form.add(pass);
        if (JOptionPane.showConfirmDialog(this, form, "Add staff", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            AppContext.staff.add(username.getText(), fullName.getText(), phone.getText(),
                    (String) role.getSelectedItem(), new String(pass.getPassword()));
            refresh();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void resetPassword() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        JPasswordField pass = new JPasswordField();
        if (JOptionPane.showConfirmDialog(this, pass, "New password", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            AppContext.staff.resetPassword(id, new String(pass.getPassword()));
            UiUtil.info(this, "Password changed.");
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void deleteStaff() {
        Integer id = selectedId();
        if (id == null || !UiUtil.confirm(this, "Delete this person?")) {
            return;
        }
        try {
            AppContext.staff.delete(id);
            refresh();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
}
