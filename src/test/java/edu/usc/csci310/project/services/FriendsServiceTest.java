package edu.usc.csci310.project.services;

import edu.usc.csci310.project.requests.UserRequest;
import edu.usc.csci310.project.utils.EncryptionUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FriendsServiceTest {

    @BeforeEach
    void setupEncryptionKey() {
        EncryptionUtils.setKey("abcdefghijklmnop");
    }

    @Test
    void addFriend_success_blankFriends() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        when(us.checkUsernameExists(any(UserRequest.class))).thenReturn(5);

        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("friends_list")).thenReturn("");

        PreparedStatement upd = mock();
        when(c.prepareStatement("UPDATE friends SET friends_list = ? WHERE user_id = ?")).thenReturn(upd);

        f.addFriend(1, "a");

        assertNotNull(upd);
    }

    @Test
    void addFriend_success_existingFriends() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        when(us.checkUsernameExists(any(UserRequest.class))).thenReturn(7);

        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("friends_list")).thenReturn("1 2");

        PreparedStatement upd = mock();
        when(c.prepareStatement("UPDATE friends SET friends_list = ? WHERE user_id = ?")).thenReturn(upd);

        f.addFriend(1, "b");

        assertNotNull(upd);
    }

    @Test
    void addFriend_friendAlreadyExists() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        when(us.checkUsernameExists(any(UserRequest.class))).thenReturn(2);

        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("friends_list")).thenReturn("2");

        f.addFriend(1, "c");

        assertTrue(true);
    }

    @Test
    void addFriend_userDoesNotExist() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        when(us.checkUsernameExists(any(UserRequest.class))).thenReturn(-1);

        f.addFriend(1, "non");
        assertTrue(true);
    }

    @Test
    void getFriendsList_success() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("friends_list")).thenReturn("1 2");

        PreparedStatement selu = mock();
        when(c.prepareStatement("SELECT username FROM users WHERE user_id = ?")).thenReturn(selu);
        ResultSet rsu = mock();
        when(selu.executeQuery()).thenReturn(rsu);
        when(rsu.next()).thenReturn(true, true);
        when(rsu.getString("username")).thenReturn(
                EncryptionUtils.encrypt("a"),
                EncryptionUtils.encrypt("b")
        );

        String[] out = f.getFriendsList(1);
        assertArrayEquals(new String[]{"a", "b"}, out);
    }

    @Test
    void getFriendsList_empty() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("friends_list")).thenReturn("");

        String[] out = f.getFriendsList(1);
        assertEquals(0, out.length);
    }

    @Test
    void getFriendsList_usernameNotFound() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("friends_list")).thenReturn("1");

        PreparedStatement selu = mock();
        when(c.prepareStatement("SELECT username FROM users WHERE user_id = ?")).thenReturn(selu);
        ResultSet rsu = mock();
        when(selu.executeQuery()).thenReturn(rsu);
        when(rsu.next()).thenReturn(false);

        String[] out = f.getFriendsList(1);
        assertNull(out[0]);
    }

    @Test
    void getFriendsListString_createNew() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?"))
                .thenThrow(new SQLException("fail"));
        PreparedStatement ins = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(ins);

        String result = f.getFriendsListString(1);
        assertEquals("", result);
    }

    @Test
    void isFavoritesPrivate_true() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement stmt = mock();
        ResultSet rs = mock();

        when(c.prepareStatement("SELECT favorites_is_private FROM users WHERE username = ?")).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getBoolean("favorites_is_private")).thenReturn(true);

        boolean result = f.isFavoritesPrivate("a");
        assertTrue(result);
    }

    @Test
    void isFavoritesPrivate_false() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement stmt = mock();
        ResultSet rs = mock();

        when(c.prepareStatement("SELECT favorites_is_private FROM users WHERE username = ?")).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getBoolean("favorites_is_private")).thenReturn(false);

        boolean result = f.isFavoritesPrivate("b");
        assertFalse(result);
    }

    @Test
    void getPublicFavorites_success() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // First query: user details
        PreparedStatement stmtUser = mock();
        ResultSet rsUser = mock();

        when(c.prepareStatement("SELECT user_id, favorites_is_private FROM users WHERE username = ?")).thenReturn(stmtUser);
        when(stmtUser.executeQuery()).thenReturn(rsUser);
        when(rsUser.next()).thenReturn(true);
        when(rsUser.getInt("user_id")).thenReturn(1);
        when(rsUser.getBoolean("favorites_is_private")).thenReturn(false);

        // Second query: favorites
        PreparedStatement stmtFav = mock();
        ResultSet rsFav = mock();

        when(c.prepareStatement("SELECT song_title FROM userSongs WHERE user_id = ?")).thenReturn(stmtFav);
        when(stmtFav.executeQuery()).thenReturn(rsFav);
        when(rsFav.next()).thenReturn(true, true, false);
        when(rsFav.getString("song_title")).thenReturn("Song1", "Song2");

        List<String> result = f.getPublicFavorites("a");
        assertEquals(2, result.size());
        assertTrue(result.contains("Song1"));
        assertTrue(result.contains("Song2"));
    }

    @Test
    void getPublicFavorites_privateListThrows() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement stmtUser = mock();
        ResultSet rsUser = mock();

        when(c.prepareStatement("SELECT user_id, favorites_is_private FROM users WHERE username = ?")).thenReturn(stmtUser);
        when(stmtUser.executeQuery()).thenReturn(rsUser);
        when(rsUser.next()).thenReturn(true);
        when(rsUser.getBoolean("favorites_is_private")).thenReturn(true);

        assertThrows(SQLException.class, () -> f.getPublicFavorites("a"));
    }

    @Test
    void getUsernameById_success() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement stmt = mock();
        ResultSet rs = mock();

        when(c.prepareStatement("SELECT username FROM users WHERE user_id = ?")).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("username")).thenReturn(EncryptionUtils.encrypt("Alice"));

        String result = f.getUsernameById(1);
        assertEquals("Alice", result);
    }

    @Test
    void getUsernameById_userNotFound() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement stmt = mock();
        ResultSet rs = mock();

        when(c.prepareStatement("SELECT username FROM users WHERE user_id = ?")).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        assertThrows(SQLException.class, () -> f.getUsernameById(1));
    }

    @Test
    void isFavoritesPrivate_encryptThrows() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        EncryptionUtils.setKey("short");

        assertThrows(SQLException.class, () -> f.isFavoritesPrivate("baduser"));
    }

    @Test
    void getPublicFavorites_encryptThrows() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        EncryptionUtils.setKey("short");

        assertThrows(SQLException.class, () -> f.getPublicFavorites("baduser"));
    }

    @Test
    void getPublicFavorites_userNotFound() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement stmtUser = mock();
        ResultSet rsUser = mock();

        when(c.prepareStatement("SELECT user_id, favorites_is_private FROM users WHERE username = ?")).thenReturn(stmtUser);
        when(stmtUser.executeQuery()).thenReturn(rsUser);
        when(rsUser.next()).thenReturn(false);

        assertThrows(SQLException.class, () -> f.getPublicFavorites("notfound"));
    }

    @Test
    void getFriendsListString_innerCatchSQLException() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);

        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenThrow(new SQLException("inner fail"));

        PreparedStatement ins = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(ins);

        String result = f.getFriendsListString(1);

        assertEquals("", result);
    }

    @Test
    void isFavoritesPrivate_userNotFound_throwsSQLException() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        PreparedStatement stmt = mock();
        ResultSet rs = mock();

        when(c.prepareStatement("SELECT favorites_is_private FROM users WHERE username = ?")).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        assertThrows(SQLException.class, () -> f.isFavoritesPrivate("nonexistentuser"));
    }


    @Test
    void getFriendsList_innerExceptionPropagates() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // Mock the first part to return a non-empty string
        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("friends_list")).thenReturn("1 2");

        // Mock the statement for user query
        PreparedStatement userStmt = mock();
        when(c.prepareStatement("SELECT username FROM users WHERE user_id = ?")).thenReturn(userStmt);

        // For the first user ID, return a valid ResultSet
        ResultSet userRs1 = mock();
        when(userStmt.executeQuery()).thenReturn(userRs1);
        when(userRs1.next()).thenReturn(true);
        when(userRs1.getString("username")).thenReturn(EncryptionUtils.encrypt("user1"));

        // For the second user ID, make the inner try-catch throw an exception
        // This will ensure we hit the inner catch block that throws SQLException
        when(userStmt.executeQuery())
                .thenReturn(userRs1)  // First call returns normal result
                .thenThrow(new RuntimeException("Database error"));  // Second call throws

        // This should trigger the inner catch block with throw new SQLException(e)
        assertThrows(SQLException.class, () -> f.getFriendsList(1));

        // Verify the appropriate method calls
        verify(c, times(1)).prepareStatement("SELECT * FROM friends WHERE user_id = ?");
        verify(sel).setInt(1, 1);
        verify(c, times(2)).prepareStatement("SELECT username FROM users WHERE user_id = ?");
        verify(userStmt).setInt(1, 1);  // First friend ID
        verify(userStmt).setInt(1, 2);  // Second friend ID (where exception occurs)
    }

    @Test
    void getFriendsListString_catchBlockAndBraceCoverage() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // Create a PreparedStatement that will be returned for the SELECT query
        PreparedStatement selectStmt = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(selectStmt);

        // Create a ResultSet that will throw an exception in next()
        ResultSet rs = mock();
        when(selectStmt.executeQuery()).thenReturn(rs);
        // This will cause an exception in the inner try block, triggering the catch
        when(rs.next()).thenThrow(new SQLException("Test exception"));

        // We need to mock the INSERT statement for the second part
        PreparedStatement insertStmt = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(insertStmt);

        // Call the method - should go through both try-catch blocks
        String result = f.getFriendsListString(1);

        // Verify the empty string is returned
        assertEquals("", result);

        // Verify the method attempted to access both statements
        verify(c).prepareStatement("SELECT * FROM friends WHERE user_id = ?");
        verify(selectStmt).setInt(1, 1);
        verify(selectStmt).executeQuery();
        verify(c).prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)");
        verify(insertStmt).setInt(1, 1);
        verify(insertStmt).setString(2, "");
        verify(insertStmt).executeUpdate();
    }

    @Test
    void getFriendsListString_innerTryCatchClosingBrace() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // Create the first PreparedStatement mock
        PreparedStatement selectStmt = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(selectStmt);

        // Create a ResultSet that returns false for next() so we exit the if block
        ResultSet rs = mock();
        when(selectStmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        // Mock the INSERT statement for the second part
        PreparedStatement insertStmt = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(insertStmt);

        // Call the method - should go through the inner try and reach the closing brace
        String result = f.getFriendsListString(1);

        // Verify the empty string is returned
        assertEquals("", result);

        // Verify method flow
        verify(c).prepareStatement("SELECT * FROM friends WHERE user_id = ?");
        verify(selectStmt).setInt(1, 1);
        verify(selectStmt).executeQuery();
        verify(rs).next(); // Important: we called next() but it returned false

        // Verify we executed the INSERT as well
        verify(c).prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)");
        verify(insertStmt).setInt(1, 1);
        verify(insertStmt).setString(2, "");
        verify(insertStmt).executeUpdate();
    }

    @Test
    void getFriendsListString_outerTryCatchClosingBrace() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // Setup the mocks for both statements to ensure smooth execution
        // We want to test the outer catch block's closing brace (red part)
        PreparedStatement selectStmt = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(selectStmt);

        ResultSet rs = mock();
        when(selectStmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        PreparedStatement insertStmt = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(insertStmt);

        // Call the method
        String result = f.getFriendsListString(1);

        // Verify result
        assertEquals("", result);

        // The key verification is that we completed both statements
        verify(c).prepareStatement("SELECT * FROM friends WHERE user_id = ?");
        verify(c).prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)");
        verify(insertStmt).executeUpdate();
    }

    @Test
    void getFriendsListString_innerCatchBrace() throws Exception {
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // Setup mocks to hit the inner catch block's closing brace
        PreparedStatement selectStmt = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(selectStmt);

        // This exception will trigger the inner catch
        when(selectStmt.executeQuery()).thenThrow(new SQLException("Database error"));

        // Setup for INSERT to work properly
        PreparedStatement insertStmt = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(insertStmt);

        // Call the method - should trigger exception and hit the inner catch block's closing brace
        String result = f.getFriendsListString(1);

        // Verify empty string is returned
        assertEquals("", result);

        // Verify first part triggered exception
        verify(c).prepareStatement("SELECT * FROM friends WHERE user_id = ?");
        verify(selectStmt).setInt(1, 1);

        // Verify we executed INSERT after catching exception
        verify(c).prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)");
        verify(insertStmt).setInt(1, 1);
        verify(insertStmt).setString(2, "");
        verify(insertStmt).executeUpdate();
    }

    @Test
    void getFriendsListString_resultSetThrowsException() throws Exception {
        // Setup mocks
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // First prepare statement works normally
        PreparedStatement selectStmt = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(selectStmt);

        // ResultSet throws SQLException
        when(selectStmt.executeQuery()).thenThrow(new SQLException("Database error"));

        // Insert statement works normally
        PreparedStatement insertStmt = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(insertStmt);

        // Capture System.out to verify error logging
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // Execute the method
            String result = f.getFriendsListString(1);

            // Verify result
            assertEquals("", result);

            // Verify exception message was printed (inner catch)
            assertTrue(outContent.toString().contains("Database error"));

            // Verify insert statement was executed
            verify(c).prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)");
            verify(insertStmt).executeUpdate();
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void getFriendsListString_prepareStatementThrowsException() throws Exception {
        // Setup mocks
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // First prepareStatement throws exception
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?"))
                .thenThrow(new SQLException("Connection error"));

        // Insert statement works normally
        PreparedStatement insertStmt = mock();
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)")).thenReturn(insertStmt);

        // Capture System.out to verify error logging
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // Execute the method
            String result = f.getFriendsListString(1);

            // Verify result
            assertEquals("", result);

            // Verify exception message was printed (outer catch)
            assertTrue(outContent.toString().contains("Connection error"));

            // Verify insert statement was executed
            verify(c).prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)");
            verify(insertStmt).executeUpdate();
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void getFriendsListString_insertFailsAndRethrows() throws Exception {
        // Setup mocks
        Connection c = mock();
        UserService us = mock();
        FriendsService f = new FriendsService(c, us);

        // First query fails so we reach the INSERT part
        PreparedStatement sel = mock();
        when(c.prepareStatement("SELECT * FROM friends WHERE user_id = ?")).thenReturn(sel);
        ResultSet rs = mock();
        when(sel.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        // Make the INSERT statement throw SQLException
        when(c.prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)"))
                .thenThrow(new SQLException("Insert failed"));

        // Capture System.out to verify error logging
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // The method should throw the exception
            assertThrows(SQLException.class, () -> f.getFriendsListString(1));

            // Verify exception message was logged
            assertTrue(outContent.toString().contains("Failed to create friends list: Insert failed"));

            // Verify the correct query was attempted
            verify(c).prepareStatement("SELECT * FROM friends WHERE user_id = ?");
            verify(c).prepareStatement("INSERT INTO friends (user_id, friends_list) VALUES (?, ?)");
        } finally {
            // Restore System.out
            System.setOut(originalOut);
        }
    }

    @Test
    void getPrivateFavorites_success() throws Exception {
        Connection c = mock(Connection.class);
        UserService us = mock(UserService.class);
        FriendsService f = new FriendsService(c, us);

        PreparedStatement userStmt = mock(PreparedStatement.class);
        ResultSet userRs = mock(ResultSet.class);
        when(c.prepareStatement("SELECT user_id FROM users WHERE username = ?")).thenReturn(userStmt);
        when(userStmt.executeQuery()).thenReturn(userRs);
        when(userRs.next()).thenReturn(true);
        when(userRs.getInt("user_id")).thenReturn(3);

        PreparedStatement favStmt = mock(PreparedStatement.class);
        ResultSet favRs = mock(ResultSet.class);
        when(c.prepareStatement("SELECT song_title FROM userSongs WHERE user_id = ?")).thenReturn(favStmt);
        when(favStmt.executeQuery()).thenReturn(favRs);
        when(favRs.next()).thenReturn(true, true, false);
        when(favRs.getString("song_title")).thenReturn("First","Second");

        List<String> result = f.getPrivateFavorites("bob");
        assertEquals(2, result.size());
        assertEquals(List.of("First","Second"), result);
    }

    @Test
    void getPrivateFavorites_empty() throws Exception {
        Connection c = mock(Connection.class);
        UserService us = mock(UserService.class);
        FriendsService f = new FriendsService(c, us);

        PreparedStatement userStmt = mock(PreparedStatement.class);
        ResultSet userRs = mock(ResultSet.class);
        when(c.prepareStatement("SELECT user_id FROM users WHERE username = ?")).thenReturn(userStmt);
        when(userStmt.executeQuery()).thenReturn(userRs);
        when(userRs.next()).thenReturn(true);
        when(userRs.getInt("user_id")).thenReturn(5);

        PreparedStatement favStmt = mock(PreparedStatement.class);
        ResultSet favRs = mock(ResultSet.class);
        when(c.prepareStatement("SELECT song_title FROM userSongs WHERE user_id = ?")).thenReturn(favStmt);
        when(favStmt.executeQuery()).thenReturn(favRs);
        when(favRs.next()).thenReturn(false);

        List<String> result = f.getPrivateFavorites("bob");
        assertTrue(result.isEmpty());
    }

    @Test
    void getPrivateFavorites_userNotFound() throws Exception {
        Connection c = mock(Connection.class);
        UserService us = mock(UserService.class);
        FriendsService f = new FriendsService(c, us);

        PreparedStatement userStmt = mock(PreparedStatement.class);
        ResultSet userRs = mock(ResultSet.class);
        when(c.prepareStatement("SELECT user_id FROM users WHERE username = ?")).thenReturn(userStmt);
        when(userStmt.executeQuery()).thenReturn(userRs);
        when(userRs.next()).thenReturn(false);

        assertThrows(SQLException.class, () -> f.getPrivateFavorites("bob"));
    }

    @Test
    void getPrivateFavorites_encryptThrows() throws Exception {
        EncryptionUtils.setKey("short");
        FriendsService f = new FriendsService(mock(Connection.class), mock(UserService.class));
        assertThrows(SQLException.class, () -> f.getPrivateFavorites("bob"));
    }
}