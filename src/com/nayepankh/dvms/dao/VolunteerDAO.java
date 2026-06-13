package com.nayepankh.dvms.dao;

import com.nayepankh.dvms.db.DatabaseManager;
import com.nayepankh.dvms.model.Volunteer;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Data-access object for {@link Volunteer} rows. */
public class VolunteerDAO {

    private static final String SELECT_JOIN =
            "SELECT v.*, c.name AS campaign_name FROM volunteers v "
            + "LEFT JOIN campaigns c ON v.campaign_id = c.id ";

    public int insert(Volunteer v) {
        String sql = "INSERT INTO volunteers(name,email,phone,city,skill,campaign_id,join_date,status) "
                + "VALUES(?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, v);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    v.setId(keys.getInt(1));
                }
            }
            return v.getId();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert volunteer", e);
        }
    }

    public void update(Volunteer v) {
        String sql = "UPDATE volunteers SET name=?,email=?,phone=?,city=?,skill=?,campaign_id=?,join_date=?,status=? WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            bind(ps, v);
            ps.setInt(9, v.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update volunteer", e);
        }
    }

    public void delete(int id) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("DELETE FROM volunteers WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete volunteer", e);
        }
    }

    public List<Volunteer> findAll() {
        return runQuery(SELECT_JOIN + "ORDER BY v.name", new ArrayList<>());
    }

    /**
     * Search volunteers by free-text keyword (name / email / city) plus
     * optional skill and status filters. Pass {@code null} to ignore a filter.
     */
    public List<Volunteer> search(String keyword, String skill, String status) {
        StringBuilder sql = new StringBuilder(SELECT_JOIN + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (v.name LIKE ? OR v.email LIKE ? OR v.city LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (skill != null && !skill.isBlank()) {
            sql.append("AND v.skill = ? ");
            params.add(skill);
        }
        if (status != null && !status.isBlank()) {
            sql.append("AND v.status = ? ");
            params.add(status);
        }
        sql.append("ORDER BY v.name");
        return runQuery(sql.toString(), params);
    }

    private List<Volunteer> runQuery(String sql, List<Object> params) {
        List<Volunteer> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to query volunteers", e);
        }
        return list;
    }

    private void bind(PreparedStatement ps, Volunteer v) throws SQLException {
        ps.setString(1, v.getName());
        ps.setString(2, v.getEmail());
        ps.setString(3, v.getPhone());
        ps.setString(4, v.getCity());
        ps.setString(5, v.getSkill());
        if (v.getCampaignId() > 0) {
            ps.setInt(6, v.getCampaignId());
        } else {
            ps.setNull(6, java.sql.Types.INTEGER);
        }
        ps.setString(7, v.getJoinDate() == null ? null : v.getJoinDate().toString());
        ps.setString(8, v.getStatus());
    }

    private Volunteer map(ResultSet rs) throws SQLException {
        String jd = rs.getString("join_date");
        Volunteer v = new Volunteer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("city"),
                rs.getString("skill"),
                rs.getInt("campaign_id"),
                jd == null ? null : LocalDate.parse(jd),
                rs.getString("status"));
        v.setCampaignName(rs.getString("campaign_name"));
        return v;
    }
}
