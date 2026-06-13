package com.nayepankh.dvms.dao;

import com.nayepankh.dvms.db.DatabaseManager;
import com.nayepankh.dvms.model.Campaign;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Data-access object for {@link Campaign} rows. */
public class CampaignDAO {

    public int insert(Campaign c) {
        String sql = "INSERT INTO campaigns(name,category,goal_amount,start_date,status,description) "
                + "VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getCategory());
            ps.setDouble(3, c.getGoalAmount());
            ps.setString(4, c.getStartDate().toString());
            ps.setString(5, c.getStatus());
            ps.setString(6, c.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
            return c.getId();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert campaign", e);
        }
    }

    public void update(Campaign c) {
        String sql = "UPDATE campaigns SET name=?,category=?,goal_amount=?,start_date=?,status=?,description=? WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getCategory());
            ps.setDouble(3, c.getGoalAmount());
            ps.setString(4, c.getStartDate().toString());
            ps.setString(5, c.getStatus());
            ps.setString(6, c.getDescription());
            ps.setInt(7, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update campaign", e);
        }
    }

    public void delete(int id) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("DELETE FROM campaigns WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete campaign", e);
        }
    }

    public Campaign findById(int id) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("SELECT * FROM campaigns WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load campaign", e);
        }
    }

    public List<Campaign> findAll() {
        List<Campaign> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("SELECT * FROM campaigns ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to list campaigns", e);
        }
        return list;
    }

    private Campaign map(ResultSet rs) throws SQLException {
        return new Campaign(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getDouble("goal_amount"),
                LocalDate.parse(rs.getString("start_date")),
                rs.getString("status"),
                rs.getString("description"));
    }
}
