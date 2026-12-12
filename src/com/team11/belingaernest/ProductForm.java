// Author: Belinga Ernest (Team 11) | Part: ui
package com.team11.belingaernest;

import com.team11.djoumessikeo.UiUtil;

import com.team2.cindy.Product;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** The pop-up form used to add or edit a product. */
public class ProductForm {

    /**
     * @param existing null to add a new product, or the product to edit
     * @return a Product filled from the form, or null if cancelled
     */
    public static Product show(Component parent, Product existing, List<String> categories) {
        JTextField name = new JTextField(existing == null ? "" : existing.getName());
        JComboBox<String> category = new JComboBox<>(categories.toArray(new String[0]));
        category.setEditable(true); // allows typing a brand new category
        category.setSelectedItem(existing == null ? "" : existing.getCategory());
        JTextField qty = new JTextField(existing == null ? "0" : String.valueOf(existing.getQuantity()));
        qty.setEnabled(existing == null); // quantity of an existing product changes with Restock / Sell
        JTextField cost = new JTextField(existing == null ? "" : String.valueOf(existing.getCostPrice()));
        JTextField price = new JTextField(existing == null ? "" : String.valueOf(existing.getPrice()));

        JPanel panel = new JPanel(new GridLayout(5, 2, 6, 6));
        panel.add(new JLabel("Name"));
        panel.add(name);
        panel.add(new JLabel("Category"));
        panel.add(category);
        panel.add(new JLabel("Quantity"));
        panel.add(qty);
        panel.add(new JLabel("Cost price"));
        panel.add(cost);
        panel.add(new JLabel("Selling price"));
        panel.add(price);

        while (true) {
            int r = JOptionPane.showConfirmDialog(parent, panel,
                    existing == null ? "Add product" : "Edit product",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                String cat = String.valueOf(category.getSelectedItem()).trim();
                int q = Integer.parseInt(qty.getText().trim());
                double c = Double.parseDouble(cost.getText().trim().replace(',', '.'));
                double p = Double.parseDouble(price.getText().trim().replace(',', '.'));
                return new Product(existing == null ? 0 : existing.getId(), name.getText().trim(), cat, q, c, p);
            } catch (NumberFormatException e) {
                UiUtil.error(parent, "Quantity must be a whole number, and prices must be numbers.");
            }
        }
    }
}
