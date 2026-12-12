// Author: Ejah Emmanuel (Team 11) | Part: ui
package com.team11.ejahemmanuel;

import com.team11.djoumessikeo.UiUtil;

import com.team11.mballandzana.AppContext;
import com.team2.cindy.Transaction;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Transaction history screen. */
public class HistoryPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Date", "Type", "Product", "Quantity", "Unit value", "Total", "User"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"All", "SALE", "RESTOCK"});
    private final JTextField textField = new JTextField(14);
    private final JLabel countLabel = new JLabel(" ");

    public HistoryPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.add(new JLabel("Type:"));
        top.add(typeBox);
        top.add(new JLabel("Search (product, user, date):"));
        top.add(textField);
        JButton go = new JButton("Filter");
        top.add(go);
        top.add(countLabel);
        add(top, BorderLayout.NORTH);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        go.addActionListener(e -> refresh());
        textField.addActionListener(e -> refresh());
        typeBox.addActionListener(e -> refresh());
    }

    public void refresh() {
        model.setRowCount(0);
        int n = 0;
        for (Transaction t : AppContext.history.filter((String) typeBox.getSelectedItem(), textField.getText())) {
            double unit = Transaction.SALE.equals(t.getType()) ? t.getUnitPrice() : t.getUnitCost();
            model.addRow(new Object[]{t.getId(), t.getCreatedAt(), t.getType(), t.getProductName(),
                t.getQuantity(), UiUtil.money(unit), UiUtil.money(t.getTotal()), t.getUsername()});
            n++;
        }
        countLabel.setText("   " + n + " transaction(s)");
    }
}
