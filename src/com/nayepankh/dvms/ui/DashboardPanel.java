package com.nayepankh.dvms.ui;

import com.nayepankh.dvms.service.CampaignProgress;
import com.nayepankh.dvms.service.CurrencyUtil;
import com.nayepankh.dvms.service.FoundationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Map;

/** Landing screen: headline numbers, a funds-by-campaign chart and progress. */
public class DashboardPanel extends JPanel {

    private final FoundationService service;
    private final JPanel kpiRow = new JPanel(new GridLayout(1, 5, 14, 0));
    private final BarChartPanel chart = new BarChartPanel();
    private final JPanel progressBox = new JPanel();
    private final JPanel donorsBox = new JPanel();

    public DashboardPanel(FoundationService service) {
        this.service = service;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 18));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel title = Theme.title("Dashboard");
        JLabel sub = new JLabel("Overview of donations, campaigns and volunteers");
        sub.setFont(Theme.SMALL);
        sub.setForeground(Theme.MUTED);
        head.add(title, BorderLayout.NORTH);
        head.add(sub, BorderLayout.SOUTH);

        kpiRow.setOpaque(false);

        JPanel mid = new JPanel(new GridLayout(1, 2, 18, 0));
        mid.setOpaque(false);

        JPanel chartCard = new JPanel(new BorderLayout(0, 8));
        chartCard.setBackground(Theme.CARD);
        chartCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        chartCard.add(Theme.sectionTitle("Funds Raised by Campaign"), BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        progressBox.setLayout(new BoxLayout(progressBox, BoxLayout.Y_AXIS));
        progressBox.setOpaque(false);

        JPanel progressCard = new JPanel(new BorderLayout(0, 8));
        progressCard.setBackground(Theme.CARD);
        progressCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        progressCard.add(Theme.sectionTitle("Campaign Progress"), BorderLayout.NORTH);
        progressCard.add(progressBox, BorderLayout.CENTER);

        mid.add(chartCard);
        mid.add(progressCard);

        donorsBox.setLayout(new BoxLayout(donorsBox, BoxLayout.Y_AXIS));
        donorsBox.setOpaque(false);
        JPanel donorsCard = new JPanel(new BorderLayout(0, 8));
        donorsCard.setBackground(Theme.CARD);
        donorsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        donorsCard.add(Theme.sectionTitle("Top Donors"), BorderLayout.NORTH);
        donorsCard.add(donorsBox, BorderLayout.CENTER);
        donorsCard.setPreferredSize(new Dimension(100, 150));

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(kpiRow, BorderLayout.NORTH);
        center.add(mid, BorderLayout.CENTER);
        center.add(donorsCard, BorderLayout.SOUTH);

        add(head, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    /** Re-pulls all figures from the service. Call after any data change. */
    public void refresh() {
        kpiRow.removeAll();
        kpiRow.add(Theme.kpiCard("Total Raised", CurrencyUtil.formatShort(service.totalRaised()), Theme.PRIMARY));
        kpiRow.add(Theme.kpiCard("Donations", String.valueOf(service.donationCount()), Theme.ACCENT));
        kpiRow.add(Theme.kpiCard("Donors", String.valueOf(service.donorCount()), Theme.SUCCESS));
        kpiRow.add(Theme.kpiCard("Volunteers", String.valueOf(service.volunteerCount()), new Color(0x8E, 0x24, 0xAA)));
        kpiRow.add(Theme.kpiCard("Active Drives", String.valueOf(service.activeCampaignCount()), new Color(0x00, 0x83, 0x8F)));

        chart.setData(service.totalsByCampaign());

        progressBox.removeAll();
        for (CampaignProgress cp : service.campaignProgress()) {
            progressBox.add(progressRow(cp));
            progressBox.add(Box.createVerticalStrut(10));
        }

        donorsBox.removeAll();
        Map<String, Double> top = service.topDonors(5);
        if (top.isEmpty()) {
            donorsBox.add(muted("No donations yet"));
        } else {
            int rank = 1;
            for (Map.Entry<String, Double> e : top.entrySet()) {
                JLabel l = new JLabel(rank++ + ".  " + e.getKey() + "   —   " + CurrencyUtil.format(e.getValue()));
                l.setFont(Theme.BODY);
                l.setForeground(Theme.TEXT);
                l.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
                donorsBox.add(l);
            }
        }

        revalidate();
        repaint();
    }

    private JPanel progressRow(CampaignProgress cp) {
        JPanel row = new JPanel(new BorderLayout(8, 2));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);

        JLabel name = new JLabel(cp.getCampaign().getName());
        name.setFont(Theme.SMALL);
        name.setForeground(Theme.TEXT);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.round(cp.getPercent()));
        bar.setStringPainted(true);
        bar.setString(String.format("%.0f%%  (%s / %s)",
                cp.getPercent(), CurrencyUtil.formatShort(cp.getRaised()),
                CurrencyUtil.formatShort(cp.getCampaign().getGoalAmount())));
        bar.setForeground(Theme.PRIMARY);
        bar.setBackground(Theme.BG);

        row.add(name, BorderLayout.NORTH);
        row.add(bar, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        return row;
    }

    private JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.BODY);
        l.setForeground(Theme.MUTED);
        return l;
    }
}
