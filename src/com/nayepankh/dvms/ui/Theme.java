package com.nayepankh.dvms.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;

/** Central place for colours, fonts and small styled-component factories. */
public final class Theme {

    // NayePankh's brand is blue; warm amber is used as the "donate" accent.
    public static final Color PRIMARY      = new Color(0x14, 0x53, 0x9A);
    public static final Color PRIMARY_DARK = new Color(0x0E, 0x3D, 0x72);
    public static final Color ACCENT       = new Color(0xF5, 0xA6, 0x23);
    public static final Color BG           = new Color(0xF4, 0xF6, 0xF9);
    public static final Color CARD         = Color.WHITE;
    public static final Color TEXT         = new Color(0x2B, 0x2B, 0x2B);
    public static final Color MUTED        = new Color(0x6B, 0x72, 0x80);
    public static final Color BORDER       = new Color(0xE2, 0xE6, 0xEC);
    public static final Color SUCCESS      = new Color(0x2E, 0x7D, 0x32);
    public static final Color DANGER       = new Color(0xC6, 0x28, 0x28);

    /** Palette used for charts. */
    public static final Color[] CHART = {
            new Color(0x14, 0x53, 0x9A), new Color(0xF5, 0xA6, 0x23),
            new Color(0x2E, 0x7D, 0x32), new Color(0x8E, 0x24, 0xAA),
            new Color(0x00, 0x83, 0x8F), new Color(0xC6, 0x28, 0x28)
    };

    public static final Font H1    = new Font("SansSerif", Font.BOLD, 22);
    public static final Font H2    = new Font("SansSerif", Font.BOLD, 16);
    public static final Font BODY  = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font KPI   = new Font("SansSerif", Font.BOLD, 21);
    public static final Font MONO  = new Font("Monospaced", Font.PLAIN, 13);

    private Theme() {
    }

    /** Flat navigation button for the sidebar. */
    public static JButton sidebarButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setForeground(Color.WHITE);
        b.setBackground(PRIMARY);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setHorizontalAlignment(JButton.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        return b;
    }

    /** Solid primary call-to-action button. */
    public static JButton primaryButton(String text) {
        return styledButton(text, PRIMARY, Color.WHITE);
    }

    /** Amber accent button (used for the "Generate 80G Receipt" action). */
    public static JButton accentButton(String text) {
        return styledButton(text, ACCENT, new Color(0x40, 0x2A, 0x00));
    }

    /** Light, secondary button. */
    public static JButton ghostButton(String text) {
        JButton b = styledButton(text, Color.WHITE, PRIMARY);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return b;
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, DANGER, Color.WHITE);
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    /** Wraps a component in a white, rounded-feel card with padding. */
    public static JPanel card(JComponent content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    /** A KPI tile: big number on top, caption below, coloured left accent. */
    public static JPanel kpiCard(String caption, String value, Color accent) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(CARD);
        Border accentBar = BorderFactory.createMatteBorder(0, 5, 0, 0, accent);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createCompoundBorder(accentBar,
                        BorderFactory.createEmptyBorder(14, 16, 14, 16))));

        JLabel val = new JLabel(value);
        val.setFont(KPI);
        val.setForeground(TEXT);

        JLabel cap = new JLabel(caption.toUpperCase());
        cap.setFont(SMALL);
        cap.setForeground(MUTED);

        p.add(val);
        p.add(cap);
        return p;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(H1);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(H2);
        l.setForeground(PRIMARY_DARK);
        return l;
    }
}
