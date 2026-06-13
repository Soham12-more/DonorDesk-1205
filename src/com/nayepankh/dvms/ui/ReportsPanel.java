package com.nayepankh.dvms.ui;

import com.nayepankh.dvms.service.FoundationService;
import com.nayepankh.dvms.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Generates the foundation's text reports and lets the user save any of them to
 * the {@code reports/} folder. Each report is produced by {@link ReportService}.
 */
public class ReportsPanel extends JPanel {

    private final ReportService reports;

    private final JTextArea viewer = new JTextArea();
    private String currentReport = "";
    private String currentFilename = "report.txt";

    public ReportsPanel(FoundationService service) {
        this.reports = new ReportService(service);

        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 14));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildViewer(), BorderLayout.CENTER);

        showReport(reports.donationSummaryReport(), "donation_summary.txt");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(Theme.title("Reports"), BorderLayout.NORTH);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bar.setBackground(Theme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JButton summary = Theme.primaryButton("Donation Summary");
        JButton progress = Theme.primaryButton("Campaign Progress");
        JButton roster = Theme.primaryButton("Volunteer Roster");
        JButton save = Theme.accentButton("Save to file");

        summary.addActionListener(e ->
                showReport(reports.donationSummaryReport(), "donation_summary.txt"));
        progress.addActionListener(e ->
                showReport(reports.campaignProgressReport(), "campaign_progress.txt"));
        roster.addActionListener(e ->
                showReport(reports.volunteerRosterReport(), "volunteer_roster.txt"));
        save.addActionListener(e -> saveCurrent());

        bar.add(new JLabel("Generate: "));
        bar.add(summary);
        bar.add(progress);
        bar.add(roster);
        bar.add(save);
        header.add(bar, BorderLayout.CENTER);
        return header;
    }

    private JScrollPane buildViewer() {
        viewer.setEditable(false);
        viewer.setFont(Theme.MONO);
        viewer.setMargin(new java.awt.Insets(12, 12, 12, 12));
        JScrollPane sp = new JScrollPane(viewer);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return sp;
    }

    private void showReport(String content, String filename) {
        currentReport = content;
        currentFilename = filename;
        viewer.setText(content);
        viewer.setCaretPosition(0);
    }

    private void saveCurrent() {
        try {
            Path p = reports.saveToFile(currentReport, currentFilename);
            JOptionPane.showMessageDialog(this, "Saved to:\n" + p);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage());
        }
    }
}
