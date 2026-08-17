
package com.example.otp.dao;
import java.sql.*;
import java.time.LocalDateTime;
public class SessionDao {
    public void saveSession(String token, Long uid, LocalDateTime exp) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO sessions (token, user_id, expires_at) VALUES (?, ?, ?)")) {
            ps.setString(1, token); ps.setLong(2, uid); ps.setTimestamp(3, Timestamp.valueOf(exp)); ps.executeUpdate();
        } catch (Exception e) {}
    }
    public Long getUserIdByToken(String token) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM sessions WHERE token = ? AND expires_at > ?")) {
            ps.setString(1, token); ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now())); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getLong("user_id");
        } catch (Exception e) {} return null;
    }
}