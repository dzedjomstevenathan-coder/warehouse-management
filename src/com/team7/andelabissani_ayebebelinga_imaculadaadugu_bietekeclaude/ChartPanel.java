// Author: Andela Bissani, Ayebe Belinga, Imaculada Adugu, Bieteke Claude (Team 7) | Part: charts
package com.team7.andelabissani_ayebebelinga_imaculadaadugu_bietekeclaude;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

/** Draws a bar chart or a pie chart (requirement 8) from a Map of label -> value. No library needed. */
public class ChartPanel extends JPanel {
    public enum Type { BAR, PIE }

    private static final Color[] COLORS = {
        new Color(66, 133, 244), new Color(234, 67, 53), new Color(251, 188, 5), new Color(52, 168, 83),
        new Color(171, 71, 188), new Color(255, 112, 67), new Color(0, 172, 193), new Color(121, 134, 203)
    };

    private final String title;
    private final Type type;
    private Map<String, Double> data = new LinkedHashMap<>();

    public ChartPanel(String title, Type type) {
        this.title = title;
        this.type = type;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(420, 290));
    }

    public void setData(Map<String, Double> newData) {
        this.data = newData == null ? new LinkedHashMap<String, Double>() : newData;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw((Graphics2D) g, getWidth(), getHeight());
    }

    /** Renders the chart to an image (used to put charts inside the PDF). */
    public BufferedImage toImage(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        draw(g, w, h);
        g.dispose();
        return img;
    }

    private void draw(Graphics2D g, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, h / 20)));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Color.DARK_GRAY);
        g.drawString(title, (w - fm.stringWidth(title)) / 2, fm.getAscent() + 6);

        double total = 0;
        for (double v : data.values()) {
            total += Math.max(0, v);
        }
        if (data.isEmpty() || total <= 0) {
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g.drawString("No data yet", w / 2 - 35, h / 2);
            return;
        }
        int top = fm.getHeight() + 14;
        if (type == Type.PIE) {
            drawPie(g, w, h, top, total);
        } else {
            drawBars(g, w, h, top);
        }
    }

    private void drawPie(Graphics2D g, int w, int h, int top, double total) {
        int size = Math.min((int) (w * 0.5), h - top - 15);
        int x = 15;
        int y = top + (h - top - size) / 2;
        double start = 90;
        int i = 0;
        g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(10, h / 26)));
        FontMetrics fm = g.getFontMetrics();
        int legendX = x + size + 20;
        int legendY = y + fm.getHeight();
        for (Map.Entry<String, Double> e : data.entrySet()) {
            double angle = 360.0 * Math.max(0, e.getValue()) / total;
            g.setColor(COLORS[i % COLORS.length]);
            g.fillArc(x, y, size, size, (int) Math.round(start), -(int) Math.ceil(angle));
            start -= angle;
            g.fillRect(legendX, legendY - fm.getAscent() + 2, 10, 10);
            g.setColor(Color.DARK_GRAY);
            String label = shorten(e.getKey(), 14) + " (" + Math.round(e.getValue() * 100.0 / total) + "%)";
            g.drawString(label, legendX + 16, legendY + 3);
            legendY += fm.getHeight() + 4;
            i++;
        }
    }

    private void drawBars(Graphics2D g, int w, int h, int top) {
        int left = 55;
        int right = 15;
        int bottom = 40;
        int plotW = w - left - right;
        int plotH = h - top - bottom - 15;
        double max = 0;
        for (double v : data.values()) {
            max = Math.max(max, v);
        }
        if (max <= 0) {
            max = 1;
        }
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        FontMetrics fm = g.getFontMetrics();
        // horizontal grid lines + y labels
        for (int i = 0; i <= 4; i++) {
            int yy = top + 15 + plotH - (int) (plotH * i / 4.0);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(left, yy, left + plotW, yy);
            g.setColor(Color.GRAY);
            String lbl = format(max * i / 4.0);
            g.drawString(lbl, left - fm.stringWidth(lbl) - 5, yy + 4);
        }
        g.setColor(Color.GRAY);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(left, top + 15, left, top + 15 + plotH);
        g.drawLine(left, top + 15 + plotH, left + plotW, top + 15 + plotH);

        int n = data.size();
        double slot = (double) plotW / n;
        int barW = (int) Math.max(6, slot * 0.6);
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            int bh = (int) (plotH * Math.max(0, e.getValue()) / max);
            int bx = left + (int) (slot * i + (slot - barW) / 2);
            int by = top + 15 + plotH - bh;
            g.setColor(COLORS[i % COLORS.length]);
            g.fillRect(bx, by, barW, bh);
            g.setColor(Color.DARK_GRAY);
            String val = format(e.getValue());
            g.drawString(val, bx + (barW - fm.stringWidth(val)) / 2, by - 3);
            String key = e.getKey().matches("\\d{4}-\\d{2}-\\d{2}") ? e.getKey().substring(5) : e.getKey(); // dates: show MM-dd
            String lab = shorten(key, slot < 60 ? 6 : 11);
            g.drawString(lab, bx + (barW - fm.stringWidth(lab)) / 2, top + 15 + plotH + 14);
            i++;
        }
    }

    private static String shorten(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }

    private static String format(double v) {
        if (Math.abs(v) >= 1000000) {
            return String.format(java.util.Locale.US, "%.1fM", v / 1000000);
        }
        if (Math.abs(v) >= 10000) {
            return String.format(java.util.Locale.US, "%.0fk", v / 1000);
        }
        return v == Math.floor(v) ? String.valueOf((long) v) : String.format(java.util.Locale.US, "%.1f", v);
    }
}
