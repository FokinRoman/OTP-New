
package com.example.otp.dao;
import com.example.otp.model.*;
import java.sql.*;
import java.time.LocalDateTime;
public class OtpDao {
    public OtpConfig getConfig() {
        try (Connection conn = Database.getConnection(); Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT ttl_seconds, code_length FROM otp_config WHERE id = 1")) {
            if (rs.next()) return new OtpConfig(rs.getInt("ttl_seconds"), rs.getInt("code_length"));
        } catch (Exception e) {} return new OtpConfig(300, 6);
    }
    public void updateConfig(int t, int l) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE otp_config SET ttl_seconds = ?, code_length = ? WHERE id = 1")) {
            ps.setInt(1, t); ps.setInt(2, l); ps.executeUpdate();
        } catch (Exception e) {}
    }
    public void saveOtp(Long uid, String opId, String code, LocalDateTime exp) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO otp_codes (user_id, operation_id, code, status, expires_at) VALUES (?, ?, ?, 'ACTIVE', ?)")) {
            ps.setLong(1, uid); ps.setString(2, opId); ps.setString(3, code); ps.setTimestamp(4, Timestamp.valueOf(exp)); ps.executeUpdate();
        } catch (Exception e) {}
    }
    public OtpCode findActiveByOperation(Long uid, String opId) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM otp_codes WHERE user_id = ? AND operation_id = ? AND status = 'ACTIVE'")) {
            ps.setLong(1, uid); ps.setString(2, opId); ResultSet rs = ps.executeQuery();
            if (rs.next()) return new OtpCode(rs.getLong("id"), rs.getLong("user_id"), rs.getString("operation_id"), rs.getString("code"), rs.getString("status"), rs.getTimestamp("expires_at").toLocalDateTime());
        } catch (Exception e) {} return null;
    }
    public void updateStatus(Long id, String status) {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE otp_codes SET status = ? WHERE id = ?")) {
            ps.setString(1, status); ps.setLong(2, id); ps.executeUpdate();
        } catch (Exception e) {}
    }
    public void expireOldCodes() {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE otp_codes SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND expires_at < ?")) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now())); ps.executeUpdate();
        } catch (Exception e) {}
    }
}