// Author: Djoumessi Keo (Team 11) | Part: ui
package com.team11.djoumessikeo;

import com.team11.mballandzana.ReportPanel;
import com.team11.belingaernest.StockPanel;
import com.team11.mballandzana.StaffPanel;
import com.team11.ejahemmanuel.HistoryPanel;
import com.team11.ejahemmanuel.DashboardPanel;

import com.team11.mballandzana.AppContext;
import com.team2.cindy.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/** The main window: tabs + a status bar. */
public class MainFrame extends JFrame {
    private final StockPanel stockPanel = new StockPanel();
    private final HistoryPanel historyPanel = new HistoryPanel();
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final StaffPanel staffPanel = new StaffPanel();
    private final ReportPanel reportPanel = new ReportPanel();
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(Runnable onLogout) {
        super("Warehouse Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        tabs.addTab("Stock & Search", stockPanel);
        tabs.addTab("Transactions", historyPanel);
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Reports & Share", reportPanel);
        if (AppContext.auth.isAdmin()) {          // only the admin sees the Staff tab
            tabs.addTab("Staff", staffPanel);
        }
        tabs.addChangeListener(e -> refreshCurrentTab());

        User u = AppContext.auth.getCurrentUser();
        JPanel status = new JPanel(new BorderLayout());
        status.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        JLabel left = new JLabel("User: " + u.getUsername() + " (" + u.getRole() + ")");
        JLabel right = new JLabel(AppContext.connection.getLabel() + "   ");
        right.setForeground(AppContext.connection.isOnline() ? new Color(0, 120, 0) : new Color(160, 90, 0));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            AppContext.auth.logout();
            dispose();
            onLogout.run();
        });
        JPanel east = new JPanel();
        east.add(right);
        east.add(logout);
        status.add(left, BorderLayout.WEST);
        status.add(east, BorderLayout.EAST);

        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        refreshCurrentTab();
    }

    /** Reloads the data of whichever tab is visible, so screens never show old numbers. */
    private void refreshCurrentTab() {
        java.awt.Component c = tabs.getSelectedComponent();
        if (c == stockPanel) {
            stockPanel.refresh();
        } else if (c == historyPanel) {
            historyPanel.refresh();
        } else if (c == dashboardPanel) {
            dashboardPanel.refresh();
        } else if (c == reportPanel) {
            reportPanel.refresh();
        } else if (c == staffPanel) {
            staffPanel.refresh();
        }
    }
}
