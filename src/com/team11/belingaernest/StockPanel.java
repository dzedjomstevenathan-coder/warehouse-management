// Author: Belinga Ernest (Team 11) | Part: ui
package com.team11.belingaernest;

import com.team11.djoumessikeo.UiUtil;

import com.team11.mballandzana.AppContext;
import com.team2.cindy.Product;
import com.team5.awamark_fozohroyce_kwalarvictory_immaculatefutela.StockService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Stock list + search bar + add / edit / delete / restock / sell buttons. */
public class StockPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Category", "Quantity", "Cost price", "Selling price"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField keywordField = new JTextField(14);
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField maxQtyField = new JTextField(4);
    private final JLabel countLabel = new JLabel(" ");
    private final JButton editBtn = new JButton("Edit");
    private final JButton deleteBtn = new JButton("Delete");
    private List<Product> shown = new ArrayList<>();

    public StockPanel() {
        setLayout(new BorderLayout(8, 8));

        // --- search bar ---
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(keywordField);
        searchBar.add(new JLabel("Category:"));
        searchBar.add(categoryBox);
        searchBar.add(new JLabel("Max quantity:"));
        searchBar.add(maxQtyField);
        JButton searchBtn = new JButton("Search");
        JButton resetBtn = new JButton("Reset");
        JButton lowBtn = new JButton("Low stock");
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);
        searchBar.add(lowBtn);
        add(searchBar, BorderLayout.NORTH);

        // --- table ---
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                int qty = Integer.parseInt(String.valueOf(t.getValueAt(row, 3)));
                if (!sel) {
                    c.setForeground(qty <= StockService.LOW_STOCK_LIMIT ? new Color(200, 0, 0) : Color.BLACK);
                }
                return c;
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- buttons ---
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton addBtn = new JButton("Add product");
        JButton restockBtn = new JButton("Restock");
        JButton sellBtn = new JButton("Sell");
        buttons.add(addBtn);
        buttons.add(restockBtn);
        buttons.add(sellBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        buttons.add(countLabel);
        add(buttons, BorderLayout.SOUTH);

        // --- actions ---
        searchBtn.addActionListener(e -> runSearch());
        keywordField.addActionListener(e -> runSearch());
        maxQtyField.addActionListener(e -> runSearch());
        resetBtn.addActionListener(e -> {
            keywordField.setText("");
            maxQtyField.setText("");
            categoryBox.setSelectedItem("All");
            runSearch();
        });
        lowBtn.addActionListener(e -> {
            maxQtyField.setText(String.valueOf(StockService.LOW_STOCK_LIMIT));
            runSearch();
        });
        addBtn.addActionListener(e -> addProduct());
        editBtn.addActionListener(e -> editProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        restockBtn.addActionListener(e -> restock());
        sellBtn.addActionListener(e -> sell());
    }

    /** Called every time this tab is shown. */
    public void refresh() {
        Object selected = categoryBox.getSelectedItem();
        categoryBox.removeAllItems();
        categoryBox.addItem("All");
        for (String c : AppContext.search.categories()) {
            categoryBox.addItem(c);
        }
        categoryBox.setSelectedItem(selected == null ? "All" : selected);
        boolean admin = AppContext.auth.isAdmin();
        editBtn.setEnabled(admin);     // only admins edit prices or delete products
        deleteBtn.setEnabled(admin);
        runSearch();
    }

    private void runSearch() {
        Integer max = null;
        String m = maxQtyField.getText().trim();
        if (!m.isEmpty()) {
            try {
                max = Integer.parseInt(m);
            } catch (NumberFormatException e) {
                UiUtil.error(this, "Max quantity must be a whole number.");
                return;
            }
        }
        String cat = (String) categoryBox.getSelectedItem();
        shown = AppContext.search.search(keywordField.getText(), cat, max);
        model.setRowCount(0);
        for (Product p : shown) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getQuantity(),
                UiUtil.money(p.getCostPrice()), UiUtil.money(p.getPrice())});
        }
        countLabel.setText("   " + shown.size() + " product(s) shown");
    }

    private Product selectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Please select a product in the table first.");
            return null;
        }
        int id = Integer.parseInt(String.valueOf(table.getValueAt(row, 0)));
        return AppContext.productDAO.findById(id);
    }

    private void addProduct() {
        Product p = ProductForm.show(this, null, AppContext.search.categories());
        if (p == null) {
            return;
        }
        try {
            AppContext.stock.addProduct(p, AppContext.auth.currentUsername());
            refresh();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void editProduct() {
        Product p = selectedProduct();
        if (p == null) {
            return;
        }
        Product edited = ProductForm.show(this, p, AppContext.search.categories());
        if (edited == null) {
            return;
        }
        try {
            edited.setQuantity(p.getQuantity()); // quantity never changes here
            AppContext.auth.requireAdmin();
            AppContext.stock.updateProduct(edited);
            refresh();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void deleteProduct() {
        Product p = selectedProduct();
        if (p == null || !UiUtil.confirm(this, "Delete \"" + p.getName() + "\"?")) {
            return;
        }
        try {
            AppContext.auth.requireAdmin();
            AppContext.stock.deleteProduct(p.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void restock() {
        Product p = selectedProduct();
        if (p == null) {
            return;
        }
        Integer q = UiUtil.askQuantity(this, "How many units of \"" + p.getName() + "\" arrived?");
        if (q == null) {
            return;
        }
        try {
            AppContext.stock.restock(p.getId(), q, AppContext.auth.currentUsername());
            refresh();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void sell() {
        Product p = selectedProduct();
        if (p == null) {
            return;
        }
        Integer q = UiUtil.askQuantity(this, "How many units of \"" + p.getName()
                + "\" are sold? (available: " + p.getQuantity() + ")");
        if (q == null) {
            return;
        }
        try {
            AppContext.stock.sell(p.getId(), q, AppContext.auth.currentUsername());
            refresh();
        } catch (RuntimeException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
}
