package edu.usc.csci310.project.services;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import edu.usc.csci310.project.requests.UserRequest;
import edu.usc.csci310.project.utils.EncryptionUtils;
import org.springframework.stereotype.Service;

@Service
public class FriendsService {

    private final Connection connection;
    private final UserService userService;

    public FriendsService(Connection connection, UserService userService) {
        this.connection = connection;
        this.userService = userService;
    }

    public void addFriend(int userId, String friendName) throws SQLException {
        UserRequest request = new UserRequest();
        request.setUsername(friendName);

        int friendId = userService.checkUsernameExists(request);
        if (friendId == -1) {
            return;
        }

        String currentFriends = getFriendsListString(userId);
        String[] friendIds = currentFriends.trim().split(" ");
        for (String id : friendIds) {
            if (id.equals(String.valueOf(friendId))) {
                return;
            }
        }

        String updatedFriends;
        if (currentFriends.isBlank()) {
            updatedFriends = String.valueOf(friendId);
        } else {
            updatedFriends = currentFriends + " " + friendId;
        }

        String sql = "UPDATE friends SET friends_list = ? WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, updatedFriends);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    public String getFriendsListString(Integer userId) throws SQLException {
        // First try to get existing friends list
        String sql = "SELECT * FROM friends WHERE user_id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String result = rs.getString("friends_list");
                rs.close();
                stmt.close();
                return result;
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            // Just log the exception and continue to create a new entry
            System.out.println(e.getMessage());
        }

        // If we get here, either the user doesn't have a friends list or an error occurred
        // In either case, create a new empty friends list
        sql = "INSERT INTO friends (user_id, friends_list) VALUES (?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setString(2, "");
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) {
            // If insert fails, log and re-throw
            System.out.println("Failed to create friends list: " + e.getMessage());
            throw e;
        }

        return "";
    }

    public String[] getFriendsList(Integer userId) throws SQLException {
        String idString = getFriendsListString(userId);
        if (idString.isBlank()) {
            return new String[0];
        }

        String[] idArray = idString.trim().split(" ");
        String[] friendsList = new String[idArray.length];

        for (int i = 0; i < idArray.length; i++) {
            String sql = "SELECT username FROM users WHERE user_id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, Integer.parseInt(idArray[i]));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        friendsList[i] = EncryptionUtils.decrypt(rs.getString("username"));
                    } else {
                        friendsList[i] = null;
                    }
                } catch (Exception e) {
                    throw new SQLException(e);
                }
            }
        }
        return friendsList;
    }

    public boolean isFavoritesPrivate(String username) throws SQLException {
        String sql = "SELECT favorites_is_private FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            try {
                stmt.setString(1, EncryptionUtils.encrypt(username));
            } catch (Exception e) {
                throw new SQLException(e);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("favorites_is_private");
                } else {
                    throw new SQLException("User not found");
                }
            }
        }
    }

    public List<String> getPublicFavorites(String username) throws SQLException {
        List<String> favorites = new ArrayList<>();
        String encryptedUsername;
        try {
            encryptedUsername = EncryptionUtils.encrypt(username);
        } catch (Exception e) {
            throw new SQLException("Failed to encrypt username", e);
        }

        String userQuery = "SELECT user_id, favorites_is_private FROM users WHERE username = ?";
        Integer userId = null;
        boolean isPrivate = true;

        try (PreparedStatement stmt = connection.prepareStatement(userQuery)) {
            stmt.setString(1, encryptedUsername);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    userId = rs.getInt("user_id");
                    isPrivate = rs.getBoolean("favorites_is_private");
                } else {
                    throw new SQLException("User not found");
                }
            }
        }

        if (isPrivate) {
            throw new SQLException("Favorites list is private");
        }

        String favoritesQuery = "SELECT song_title FROM userSongs WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(favoritesQuery)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    favorites.add(rs.getString("song_title"));
                }
            }
        }

        return favorites;
    }

    public List<String> getPrivateFavorites(String username) throws SQLException {
        String encryptedUsername;
        try {
            encryptedUsername = EncryptionUtils.encrypt(username);
        } catch (Exception e) {
            throw new SQLException("Failed to encrypt username", e);
        }

        Integer userId;
        String userSql = "SELECT user_id FROM users WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(userSql)) {
            stmt.setString(1, encryptedUsername);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("User not found");
                }
                userId = rs.getInt("user_id");
            }
        }

        List<String> favorites = new ArrayList<>();
        String favSql = "SELECT song_title FROM userSongs WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(favSql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    favorites.add(rs.getString("song_title"));
                }
            }
        }

        return favorites;
    }

    public String getUsernameById(Integer userId) throws SQLException {
        String sql = "SELECT username FROM users WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return EncryptionUtils.decrypt(rs.getString("username"));
                } else {
                    throw new SQLException("User not found");
                }
            } catch (Exception e) {
                throw new SQLException(e);
            }
        }
    }
}