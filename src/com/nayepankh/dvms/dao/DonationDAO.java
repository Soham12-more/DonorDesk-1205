package com.nayepankh.dvms.dao;

import com.nayepankh.dvms.db.DatabaseManager;
import com.nayepankh.dvms.model.Donation;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Data-access object for {@link Donation} rows, including reporting aggregates. */
public class DonationDAO {

    /** Base SELECT that joins in the donor and campaign names for display. */
    private static final String SELECT_JOIN =
            "SELECT d.*, dn.name AS donor_name, c.name AS campaign_name "
            + "FROM donations d "
            + "JOIN donors dn   ON d.donor_id = dn.id "
            + "JOIN campaigns c ON d.campaign_id = c.id ";

    public int insert(Donation d) {
        String sql = "INSERT INTO donations(donor_id,campaign_id,amount,donation_date,payment_mode) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getDonorId());
            ps.setInt(2, d.getCampaignId());
            ps.setDouble(3, d.getAmount());
            ps.setString(4, d.getDate().toString());
            ps.setString(5, d.getPaymentMode());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setId(keys.getInt(1));
                }
            }
            // Generate a stable receipt number now that we have the id.
            String receipt = String.format("NPF/%d/%06d", d.getDate().getYear(), d.getId());
            d.setReceiptNo(receipt);
            try (PreparedStatement up = DatabaseManager.getConnection()
                    .prepareStatement("UPDATE donations SET receipt_no=? WHERE id=?")) {
                up.setString(1, receipt);
                up.setInt(2, d.getId());
                up.executeUpdate();
            }
            return d.getId();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert donation", e);
        }
    }

    public void delete(int id) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("DELETE FROM donations WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete donation", e);
        }
    }

    public Donation findById(int id) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(SELECT_JOIN + "WHERE d.id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load donation", e);
        }
    }

    public List<Donation> findAll() {
        return search(new DonationSearchCriteria());
    }

    /**
     * Flexible search. Builds a parameterised WHERE clause from whichever
     * filters are set on the criteria object.
     */
    public List<Donation> search(DonationSearchCriteria c) {
        StringBuilder sql = new StringBuilder(SELECT_JOIN + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (c.getKeyword() != null && !c.getKeyword().isBlank()) {
            sql.append("AND (dn.name LIKE ? OR d.receipt_no LIKE ?) ");
            String like = "%" + c.getKeyword().trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (c.getCampaignId() != null) {
            sql.append("AND d.campaign_id = ? ");
            params.add(c.getCampaignId());
        }
        if (c.getDateFrom() != null) {
            sql.append("AND d.donation_date >= ? ");
            params.add(c.getDateFrom().toString());
        }
        if (c.getDateTo() != null) {
            sql.append("AND d.donation_date <= ? ");
            params.add(c.getDateTo().toString());
        }
        if (c.getMinAmount() != null) {
            sql.append("AND d.amount >= ? ");
            params.add(c.getMinAmount());
        }
        if (c.getMaxAmount() != null) {
            sql.append("AND d.amount <= ? ");
            params.add(c.getMaxAmount());
        }
        sql.append("ORDER BY d.donation_date DESC, d.id DESC");

        List<Donation> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search donations", e);
        }
        return list;
    }

    // ----------------------------------------------------------------------
    // Aggregations used by the dashboard and reports
    // ----------------------------------------------------------------------

    public double totalRaised() {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM donations");
    }

    public double raisedForCampaign(int campaignId) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("SELECT COALESCE(SUM(amount),0) FROM donations WHERE campaign_id=?")) {
            ps.setInt(1, campaignId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to total campaign donations", e);
        }
    }

    public int countAll() {
        return (int) scalar("SELECT COUNT(*) FROM donations");
    }

    /** Total raised per campaign name, ordered high to low. */
    public Map<String, Double> totalsByCampaign() {
        String sql = "SELECT c.name AS k, SUM(d.amount) AS v FROM donations d "
                + "JOIN campaigns c ON d.campaign_id=c.id GROUP BY c.id ORDER BY v DESC";
        return groupSum(sql);
    }

    /** Total raised per campaign category, ordered high to low. */
    public Map<String, Double> totalsByCategory() {
        String sql = "SELECT c.category AS k, SUM(d.amount) AS v FROM donations d "
                + "JOIN campaigns c ON d.campaign_id=c.id GROUP BY c.category ORDER BY v DESC";
        return groupSum(sql);
    }

    /** Total raised per calendar month (YYYY-MM), chronological. */
    public Map<String, Double> totalsByMonth() {
        String sql = "SELECT strftime('%Y-%m', donation_date) AS k, SUM(amount) AS v "
                + "FROM donations GROUP BY k ORDER BY k";
        return groupSum(sql);
    }

    private Map<String, Double> groupSum(String sql) {
        Map<String, Double> map = new LinkedHashMap<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("k"), rs.getDouble("v"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to aggregate donations", e);
        }
        return map;
    }

    private double scalar(String sql) {
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to run aggregate query", e);
        }
    }

    private Donation map(ResultSet rs) throws SQLException {
        Donation d = new Donation(
                rs.getInt("id"),
                rs.getInt("donor_id"),
                rs.getInt("campaign_id"),
                rs.getDouble("amount"),
                LocalDate.parse(rs.getString("donation_date")),
                rs.getString("payment_mode"),
                rs.getString("receipt_no"));
        d.setDonorName(rs.getString("donor_name"));
        d.setCampaignName(rs.getString("campaign_name"));
        return d;
    }
}
