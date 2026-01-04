package edu.usc.csci310.project.services;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Service
public class DatabaseInitializer {

    private final Connection connection;

    @Autowired
    public DatabaseInitializer(Connection connection) {
        this.connection = connection;
    }

    @PostConstruct
    public void initializeDatabase() {
        try (Statement stmt = connection.createStatement()) {
            //Drop all tables
            String dropUsersTableSQL = "DROP TABLE IF EXISTS users";
            stmt.executeUpdate(dropUsersTableSQL);

            String dropUserSongsTableSQL = "DROP TABLE IF EXISTS userSongs";
            stmt.executeUpdate(dropUserSongsTableSQL);

            String dropFriendsTableSQL = "DROP TABLE IF EXISTS friends";
            stmt.executeUpdate(dropFriendsTableSQL);

            // Create users table
            String createUsersTableSQL = "CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT NOT NULL UNIQUE, " +
                    "password TEXT NOT NULL, " +
                    "favorites_is_private BOOLEAN DEFAULT TRUE)";
            stmt.executeUpdate(createUsersTableSQL);

            // Create userSongs table
            String createUserSongsTableSQL = "CREATE TABLE IF NOT EXISTS userSongs (" +
                    "song_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER, " +
                    "song_title TEXT NOT NULL, " +
                    "artist TEXT, " +
                    "year TEXT, " +
                    "position INTEGER, " +
                    "FOREIGN KEY(user_id) REFERENCES users(user_id))";
            stmt.executeUpdate(createUserSongsTableSQL);

            //Create friends table
            String createFriendsTableSQL = "CREATE TABLE IF NOT EXISTS friends (" +
                    "user_id INTEGER, " +
                    "friends_list TEXT, " +
                    "FOREIGN KEY(user_id) REFERENCES users(user_id))";
            stmt.executeUpdate(createFriendsTableSQL);

            System.out.println("Tables dropped and recreated successfully");
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error initializing the database schema", e);
        }
    }
}