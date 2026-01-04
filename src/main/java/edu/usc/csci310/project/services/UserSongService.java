package edu.usc.csci310.project.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserSongService {

    private final Connection connection;

    @Autowired
    public UserSongService(Connection connection) {
        this.connection = connection;
    }

    /**
     * Get all songs for a specific user
     */
    public List<Map<String, Object>> getSongsByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM userSongs WHERE user_id = ? ORDER BY position ASC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            List<Map<String, Object>> songs = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> song = new HashMap<>();
                song.put("song_id", rs.getInt("song_id"));
                song.put("user_id", rs.getInt("user_id"));
                song.put("song_title", rs.getString("song_title"));
                song.put("artist", rs.getString("artist"));
                song.put("year", rs.getString("year"));
                song.put("position", rs.getInt("position"));
                songs.add(song);
            }

            return songs;
        }
    }

    public boolean deleteSongWithExplicitExceptionHandling(int songId, int userId) throws SQLException {
        PreparedStatement checkStmt = null;
        ResultSet rs = null;
        boolean songBelongsToUser = false;

        try {
            String checkSql = "SELECT user_id FROM userSongs WHERE song_id = ?";
            checkStmt = connection.prepareStatement(checkSql);
            checkStmt.setInt(1, songId);
            rs = checkStmt.executeQuery();

            if (rs.next()) {
                int songUserId = rs.getInt("user_id");
                if (songUserId != userId) {
                    return false; // Song doesn't belong to this user
                } else {
                    songBelongsToUser = true; // Song belongs to user, proceed with deletion
                }
            } else {
                return false; // Song doesn't exist
            }
        } catch (SQLException e) {
            throw e;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                }
            }
            if (checkStmt != null) {
                try {
                    checkStmt.close();
                } catch (SQLException e) {
                }
            }
        }

        // If we got here, the song exists and belongs to the user
        PreparedStatement deleteStmt = null;
        int rowsDeleted = 0;

        try {
            // Delete the song
            String deleteSql = "DELETE FROM userSongs WHERE song_id = ?";
            deleteStmt = connection.prepareStatement(deleteSql);
            deleteStmt.setInt(1, songId);
            rowsDeleted = deleteStmt.executeUpdate();
            reorderRemainingPositions(userId);
        } catch (SQLException e) {
            throw e;
        } finally {
            if (deleteStmt != null) {
                try {
                    deleteStmt.close();
                } catch (SQLException e) {
                }
            }
        }

        return rowsDeleted > 0;
    }

    /**
     * Delete all songs for a user
     */
    public void deleteAllSongs(int userId) throws SQLException {
        String sql = "DELETE FROM userSongs WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    /**
     * Checks if both songs belong to the user
     * @return true if both songs belong to the user, false otherwise
     */
    boolean checkSongsBelongToUser(int songId1, int songId2, int userId) throws SQLException {
        PreparedStatement checkStmt = null;
        ResultSet rs = null;
        try {
            String checkSql = "SELECT COUNT(*) as count FROM userSongs WHERE song_id IN (?, ?) AND user_id = ?";
            checkStmt = connection.prepareStatement(checkSql);
            checkStmt.setInt(1, songId1);
            checkStmt.setInt(2, songId2);
            checkStmt.setInt(3, userId);
            rs = checkStmt.executeQuery();

            return rs.next() && rs.getInt("count") == 2;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                }
            }
            if (checkStmt != null) {
                try {
                    checkStmt.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    /**
     * Updates song positions within a transaction
     * @return true if the update was successful
     */
    boolean updateSongPositions(int songId1, int position1, int songId2, int position2) throws SQLException {
        connection.setAutoCommit(false);
        try {
            String updateSql = "UPDATE userSongs SET position = ? WHERE song_id = ?";

            // First, set both to temporary negative positions to avoid unique constraint violations
            try (PreparedStatement tempStmt1 = connection.prepareStatement(updateSql)) {
                tempStmt1.setInt(1, -position1);  // Temporary negative position
                tempStmt1.setInt(2, songId1);
                tempStmt1.executeUpdate();
            }

            try (PreparedStatement tempStmt2 = connection.prepareStatement(updateSql)) {
                tempStmt2.setInt(1, -position2);  // Temporary negative position
                tempStmt2.setInt(2, songId2);
                tempStmt2.executeUpdate();
            }

            // Then set to their final positions
            try (PreparedStatement updateStmt1 = connection.prepareStatement(updateSql)) {
                updateStmt1.setInt(1, position1);
                updateStmt1.setInt(2, songId1);
                updateStmt1.executeUpdate();
            }

            try (PreparedStatement updateStmt2 = connection.prepareStatement(updateSql)) {
                updateStmt2.setInt(1, position2);
                updateStmt2.setInt(2, songId2);
                updateStmt2.executeUpdate();
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    /**
     * Reorder songs by swapping their positions
     * Returns true if reordering was successful, false if any song doesn't belong to the user
     */
    public boolean reorderSongs(int songId1, int position1, int songId2, int position2, int userId) throws SQLException {
        if (!checkSongsBelongToUser(songId1, songId2, userId)) {
            return false; // At least one song doesn't belong to this user
        }
        return updateSongPositions(songId1, position1, songId2, position2);
    }

    /**
     * Get the user's privacy setting for favorites
     */
    public boolean getFavoritesPrivacySetting(int userId) throws SQLException {
        String sql = "SELECT favorites_is_private FROM users WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getBoolean("favorites_is_private");
            } else {
                throw new SQLException("User not found");
            }
        }
    }

    /**
     * Update the user's privacy setting for favorites
     */
    public void updateFavoritesPrivacySetting(int userId, boolean isPrivate) throws SQLException {
        String sql = "UPDATE users SET favorites_is_private = ? WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, isPrivate);
            stmt.setInt(2, userId);
            int rowsUpdated = stmt.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException("User not found or update failed");
            }
        }
    }

    /**
     * Reorder remaining positions after deletion to keep them sequential
     */
    private void reorderRemainingPositions(int userId) throws SQLException {
        String selectSql = "SELECT song_id FROM userSongs WHERE user_id = ? ORDER BY position ASC";
        try (PreparedStatement selectStmt = connection.prepareStatement(selectSql)) {
            selectStmt.setInt(1, userId);
            ResultSet rs = selectStmt.executeQuery();

            int newPosition = 1;
            String updateSql = "UPDATE userSongs SET position = ? WHERE song_id = ?";

            while (rs.next()) {
                int songId = rs.getInt("song_id");
                try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, newPosition);
                    updateStmt.setInt(2, songId);
                    updateStmt.executeUpdate();
                }
                newPosition++;
            }
        }
    }

    public boolean addSong(int userId, String title, String artist, String year) throws SQLException {
        // First, check if the song already exists for this user
        String checkSql = "SELECT COUNT(*) FROM userSongs WHERE user_id = ? AND song_title = ? AND artist = ?";
        PreparedStatement checkStmt = null;
        ResultSet rs = null;
        boolean songExists = false;

        try {
            checkStmt = connection.prepareStatement(checkSql);
            checkStmt.setInt(1, userId);
            checkStmt.setString(2, title);
            checkStmt.setString(3, artist);
            rs = checkStmt.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                // Already exists! Don't add again.
                songExists = true;
            }
        } finally {
            // Close resources with explicit exception handling
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    // Log or handle the exception
                }
            }
            if (checkStmt != null) {
                try {
                    checkStmt.close();
                } catch (SQLException e) {
                    // Log or handle the exception
                }
            }
        }

        if (songExists) {
            return false;
        }

        // Otherwise, insert the song
        String insertSql = "INSERT INTO userSongs (user_id, song_title, artist, year, position) VALUES (?, ?, ?, ?, " +
                "(SELECT COALESCE(MAX(position), 0) + 1 FROM userSongs WHERE user_id = ?))";
        try (PreparedStatement stmt = connection.prepareStatement(insertSql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, title);
            stmt.setString(3, artist);
            stmt.setString(4, year);
            stmt.setInt(5, userId);
            stmt.executeUpdate();
        }

        return true;
    }

    public Map<String, String> getArtistAndYearBySongTitle(String songTitle) throws SQLException {
        String sql = "SELECT artist, year FROM userSongs WHERE song_title = ? LIMIT 1";
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            stmt = connection.prepareStatement(sql);
            stmt.setString(1, songTitle);
            rs = stmt.executeQuery();

            Map<String, String> result = new HashMap<>();
            if (rs.next()) {
                result.put("artist", rs.getString("artist"));
                result.put("year", rs.getString("year"));
            } else {
                result.put("artist", "Unknown");
                result.put("year", "Unknown");
            }
            return result;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    // Log or handle the exception
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    // Log or handle the exception
                }
            }
        }
    }

}