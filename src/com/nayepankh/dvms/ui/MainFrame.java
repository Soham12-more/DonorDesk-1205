package com.nayepankh.dvms.ui;

import com.nayepankh.dvms.service.FoundationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Application shell: a coloured sidebar for navigation, a header strip with the
 * foundation's name, and a {@link CardLayout} content area that swaps between the
 * five feature panels. Editing data in any panel refreshes the dashboard so the
 * KPIs and charts always reflect the latest state.
 */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeKey;

    private final DashboardPanel dashboard;

    public MainFrame(FoundationService service) {
        super("NayePankh DVMS — Donation & Volunteer Management System");

        dashboard = new DashboardPanel(service);
        // The dashboard is refreshed whenever data changes elsewhere.
        Runnable refresh = dashboard::refresh;

        content.setBackground(Theme.BG);
        content.add(dashboard, "Dashboard");
        content.add(new DonationsPanel(service, refresh), "Donations");
        content.add(new CampaignsPanel(service, refresh), "Campaigns");
        content.add(new VolunteersPanel(service, refresh), "Volunteers");
        content.add(new ReportsPanel(service), "Reports");

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildHeader(), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        select("Dashboard");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setSize(1180, 760);
        setLocationRelativeTo(null);
    }


    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JLabel name = new JLabel("  NayePankh Foundation");
        name.setFont(Theme.H2);
        name.setForeground(Theme.PRIMARY_DARK);
        name.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel tagline = new JLabel("Donation & Volunteer Management   ");
        tagline.setFont(Theme.SMALL);
        tagline.setForeground(Theme.MUTED);

        header.add(name, BorderLayout.WEST);
        header.add(tagline, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.PRIMARY);
        side.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        side.setPreferredSize(new Dimension(220, 0));

        JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(Theme.PRIMARY_DARK);
        brand.setMaximumSize(new Dimension(220, 64));
        JLabel logo = new JLabel("  NayePankh");
        logo.setFont(Theme.H1.deriveFont(20f));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));
        brand.add(logo, BorderLayout.CENTER);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);

        for (String key : new String[]{"Dashboard", "Donations", "Campaigns", "Volunteers", "Reports"}) {
            JButton b = Theme.sidebarButton(key);
            b.setMaximumSize(new Dimension(220, 48));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.addActionListener(e -> select(key));
            navButtons.put(key, b);
            side.add(b);
        }

        side.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("<html><div style='padding:12px'>80G &amp; 12A<br>certified NGO</div></html>");
        footer.setFont(Theme.SMALL);
        footer.setForeground(new Color(0xCF, 0xDD, 0xEE));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(footer);
        return side;
    }

    private void select(String key) {
        // Refresh the dashboard each time it is shown so numbers are always current.
        if ("Dashboard".equals(key)) {
            dashboard.refresh();
        }
        cards.show(content, key);
        activeKey = key;
        navButtons.forEach((k, b) ->
                b.setBackground(k.equals(key) ? Theme.PRIMARY_DARK : Theme.PRIMARY));
    }

    /** Programmatically switch to a named section (used by tests/tools). */
    public void navigateTo(String key) {
        select(key);
    }
}
