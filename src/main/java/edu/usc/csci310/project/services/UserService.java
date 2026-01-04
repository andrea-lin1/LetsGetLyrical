package edu.usc.csci310.project.services;

import edu.usc.csci310.project.requests.UserRequest;
import edu.usc.csci310.project.utils.EncryptionUtils;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

@Service
public class UserService {

    private final Connection connection;

    public UserService(Connection connection) {
        this.connection = connection;
    }

    public int addUser(UserRequest request) throws SQLException {
        int exists = checkUsernameExists(request);
        if (exists != -1) {
            throw new SQLException("User already exists");
        }

        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, EncryptionUtils.encrypt(request.getUsername()));
            stmt.setString(2, hashPassword(request.getPassword()));

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (Statement statement = connection.createStatement();
                     ResultSet rs = statement.executeQuery("SELECT last_insert_rowid()")) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    } else {
                        throw new SQLException("Failed to retrieve the generated ID.");
                    }
                }
            } else {
                throw new SQLException("No rows affected during the insert.");
            }
        } catch (Exception e) {
            throw new SQLException(e.getMessage());
        }
    }

    public int checkUsernameExists(UserRequest request) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connection.prepareStatement(sql);
            stmt.setString(1, EncryptionUtils.encrypt(request.getUsername()));
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            } else {
                return -1;
            }
        } catch (Exception e) {
            throw new SQLException(e);
        } finally {
            closeResources(rs, stmt);
        }
    }

    public int checkUserExistsLogin(UserRequest request) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connection.prepareStatement(sql);
            stmt.setString(1, EncryptionUtils.encrypt(request.getUsername()));
            stmt.setString(2, hashPassword(request.getPassword()));
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            } else {
                return -1;
            }
        } catch (Exception e) {
            throw new SQLException(e);
        } finally {
            closeResources(rs, stmt);
        }
    }

    protected void closeResources(ResultSet rs, Statement stmt) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing " + e.getMessage());
            }
        }

        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing " + e.getMessage());
            }
        }
    }

    protected String getHashAlgorithm() {
        return "SHA-256";
    }

    protected String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance(getHashAlgorithm());
            byte[] hashBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
}
