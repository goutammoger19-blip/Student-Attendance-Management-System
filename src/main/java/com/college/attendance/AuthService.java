package com.college.attendance;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public final class AuthService {
    private AuthService() {}

    public static boolean login(String username, String password) {
        String sql = "SELECT password_hash FROM admins WHERE username = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                String expected = rs.getString("password_hash");
                return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    sha256(password).getBytes(StandardCharsets.UTF_8)
                );
            }
        } catch (Exception ex) {
            throw new RuntimeException("Could not sign in. Check the MySQL connection and schema. " + ex.getMessage(), ex);
        }
    }

    private static String sha256(String value) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
            .digest(value.getBytes(StandardCharsets.UTF_8));
        StringBuilder result = new StringBuilder();
        for (byte b : digest) result.append(String.format("%02x", b));
        return result.toString();
    }
}
