// Author: Ejah Emmanuel (Team 11) | Part: ui
package com.team11.ejahemmanuel;

import com.team11.djoumessikeo.UiUtil;

import com.team11.mballandzana.AppContext;
import com.team7.andelabissani_ayebebelinga_imaculadaadugu_bietekeclaude.ChartPanel;
import com.team8.tangwantracy_nchangprince.SummaryData;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Numbers (summary + profit) and the bar / pie charts. */
public class DashboardPanel extends JPanel {
    private final JLabel revenue = kpi();
    private final JLabel profit = kpi();
    private final JLabel margin = kpi();
    private final JLabel units = kpi();
    private final JLabel stockValue = kpi();
    private final JLabel low = kpi();

    private final ChartPanel stockPie = new ChartPanel("Stock by category (units)", ChartPanel.Type.PIE);
    private final ChartPanel revenueBar = new ChartPanel("Revenue by category", ChartPanel.Type.BAR);
    private final ChartPanel dayBar = new ChartPanel("Revenue by day", ChartPanel.Type.BAR);
    private final ChartPanel profitBar = new ChartPanel("Profit by product", ChartPanel.Type.BAR);

    public DashboardPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel kpis = new JPanel(new GridLayout(1, 6, 8, 8));
        kpis.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        kpis.add(card("Revenue", revenue));
        kpis.add(card("Profit", profit));
        kpis.add(card("Margin", margin));
        kpis.add(card("Units sold", units));
        kpis.add(card("Stock value (cost)", stockValue));
        kpis.add(card("Low stock items", low));
        add(kpis, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(2, 2, 8, 8));
        charts.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        charts.add(stockPie);
        charts.add(revenueBar);
        charts.add(dayBar);
        charts.add(profitBar);
        add(new JScrollPane(charts), BorderLayout.CENTER);
    }

    private static JLabel kpi() {
        JLabel l = new JLabel("-", JLabel.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 18f));
        return l;
    }

    private static JPanel card(String title, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        SummaryData s = AppContext.summary.compute();
        revenue.setText(UiUtil.money(s.revenue));
        profit.setText(UiUtil.money(AppContext.profit.totalProfit()));
        margin.setText(String.format(Locale.US, "%.1f%%", AppContext.profit.marginPercent()));
        units.setText(String.valueOf(s.unitsSold));
        stockValue.setText(UiUtil.money(s.stockValueCost));
        low.setText(String.valueOf(s.lowStockCount));
        stockPie.setData(s.stockByCategory);
        revenueBar.setData(s.revenueByCategory);
        dayBar.setData(s.revenueByDay);
        profitBar.setData(AppContext.profit.profitByProduct());
    }
}
