package com.nayepankh.dvms.ui;

import com.nayepankh.dvms.dao.DonationSearchCriteria;
import com.nayepankh.dvms.model.Campaign;
import com.nayepankh.dvms.model.Donation;
import com.nayepankh.dvms.model.Donor;
import com.nayepankh.dvms.service.CurrencyUtil;
import com.nayepankh.dvms.service.FoundationService;
import com.nayepankh.dvms.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Records, searches, receipts and exports donations. */
public class DonationsPanel extends JPanel {

    private final FoundationService service;
    private final ReportService reports;
    private final Runnable onDataChanged;

    private final JTextField keywordField = new JTextField(14);
    private final JComboBox<Campaign> campaignFilter = new JComboBox<>();
    private final JTextField minField = new JTextField(7);
    private final JTextField maxField = new JTextField(7);
    private final JTextField fromField = new JTextField(9);
    private final JTextField toField = new JTextField(9);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Receipt No", "Date", "Donor", "Campaign", "Amount", "Mode"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel();

    public DonationsPanel(FoundationService service, Runnable onDataChanged) {
        this.service = service;
        this.reports = new ReportService(service);
        this.onDataChanged = onDataChanged;

        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 14));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);

        reloadCampaignFilter();
        runSearch(new DonationSearchCriteria());
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);

        JLabel title = Theme.title("Donations");
        header.add(title, BorderLayout.NORTH);

        // --- search/filter bar (two explicit rows so it never overlaps below) ---
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.Y_AXIS));
        bar.setBackground(Theme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.setOpaque(false);
        row1.add(label("Search:"));
        row1.add(keywordField);
        row1.add(label("Campaign:"));
        row1.add(campaignFilter);
        row1.add(label("Amount:"));
        row1.add(minField);
        row1.add(new JLabel("to"));
        row1.add(maxField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.setOpaque(false);
        row2.add(label("Date (YYYY-MM-DD):"));
        row2.add(fromField);
        row2.add(new JLabel("to"));
        row2.add(toField);

        bar.add(row1);
        bar.add(row2);

        JButton search = Theme.primaryButton("Search");
        JButton reset = Theme.ghostButton("Reset");
        search.addActionListener(e -> doSearchFromFields());
        reset.addActionListener(e -> {
            keywordField.setText("");
            campaignFilter.setSelectedIndex(0);
            minField.setText("");
            maxField.setText("");
            fromField.setText("");
            toField.setText("");
            runSearch(new DonationSearchCriteria());
        });
        row2.add(search);
        row2.add(reset);

        header.add(bar, BorderLayout.CENTER);

        // --- action buttons ---
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton add = Theme.primaryButton("+ Record Donation");
        JButton receipt = Theme.accentButton("Generate 80G Receipt");
        JButton export = Theme.ghostButton("Export CSV");
        JButton delete = Theme.dangerButton("Delete");
        add.addActionListener(e -> showAddDialog());
        receipt.addActionListener(e -> generateReceipt());
        export.addActionListener(e -> exportCsv());
        delete.addActionListener(e -> deleteSelected());
        actions.add(add);
        actions.add(receipt);
        actions.add(export);
        actions.add(delete);
        actions.add(summary);
        summary.setForeground(Theme.MUTED);
        summary.setFont(Theme.SMALL);

        header.add(actions, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(26);
        table.setFont(Theme.BODY);
        table.getTableHeader().setFont(Theme.H2.deriveFont(13f));
        table.removeColumn(table.getColumnModel().getColumn(0)); // hide ID column
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return sp;
    }

    // ------------------------------------------------------------------
    // Search
    // ------------------------------------------------------------------

    private void doSearchFromFields() {
        DonationSearchCriteria c = new DonationSearchCriteria();
        c.keyword(keywordField.getText());
        Campaign sel = (Campaign) campaignFilter.getSelectedItem();
        if (sel != null && sel.getId() > 0) {
            c.campaignId(sel.getId());
        }
        c.minAmount(parseDouble(minField.getText()));
        c.maxAmount(parseDouble(maxField.getText()));
        c.dateFrom(parseDate(fromField.getText()));
        c.dateTo(parseDate(toField.getText()));
        runSearch(c);
    }

    private void runSearch(DonationSearchCriteria c) {
        List<Donation> list = service.searchDonations(c);
        model.setRowCount(0);
        double total = 0;
        for (Donation d : list) {
            model.addRow(new Object[]{
                    d.getId(), d.getReceiptNo(), d.getDate(), d.getDonorName(),
                    d.getCampaignName(), CurrencyUtil.format(d.getAmount()), d.getPaymentMode()});
            total += d.getAmount();
        }
        summary.setText("   " + list.size() + " donation(s)  •  Total: " + CurrencyUtil.format(total));
    }

    private void reloadCampaignFilter() {
        DefaultComboBoxModel<Campaign> m = new DefaultComboBoxModel<>();
        Campaign all = new Campaign(0, "All Campaigns", "", 0, LocalDate.now(), "", "");
        m.addElement(all);
        for (Campaign c : service.listCampaigns()) {
            m.addElement(c);
        }
        campaignFilter.setModel(m);
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void showAddDialog() {
        List<Donor> donors = service.listDonors();
        List<Campaign> campaigns = service.listCampaigns();
        if (donors.isEmpty() || campaigns.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one donor and campaign first.");
            return;
        }

        JComboBox<Donor> donorBox = new JComboBox<>(donors.toArray(new Donor[0]));
        JComboBox<Campaign> campBox = new JComboBox<>(campaigns.toArray(new Campaign[0]));
        JComboBox<String> modeBox = new JComboBox<>(Donation.PAYMENT_MODES);
        JTextField amount = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(label("Donor:"));
        form.add(donorBox);
        form.add(label("Campaign:"));
        form.add(campBox);
        form.add(label("Amount (Rs):"));
        form.add(amount);
        form.add(label("Date (YYYY-MM-DD):"));
        form.add(date);
        form.add(label("Payment Mode:"));
        form.add(modeBox);

        int ok = JOptionPane.showConfirmDialog(this, form, "Record Donation",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }

        Double amt = parseDouble(amount.getText());
        LocalDate d = parseDate(date.getText());
        if (amt == null || amt <= 0) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount greater than 0.");
            return;
        }
        if (d == null) {
            JOptionPane.showMessageDialog(this, "Enter a valid date as YYYY-MM-DD.");
            return;
        }
        Donor donor = (Donor) donorBox.getSelectedItem();
        Campaign campaign = (Campaign) campBox.getSelectedItem();
        service.addDonation(new Donation(donor.getId(), campaign.getId(), amt, d,
                (String) modeBox.getSelectedItem()));
        afterChange();
        JOptionPane.showMessageDialog(this, "Donation recorded successfully.");
    }

    private void deleteSelected() {
        Integer id = selectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Select a donation to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this donation? This cannot be undone.", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteDonation(id);
            afterChange();
        }
    }

    private void generateReceipt() {
        Integer id = selectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Select a donation to generate its 80G receipt.");
            return;
        }
        Donation d = service.getDonation(id);
        Donor donor = service.getDonor(d.getDonorId());
        String text = reports.eightyGReceipt(d, donor);

        JTextArea area = new JTextArea(text, 26, 60);
        area.setEditable(false);
        area.setFont(Theme.MONO);

        JButton save = Theme.primaryButton("Save to file");
        save.addActionListener(e -> {
            try {
                Path p = reports.saveToFile(text, "Receipt_" + d.getReceiptNo().replace('/', '_') + ".txt");
                JOptionPane.showMessageDialog(this, "Saved to:\n" + p);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage());
            }
        });

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(save);
        content.add(south, BorderLayout.SOUTH);

        JDialog dialog = new JDialog((Frame) null, "80G Donation Receipt", true);
        dialog.getContentPane().add(content);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void exportCsv() {
        DonationSearchCriteria c = new DonationSearchCriteria();
        // export exactly what the current filters show
        c.keyword(keywordField.getText());
        Campaign sel = (Campaign) campaignFilter.getSelectedItem();
        if (sel != null && sel.getId() > 0) {
            c.campaignId(sel.getId());
        }
        c.minAmount(parseDouble(minField.getText()));
        c.maxAmount(parseDouble(maxField.getText()));
        c.dateFrom(parseDate(fromField.getText()));
        c.dateTo(parseDate(toField.getText()));

        String csv = reports.donationsCsv(service.searchDonations(c));
        try {
            Path p = reports.saveToFile(csv, "donations_export.csv");
            JOptionPane.showMessageDialog(this, "Exported to:\n" + p);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not export: " + ex.getMessage());
        }
    }

    private void afterChange() {
        doSearchFromFields();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Integer selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(row);
        return (Integer) model.getValueAt(modelRow, 0);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.SMALL);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private Double parseDouble(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(s.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
