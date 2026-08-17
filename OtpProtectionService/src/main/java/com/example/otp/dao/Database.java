
package com.example.otp.dao;
import java.sql.*;
public class Database {
    private static final String URL = "jdbc:postgresql://localhost:5432/otp_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    public static Connection getConnection() throws SQLException { return DriverManager.getConnection(URL, USER, PASSWORD); }
    public static void initDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS users (id SERIAL PRIMARY KEY, username VARCHAR(255) UNIQUE NOT NULL, password_hash VARCHAR(255) NOT NULL, role VARCHAR(50) NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS otp_config (id SERIAL PRIMARY KEY, ttl_seconds INT NOT NULL, code_length INT NOT NULL)");
            stmt.execute("INSERT INTO otp_config (id, ttl_seconds, code_length) SELECT 1, 300, 6 WHERE NOT EXISTS (SELECT 1 FROM otp_config WHERE id = 1)");
            stmt.execute("CREATE TABLE IF NOT EXISTS otp_codes (id SERIAL PRIMARY KEY, user_id INT REFERENCES users(id) ON DELETE CASCADE, operation_id VARCHAR(255) NOT NULL, code VARCHAR(50) NOT NULL, status VARCHAR(50) NOT NULL, expires_at TIMESTAMP NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS sessions (token VARCHAR(255) PRIMARY KEY, user_id INT REFERENCES users(id) ON DELETE CASCADE, expires_at TIMESTAMP NOT NULL)");
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}