package com.nayepankh.dvms.ui;

import com.nayepankh.dvms.model.Campaign;
import com.nayepankh.dvms.model.Volunteer;
import com.nayepankh.dvms.service.FoundationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Lists, searches and manages the foundation's volunteers. */
public class VolunteersPanel extends JPanel {

    /** Sentinel option shown in the assignment combo for an unassigned volunteer. */
    private static final String UNASSIGNED = "— Unassigned —";

    private final FoundationService service;
    private final Runnable onDataChanged;

    private final JTextField keywordField = new JTextField(14);
    private final JComboBox<String> skillFilter = new JComboBox<>();
    private final JComboBox<String> statusFilter = new JComboBox<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Skill", "Assigned Campaign", "City", "Joined", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel();

    public VolunteersPanel(FoundationService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout(0, 14));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);

        buildFilterModels();
        runSearch();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(Theme.title("Volunteers"), BorderLayout.NORTH);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bar.setBackground(Theme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        bar.add(label("Search:"));
        bar.add(keywordField);
        bar.add(label("Skill:"));
        bar.add(skillFilter);
        bar.add(label("Status:"));
        bar.add(statusFilter);

        JButton search = Theme.primaryButton("Search");
        JButton reset = Theme.ghostButton("Reset");
        search.addActionListener(e -> runSearch());
        reset.addActionListener(e -> {
            keywordField.setText("");
            skillFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            runSearch();
        });
        bar.add(search);
        bar.add(reset);
        header.add(bar, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton add = Theme.primaryButton("+ Add Volunteer");
        JButton edit = Theme.ghostButton("Edit");
        JButton delete = Theme.dangerButton("Delete");
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        actions.add(add);
        actions.add(edit);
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
        table.removeColumn(table.getColumnModel().getColumn(0)); // hide ID
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return sp;
    }

    private void buildFilterModels() {
        skillFilter.addItem("All Skills");
        for (String s : Volunteer.SKILLS) {
            skillFilter.addItem(s);
        }
        statusFilter.addItem("All Statuses");
        for (String s : Volunteer.STATUSES) {
            statusFilter.addItem(s);
        }
    }

    private void runSearch() {
        String keyword = keywordField.getText();
        String skill = skillFilter.getSelectedIndex() <= 0 ? null : (String) skillFilter.getSelectedItem();
        String status = statusFilter.getSelectedIndex() <= 0 ? null : (String) statusFilter.getSelectedItem();

        List<Volunteer> list = service.searchVolunteers(keyword, skill, status);
        model.setRowCount(0);
        for (Volunteer v : list) {
            model.addRow(new Object[]{
                    v.getId(), v.getName(), v.getSkill(),
                    v.getCampaignName() == null ? "Unassigned" : v.getCampaignName(),
                    v.getCity(), v.getJoinDate(), v.getStatus()});
        }
        summary.setText("   " + list.size() + " volunteer(s)");
    }

    private void editSelected() {
        Integer id = selectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Select a volunteer to edit.");
            return;
        }
        Volunteer match = null;
        for (Volunteer v : service.listVolunteers()) {
            if (v.getId() == id) {
                match = v;
                break;
            }
        }
        if (match != null) {
            showForm(match);
        }
    }

    private void deleteSelected() {
        Integer id = selectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Select a volunteer to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove this volunteer?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteVolunteer(id);
            runSearch();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        }
    }

    /** Shared add/edit dialog. {@code existing} is null when creating. */
    private void showForm(Volunteer existing) {
        boolean editing = existing != null;

        JTextField name = new JTextField(editing ? existing.getName() : "");
        JTextField email = new JTextField(editing ? existing.getEmail() : "");
        JTextField phone = new JTextField(editing ? existing.getPhone() : "");
        JTextField city = new JTextField(editing ? existing.getCity() : "");
        JComboBox<String> skill = new JComboBox<>(Volunteer.SKILLS);
        JComboBox<String> status = new JComboBox<>(Volunteer.STATUSES);
        JTextField join = new JTextField(editing && existing.getJoinDate() != null
                ? existing.getJoinDate().toString() : LocalDate.now().toString());

        // Campaign assignment combo: an "Unassigned" sentinel followed by every campaign.
        List<Object> options = new ArrayList<>();
        options.add(UNASSIGNED);
        options.addAll(service.listCampaigns());
        JComboBox<Object> campaign = new JComboBox<>(options.toArray());

        if (editing) {
            skill.setSelectedItem(existing.getSkill());
            status.setSelectedItem(existing.getStatus());
            if (existing.getCampaignId() > 0) {
                for (Campaign c : service.listCampaigns()) {
                    if (c.getId() == existing.getCampaignId()) {
                        campaign.setSelectedItem(c);
                        break;
                    }
                }
            }
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(label("Name:"));
        form.add(name);
        form.add(label("Email:"));
        form.add(email);
        form.add(label("Phone:"));
        form.add(phone);
        form.add(label("City:"));
        form.add(city);
        form.add(label("Skill:"));
        form.add(skill);
        form.add(label("Assigned Campaign:"));
        form.add(campaign);
        form.add(label("Join Date (YYYY-MM-DD):"));
        form.add(join);
        form.add(label("Status:"));
        form.add(status);

        int ok = JOptionPane.showConfirmDialog(this, form,
                editing ? "Edit Volunteer" : "Add Volunteer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        if (name.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Name is required.");
            return;
        }
        LocalDate joinDate = parseDate(join.getText());
        if (joinDate == null) {
            JOptionPane.showMessageDialog(this, "Enter a valid join date as YYYY-MM-DD.");
            return;
        }

        Object selectedCampaign = campaign.getSelectedItem();
        int campaignId = (selectedCampaign instanceof Campaign c) ? c.getId() : 0;

        if (editing) {
            existing.setName(name.getText().trim());
            existing.setEmail(email.getText().trim());
            existing.setPhone(phone.getText().trim());
            existing.setCity(city.getText().trim());
            existing.setSkill((String) skill.getSelectedItem());
            existing.setCampaignId(campaignId);
            existing.setJoinDate(joinDate);
            existing.setStatus((String) status.getSelectedItem());
            service.updateVolunteer(existing);
        } else {
            service.addVolunteer(new Volunteer(name.getText().trim(), email.getText().trim(),
                    phone.getText().trim(), city.getText().trim(), (String) skill.getSelectedItem(),
                    campaignId, joinDate, (String) status.getSelectedItem()));
        }
        runSearch();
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

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.SMALL);
        l.setForeground(Theme.TEXT);
        return l;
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
