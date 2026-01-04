package edu.usc.csci310.project;

import io.cucumber.java.After;
import io.cucumber.java.Before;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Hooks {

    public static final String ROOT_URL = "https://localhost:8080";

    @Before
    public void setUp() {
        try {
            // Set up the database
            Connection connection = DriverManager.getConnection("jdbc:sqlite:data.db");
            try (Statement stmt = connection.createStatement()) {
                String dropUsersTableSQL = "DROP TABLE IF EXISTS users";
                stmt.executeUpdate(dropUsersTableSQL);

                String dropUserSongsTableSQL = "DROP TABLE IF EXISTS userSongs";
                stmt.executeUpdate(dropUserSongsTableSQL);

                String dropFriendsTableSQL = "DROP TABLE IF EXISTS friends";
                stmt.executeUpdate(dropFriendsTableSQL);

                System.out.println("Cleared tables");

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

                System.out.println("Table users created");

                String addUserSQL = "INSERT INTO users (username, password, favorites_is_private)" +
                        "VALUES ('V7YVGg4ea6ef1GpuxV4u3g==', 'a109e36947ad56de1dca1cc49f0ef8ac9ad9a7b1aa0df41fb3c4cb73c1ff01ea', 1)";
                stmt.executeUpdate(addUserSQL);

                String addSongSQL = "INSERT INTO userSongs (user_id, song_title, artist, year, position)" +
                        "VALUES (1, 'cardigan', 'Taylor Swift', 'Unknown', 1)";
                stmt.executeUpdate(addSongSQL);

                String addSongSQL2 = "INSERT INTO userSongs (user_id, song_title, artist, year, position)" +
                        "VALUES (1, 'Please Please Please', 'Sabrina Carpenter', '2024', 2)";
                stmt.executeUpdate(addSongSQL2);

                // Add user2 in Hooks.java
                String addUser2SQL = "INSERT INTO users (username, password, favorites_is_private)" +
                        "VALUES ('VOXEbjuLAnHT26HFKPadNg==', 'dee929106f79187aaec49237f92599c6908b5206468923d4f98f4f04e5ca8ae3', 0)";
                stmt.executeUpdate(addUser2SQL);

                String addUser3SQL = "INSERT INTO users (username, password, favorites_is_private)" +
                        "VALUES ('JdJKfKCpUC6FjgDsv2yYgA==', '4f7eb809c2328b53473786df708778444f9ee7535183174daad6a9ce9dd87bac', 1)";
                stmt.executeUpdate(addUser3SQL);

                String addUser4SQL = "INSERT INTO users (username, password, favorites_is_private)" +
                        "VALUES ('3RH+qT7Hxld+GVn0PB0TYg==', '4f7eb809c2328b53473786df708778444f9ee7535183174daad6a9ce9dd87bac', 0)";
                stmt.executeUpdate(addUser4SQL);

                String addFriendsSQL = "INSERT INTO friends (user_id, friends_list)" +
                        "VALUES (1, ' 2 3 4')";
                stmt.executeUpdate(addFriendsSQL);

                String addUser2Song = "INSERT INTO userSongs (user_id, song_title, artist, year, position) " +
                        "VALUES (2, 'Fortnight', 'Taylor Swift', '2024', 1)";
                stmt.executeUpdate(addUser2Song);

                String addUser2Song2 = "INSERT INTO userSongs (user_id, song_title, artist, year, position)" +
                        "VALUES (2, 'Please Please Please', 'Sabrina Carpenter', '2024', 2)";
                stmt.executeUpdate(addUser2Song2);

            }
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to set up database", e);
        }
    }

    @After
    public void tearDown() {
        // Quit the driver after each scenario
        WebDriverManager.quitDriver();
    }
}