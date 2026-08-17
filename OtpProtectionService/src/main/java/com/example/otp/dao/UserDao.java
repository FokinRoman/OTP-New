
package com.example.otp.dao;
import com.example.otp.model.User;
import java.sql.*;
import java.util.*;
public class UserDao {
    public boolean createUser(String u, String p, String r) {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u); ps.setString(2, p); ps.setString(3, r);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { return false; }
    }
    public User findByUsername(String u) {
        String sql = "SELECT id, username, password_hash, role FROM users WHERE username = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u); ResultSet rs = ps.executeQuery();
            if (rs.next()) return new User(rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"), rs.getString("role"));
        } catch (Exception e) {} return null;
    }
    public boolean adminExists() {
        try (Connection conn = Database.getConnection(); Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")) {
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) {} return false;
    }
    public List<User> findAllNonAdmins() {
        List<User> list = new ArrayList<>();
        try (Connection conn = Database.getConnection(); Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT id, username, password_hash, role FROM users WHERE role != 'ADMIN'")) {
            while (rs.next()) list.add(new User(rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"), rs.getString("role")));
        } catch (Exception e) {} return list;
    }
    public void deleteUser(Long id) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setLong(1, id); ps.executeUpdate();
        } catch (Exception e) {}
    }
}