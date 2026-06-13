package com.nayepankh.dvms.dao;

import com.nayepankh.dvms.db.DatabaseManager;
import com.nayepankh.dvms.model.Donor;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Data-access object for {@link Donor} rows. */
public class DonorDAO {

    public int insert(Donor d) {
        String sql = "INSERT INTO donors(name,email,phone,pan,city) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, d);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setId(keys.getInt(1));
                }
            }
            return d.getId();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert donor", e);
        }
    }

    public void update(Donor d) {
        String sql = "UPDATE donors SET name=?,email=?,phone=?,pan=?,city=? WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            bind(ps, d);
            ps.setInt(6, d.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update donor", e);
        }
    }

    public void delete(int id) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("DELETE FROM donors WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete donor", e);
        }
    }

    public Donor findById(int id) {
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement("SELECT * FROM donors WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load donor", e);
        }
    }

    public List<Donor> findAll() {
        return query("SELECT * FROM donors ORDER BY name", null);
    }

    /** Case-insensitive search across name, email, city and PAN. */
    public List<Donor> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String sql = "SELECT * FROM donors WHERE name LIKE ? OR email LIKE ? OR city LIKE ? OR pan LIKE ? ORDER BY name";
        return query(sql, "%" + keyword.trim() + "%");
    }

    private List<Donor> query(String sql, String like) {
        List<Donor> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            if (like != null) {
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, like);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to query donors", e);
        }
        return list;
    }

    private void bind(PreparedStatement ps, Donor d) throws SQLException {
        ps.setString(1, d.getName());
        ps.setString(2, d.getEmail());
        ps.setString(3, d.getPhone());
        ps.setString(4, d.getPan());
        ps.setString(5, d.getCity());
    }

    private Donor map(ResultSet rs) throws SQLException {
        return new Donor(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("pan"),
                rs.getString("city"));
    }
}
