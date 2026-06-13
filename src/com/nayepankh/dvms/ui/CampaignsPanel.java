package com.nayepankh.dvms.ui;

import com.nayepankh.dvms.model.Campaign;
import com.nayepankh.dvms.service.CurrencyUtil;
import com.nayepankh.dvms.service.FoundationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

/** Lists campaigns and lets the user create, edit and remove them. */
public class CampaignsPanel extends JPanel {

    private final FoundationService service;
    private final Runnable onDataChanged;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Campaign", "Category", "Goal", "Started", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public CampaignsPanel(FoundationService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 14));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);

        reload();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(Theme.title("Campaigns"), BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton add = Theme.primaryButton("+ New Campaign");
        JButton edit = Theme.ghostButton("Edit");
        JButton delete = Theme.dangerButton("Delete");
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        actions.add(add);
        actions.add(edit);
        actions.add(delete);

        header.add(actions, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(26);
        table.setFont(Theme.BODY);
        table.getTableHeader().setFont(Theme.H2.deriveFont(13f));
        table.removeColumn(table.getColumnModel().getColumn(0)); // hide ID
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return sp;
    }

    private void reload() {
        model.setRowCount(0);
        for (Campaign c : service.listCampaigns()) {
            model.addRow(new Object[]{
                    c.getId(), c.getName(), c.getCategory(),
                    CurrencyUtil.format(c.getGoalAmount()), c.getStartDate(), c.getStatus()});
        }
    }

    private void editSelected() {
        Integer id = selectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Select a campaign to edit.");
            return;
        }
        showForm(service.getCampaign(id));
    }

    private void deleteSelected() {
        Integer id = selectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Select a campaign to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this campaign? Its donations will also be removed.", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteCampaign(id);
            reload();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        }
    }

    /** Shared add/edit dialog. {@code existing} is null when creating a new campaign. */
    private void showForm(Campaign existing) {
        boolean editing = existing != null;

        JTextField name = new JTextField(editing ? existing.getName() : "");
        JComboBox<String> category = new JComboBox<>(Campaign.CATEGORIES);
        JComboBox<String> status = new JComboBox<>(Campaign.STATUSES);
        JTextField goal = new JTextField(editing ? trimAmount(existing.getGoalAmount()) : "");
        JTextField start = new JTextField(editing && existing.getStartDate() != null
                ? existing.getStartDate().toString() : LocalDate.now().toString());
        JTextArea description = new JTextArea(editing ? existing.getDescription() : "", 3, 20);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        if (editing) {
            category.setSelectedItem(existing.getCategory());
            status.setSelectedItem(existing.getStatus());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(label("Name:"));
        form.add(name);
        form.add(label("Category:"));
        form.add(category);
        form.add(label("Goal Amount (Rs):"));
        form.add(goal);
        form.add(label("Start Date (YYYY-MM-DD):"));
        form.add(start);
        form.add(label("Status:"));
        form.add(status);
        form.add(label("Description:"));
        form.add(new JScrollPane(description));

        int ok = JOptionPane.showConfirmDialog(this, form,
                editing ? "Edit Campaign" : "New Campaign",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }

        if (name.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Name is required.");
            return;
        }
        Double goalAmt = parseDouble(goal.getText());
        if (goalAmt == null || goalAmt <= 0) {
            JOptionPane.showMessageDialog(this, "Enter a valid goal amount greater than 0.");
            return;
        }
        LocalDate startDate = parseDate(start.getText());
        if (startDate == null) {
            JOptionPane.showMessageDialog(this, "Enter a valid start date as YYYY-MM-DD.");
            return;
        }

        if (editing) {
            existing.setName(name.getText().trim());
            existing.setCategory((String) category.getSelectedItem());
            existing.setGoalAmount(goalAmt);
            existing.setStartDate(startDate);
            existing.setStatus((String) status.getSelectedItem());
            existing.setDescription(description.getText().trim());
            service.updateCampaign(existing);
        } else {
            service.addCampaign(new Campaign(name.getText().trim(),
                    (String) category.getSelectedItem(), goalAmt, startDate,
                    (String) status.getSelectedItem(), description.getText().trim()));
        }
        reload();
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
        return (Integer) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private String trimAmount(double v) {
        return (v == Math.floor(v)) ? String.valueOf((long) v) : String.valueOf(v);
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
