package com.nayepankh.dvms.ui;

import com.nayepankh.dvms.service.CurrencyUtil;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A lightweight horizontal bar chart drawn entirely with Graphics2D — no
 * third-party charting library. Bars auto-scale to the largest value.
 */
public class BarChartPanel extends JPanel {

    private Map<String, Double> data = new LinkedHashMap<>();

    public BarChartPanel() {
        setBackground(Theme.CARD);
        setPreferredSize(new Dimension(400, 240));
    }

    public void setData(Map<String, Double> data) {
        this.data = (data == null) ? new LinkedHashMap<>() : data;
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (data.isEmpty()) {
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.BODY);
            g2.drawString("No data to display", 16, h / 2);
            return;
        }

        double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        if (max <= 0) {
            max = 1;
        }

        int labelWidth = 150;
        int valueWidth = 90;
        int left = labelWidth + 10;
        int barAreaWidth = w - left - valueWidth - 10;
        int n = data.size();
        int gap = 12;
        int barHeight = Math.max(14, (h - gap * (n + 1)) / n);

        g2.setFont(Theme.SMALL);
        FontMetrics fm = g2.getFontMetrics();

        int i = 0;
        int y = gap;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            Color c = Theme.CHART[i % Theme.CHART.length];

            // label (right-aligned in its column)
            g2.setColor(Theme.TEXT);
            String label = trim(e.getKey(), fm, labelWidth);
            int lx = labelWidth - fm.stringWidth(label);
            g2.drawString(label, Math.max(4, lx), y + barHeight / 2 + fm.getAscent() / 2 - 2);

            // bar
            int barLen = (int) Math.round(e.getValue() / max * barAreaWidth);
            barLen = Math.max(2, barLen);
            g2.setColor(c);
            g2.fillRoundRect(left, y, barLen, barHeight, 8, 8);

            // value
            g2.setColor(Theme.MUTED);
            String val = CurrencyUtil.formatShort(e.getValue());
            g2.drawString(val, left + barLen + 8, y + barHeight / 2 + fm.getAscent() / 2 - 2);

            y += barHeight + gap;
            i++;
        }
    }

    private String trim(String s, FontMetrics fm, int maxWidth) {
        if (s == null) {
            return "";
        }
        if (fm.stringWidth(s) <= maxWidth) {
            return s;
        }
        String ell = "...";
        while (s.length() > 1 && fm.stringWidth(s + ell) > maxWidth) {
            s = s.substring(0, s.length() - 1);
        }
        return s + ell;
    }
}
