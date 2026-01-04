package edu.usc.csci310.project.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.*;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class UserSongServiceTest {

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private ResultSet mockResultSet;

    private UserSongService userSongService;

    @BeforeEach
    public void setup() throws SQLException {
        userSongService = new UserSongService(mockConnection);

        // Using lenient stubs to avoid unnecessary stubbing errors
        // for methods that aren't used in every test
        lenient().when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        lenient().when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    }

    private PreparedStatement setupDeleteAndReorderMocks(int userId) throws SQLException {
        // Delete statement
        PreparedStatement mockDeleteStmt = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement("DELETE FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockDeleteStmt);
        when(mockDeleteStmt.executeUpdate()).thenReturn(1);

        // Reorder statement
        PreparedStatement mockReorderStmt = mock(PreparedStatement.class);
        ResultSet mockReorderRs = mock(ResultSet.class);
        when(mockConnection.prepareStatement("SELECT song_id FROM userSongs WHERE user_id = ? ORDER BY position ASC"))
                .thenReturn(mockReorderStmt);
        when(mockReorderStmt.executeQuery()).thenReturn(mockReorderRs);
        when(mockReorderRs.next()).thenReturn(false);

        return mockDeleteStmt;
    }

    @Test
    public void testGetArtistAndYearBySongTitleFound() throws SQLException {
        // Arrange
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getString("artist")).thenReturn("Test Artist");
        when(mockResultSet.getString("year")).thenReturn("1999");

        // Act
        Map<String, String> result = userSongService.getArtistAndYearBySongTitle("Some Song");

        // Assert
        assertEquals("Test Artist", result.get("artist"));
        assertEquals("1999", result.get("year"));

        verify(mockConnection).prepareStatement("SELECT artist, year FROM userSongs WHERE song_title = ? LIMIT 1");
        verify(mockPreparedStatement).setString(1, "Some Song");
        verify(mockPreparedStatement).executeQuery();
    }

    @Test
    public void testGetSongsByUserIdSuccess() throws SQLException {
        // Arrange
        int userId = 1;

        // Mock result set to return two songs
        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getInt("song_id")).thenReturn(101, 102);
        when(mockResultSet.getInt("user_id")).thenReturn(userId, userId);
        when(mockResultSet.getString("song_title")).thenReturn("Song 1", "Song 2");
        when(mockResultSet.getString("artist")).thenReturn("Artist 1", "Artist 2");
        when(mockResultSet.getString("year")).thenReturn("2020", "2021");
        when(mockResultSet.getInt("position")).thenReturn(1, 2);

        // Act
        List<Map<String, Object>> songs = userSongService.getSongsByUserId(userId);

        // Assert
        assertEquals(2, songs.size());
        assertEquals(101, songs.get(0).get("song_id"));
        assertEquals("Song 1", songs.get(0).get("song_title"));
        assertEquals("Artist 1", songs.get(0).get("artist"));
        assertEquals("2020", songs.get(0).get("year"));
        assertEquals(1, songs.get(0).get("position"));

        assertEquals(102, songs.get(1).get("song_id"));
        assertEquals("Song 2", songs.get(1).get("song_title"));
        assertEquals("Artist 2", songs.get(1).get("artist"));
        assertEquals("2021", songs.get(1).get("year"));
        assertEquals(2, songs.get(1).get("position"));

        // Verify SQL execution
        verify(mockConnection).prepareStatement("SELECT * FROM userSongs WHERE user_id = ? ORDER BY position ASC");
        verify(mockPreparedStatement).setInt(1, userId);
    }

    @Test
    public void testGetSongsByUserIdEmptyList() throws SQLException {
        // Arrange
        int userId = 1;

        // Mock empty result set
        when(mockResultSet.next()).thenReturn(false);

        // Act
        List<Map<String, Object>> songs = userSongService.getSongsByUserId(userId);

        // Assert
        assertTrue(songs.isEmpty());
    }

    @Test
    public void testDeleteSongSuccess() throws SQLException {
        // Arrange
        int songId = 101;
        int userId = 1;

        // Mock result set for song ownership check
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt("user_id")).thenReturn(userId);

        // Mock successful delete
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Mock behavior for reordering
        PreparedStatement mockSelectStmt = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt = mock(PreparedStatement.class);
        ResultSet mockSelectRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement("SELECT song_id FROM userSongs WHERE user_id = ? ORDER BY position ASC"))
                .thenReturn(mockSelectStmt);
        when(mockSelectStmt.executeQuery()).thenReturn(mockSelectRs);
        when(mockSelectRs.next()).thenReturn(true, true, false);
        when(mockSelectRs.getInt("song_id")).thenReturn(102, 103);
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockUpdateStmt);
        when(mockUpdateStmt.executeUpdate()).thenReturn(1);

        // Act
        boolean result = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);

        // Assert
        assertTrue(result);

        // Verify SQL execution
        verify(mockConnection).prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?");
        verify(mockConnection).prepareStatement("DELETE FROM userSongs WHERE song_id = ?");
        // We don't check the exact number of times setInt is called since the implementation may call it multiple times

        // Verify reordering happened
        verify(mockSelectStmt).setInt(1, userId);
        verify(mockUpdateStmt, times(2)).executeUpdate();
    }

    @Test
    public void testDeleteSongNotBelongingToUser() throws SQLException {
        // Arrange
        int songId = 101;
        int userId = 1;
        int otherUserId = 2;

        // Mock result set for song ownership check - belongs to different user
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt("user_id")).thenReturn(otherUserId);

        // Act
        boolean result = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);

        // Assert
        assertFalse(result);

        // Verify SQL execution - only check query was called, delete not called
        verify(mockConnection).prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?");
        verify(mockPreparedStatement).setInt(1, songId);
        verify(mockConnection, never()).prepareStatement("DELETE FROM userSongs WHERE song_id = ?");
    }

    @Test
    public void testDeleteSongNonExistentSong() throws SQLException {
        // Arrange
        int songId = 999;
        int userId = 1;

        // Mock result set for song ownership check - song doesn't exist
        when(mockResultSet.next()).thenReturn(false);

        // Act
        boolean result = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);

        // Assert
        assertFalse(result);

        // Verify SQL execution - only check query was called, delete not called
        verify(mockConnection).prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?");
        verify(mockPreparedStatement).setInt(1, songId);
        verify(mockConnection, never()).prepareStatement("DELETE FROM userSongs WHERE song_id = ?");
    }

    @Test
    public void testDeleteAllSongs() throws SQLException {
        // Arrange
        int userId = 1;

        // Mock successful delete
        when(mockPreparedStatement.executeUpdate()).thenReturn(5);  // 5 songs deleted

        // Act
        userSongService.deleteAllSongs(userId);

        // Assert
        verify(mockConnection).prepareStatement("DELETE FROM userSongs WHERE user_id = ?");
        verify(mockPreparedStatement).setInt(1, userId);
        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    public void testReorderSongsFailWhenSongsNotBelongToUser() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;
        int userId = 1;

        // Mock result set for song ownership check - only one song belongs to user
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt("count")).thenReturn(1);

        // Act
        boolean result = userSongService.reorderSongs(songId1, position1, songId2, position2, userId);

        // Assert
        assertFalse(result);

        // Verify SQL execution
        verify(mockConnection).prepareStatement("SELECT COUNT(*) as count FROM userSongs WHERE song_id IN (?, ?) AND user_id = ?");
        verify(mockPreparedStatement).setInt(1, songId1);
        verify(mockPreparedStatement).setInt(2, songId2);
        verify(mockPreparedStatement).setInt(3, userId);

        // Verify transaction was not started
        verify(mockConnection, never()).setAutoCommit(false);
    }

    @Test
    public void testReorderSongsRollbackOnFailure() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;
        int userId = 1;

        // Mock result set for song ownership check - both songs belong to user
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt("count")).thenReturn(2);

        // Create mocks for the update statements
        PreparedStatement mockUpdateStmt1 = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockUpdateStmt1);
        when(mockUpdateStmt1.executeUpdate()).thenThrow(new SQLException("DB error"));

        // Act & Assert
        assertThrows(SQLException.class, () ->
                userSongService.reorderSongs(songId1, position1, songId2, position2, userId)
        );

        // Verify transaction was rolled back
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).rollback();
        verify(mockConnection).setAutoCommit(true);
    }

    @Test
    public void testGetFavoritesPrivacySettingTrue() throws SQLException {
        // Arrange
        int userId = 1;

        // Mock result for private setting
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getBoolean("favorites_is_private")).thenReturn(true);

        // Act
        boolean isPrivate = userSongService.getFavoritesPrivacySetting(userId);

        // Assert
        assertTrue(isPrivate);

        // Verify SQL execution
        verify(mockConnection).prepareStatement("SELECT favorites_is_private FROM users WHERE user_id = ?");
        verify(mockPreparedStatement).setInt(1, userId);
    }

    @Test
    public void testGetFavoritesPrivacySettingFalse() throws SQLException {
        // Arrange
        int userId = 1;

        // Mock result for public setting
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getBoolean("favorites_is_private")).thenReturn(false);

        // Act
        boolean isPrivate = userSongService.getFavoritesPrivacySetting(userId);

        // Assert
        assertFalse(isPrivate);
    }

    @Test
    public void testGetFavoritesPrivacySettingUserNotFound() throws SQLException {
        // Arrange
        int userId = 999;

        // Mock user not found
        when(mockResultSet.next()).thenReturn(false);

        // Act & Assert
        assertThrows(SQLException.class, () ->
                userSongService.getFavoritesPrivacySetting(userId)
        );
    }

    @Test
    public void testUpdateFavoritesPrivacySettingSuccess() throws SQLException {
        // Arrange
        int userId = 1;
        boolean isPrivate = true;

        // Mock successful update
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Act
        userSongService.updateFavoritesPrivacySetting(userId, isPrivate);

        // Assert
        verify(mockConnection).prepareStatement("UPDATE users SET favorites_is_private = ? WHERE user_id = ?");
        verify(mockPreparedStatement).setBoolean(1, isPrivate);
        verify(mockPreparedStatement).setInt(2, userId);
    }

    @Test
    public void testUpdateFavoritesPrivacySettingUserNotFound() throws SQLException {
        // Arrange
        int userId = 999;
        boolean isPrivate = true;

        // Mock no rows updated (user not found)
        when(mockPreparedStatement.executeUpdate()).thenReturn(0);

        // Act & Assert
        assertThrows(SQLException.class, () ->
                userSongService.updateFavoritesPrivacySetting(userId, isPrivate)
        );
    }

    @Test
    public void testDeleteSongReturnValueBranches() throws SQLException {
        int userId = 1;
        int songId = 101;

        // Common setup for both tests
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockCheckRs = mock(ResultSet.class);
        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockCheckRs);
        when(mockCheckRs.next()).thenReturn(true);
        when(mockCheckRs.getInt("user_id")).thenReturn(userId);

        // Mock for reordering in both cases
        PreparedStatement mockReorderStmt = mock(PreparedStatement.class);
        ResultSet mockReorderRs = mock(ResultSet.class);
        when(mockConnection.prepareStatement("SELECT song_id FROM userSongs WHERE user_id = ? ORDER BY position ASC"))
                .thenReturn(mockReorderStmt);
        when(mockReorderStmt.executeQuery()).thenReturn(mockReorderRs);
        when(mockReorderRs.next()).thenReturn(false);

        // Test 1: rowsDeleted > 0 (true branch)
        PreparedStatement mockDeleteStmt1 = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement("DELETE FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockDeleteStmt1);
        when(mockDeleteStmt1.executeUpdate()).thenReturn(1);

        boolean result1 = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);
        assertTrue(result1);

        // Reset connection for next test
        reset(mockConnection);

        // Test 2: rowsDeleted = 0 (false branch)
        // Need to set up all mocks again after reset
        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockConnection.prepareStatement("SELECT song_id FROM userSongs WHERE user_id = ? ORDER BY position ASC"))
                .thenReturn(mockReorderStmt);

        PreparedStatement mockDeleteStmt2 = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement("DELETE FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockDeleteStmt2);
        when(mockDeleteStmt2.executeUpdate()).thenReturn(0);

        boolean result2 = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);
        assertFalse(result2);
    }

    @Test
    public void testDeleteSongExceptionPaths() throws SQLException {
        int userId = 1;
        int songId = 101;

        // Test 1: Exception when executing the query in first try block
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("Query execution failed"));

        assertThrows(SQLException.class, () ->
                userSongService.deleteSongWithExplicitExceptionHandling(songId, userId));

        // Verify the interaction occurred
        verify(mockPreparedStatement).setInt(1, songId);

        // Reset for next test
        reset(mockConnection, mockPreparedStatement, mockResultSet);

        // Test 2: Exception in second try block
        // First try block succeeds
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("user_id")).thenReturn(userId);

        // Second try block throws exception
        PreparedStatement mockDeleteStmt = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement("DELETE FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockDeleteStmt);
        when(mockDeleteStmt.executeUpdate()).thenThrow(new SQLException("Delete failed"));

        assertThrows(SQLException.class, () ->
                userSongService.deleteSongWithExplicitExceptionHandling(songId, userId));

        // Verify both first and second try blocks were executed
        verify(mockCheckStmt).setInt(1, songId);
        verify(mockDeleteStmt).setInt(1, songId);
    }

    @Test
    public void testDeleteSongResultSetCloseException() throws SQLException {
        // Arrange
        int songId = 101;
        int userId = 1;

        // Set up the first database operation (checking if song belongs to user)
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockRs);

        // Mock successful validation - song exists and belongs to user
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("user_id")).thenReturn(userId);

        // Set up exception when closing ResultSet (targeting line 30)
        doThrow(new SQLException("Error closing ResultSet")).when(mockRs).close();

        PreparedStatement mockDeleteStmt = setupDeleteAndReorderMocks(userId);

        // Act - this should still succeed despite the ResultSet close exception
        boolean result = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);

        // Assert
        assertTrue(result);

        // Verify interactions
        verify(mockRs).close(); // Confirm close was called
        verify(mockDeleteStmt).executeUpdate(); // Verify delete was executed
    }

    @Test
    public void testDeleteSongNullCheckStmt() throws SQLException {
        // Arrange
        int songId = 101;
        int userId = 1;

        // Mock a connection that returns null for prepareStatement
        Connection mockNullStmtConnection = mock(Connection.class);
        when(mockNullStmtConnection.prepareStatement(anyString())).thenReturn(null);

        // Create a service with this connection
        UserSongService serviceWithNullStmt = new UserSongService(mockNullStmtConnection);

        // Act & Assert
        // This will throw NullPointerException due to null PreparedStatement
        assertThrows(NullPointerException.class, () ->
                serviceWithNullStmt.deleteSongWithExplicitExceptionHandling(songId, userId));

        // This test covers the branch where checkStmt is null in the finally block (line 35)
        // Since the statement is null, the if condition is false and that branch is covered
    }

    private PreparedStatement setupUserValidation(int songId, int userId) throws SQLException {
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("user_id")).thenReturn(userId);

        return mockCheckStmt;
    }

    @Test
    public void testDeleteSongDeleteStatementCloseException() throws SQLException {
        int songId = 101;
        int userId = 1;

        // Mock the user ownership check (very important!)
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockCheckRs = mock(ResultSet.class);
        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockCheckRs);
        when(mockCheckRs.next()).thenReturn(true); // Pretend song exists
        when(mockCheckRs.getInt("user_id")).thenReturn(userId); // Belongs to the user

        // Mock the DELETE statement
        PreparedStatement mockDeleteStmt = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement("DELETE FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockDeleteStmt);
        when(mockDeleteStmt.executeUpdate()).thenReturn(1); // Pretend delete worked
        doThrow(new SQLException("Error closing DeleteStatement")).when(mockDeleteStmt).close();

        // Mock the reorder after deletion
        PreparedStatement mockReorderStmt = mock(PreparedStatement.class);
        ResultSet mockReorderRs = mock(ResultSet.class);
        when(mockConnection.prepareStatement("SELECT song_id FROM userSongs WHERE user_id = ? ORDER BY position ASC"))
                .thenReturn(mockReorderStmt);
        when(mockReorderStmt.executeQuery()).thenReturn(mockReorderRs);
        when(mockReorderRs.next()).thenReturn(false); // No songs left after deletion

        // Call the actual method
        boolean result = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);

        // Validate
        assertTrue(result); // Should be true since delete succeeded
        verify(mockDeleteStmt).close();
        verify(mockDeleteStmt).executeUpdate();
    }

    @Test
    public void testDeleteSongNullDeleteStmt() throws SQLException {
        // Arrange
        int songId = 101;
        int userId = 1;

        // Setup for the first database operation (checking if song belongs to user)
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        // Custom connection to return null for the second prepareStatement call (DELETE statement)
        Connection mockConnection = mock(Connection.class);
        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockConnection.prepareStatement("DELETE FROM userSongs WHERE song_id = ?"))
                .thenReturn(null); // This will make deleteStmt null

        UserSongService service = new UserSongService(mockConnection);

        when(mockCheckStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("user_id")).thenReturn(userId);

        // Act & Assert
        // The method will throw NPE when trying to use the null deleteStmt
        assertThrows(NullPointerException.class, () ->
                service.deleteSongWithExplicitExceptionHandling(songId, userId));

        // This covers the branch where deleteStmt is null in the finally block (line 62)
        // The if condition is false, covering the missing branch
    }

    @Test
    public void testCheckSongsBelongToUser_BothSongsBelongToUser() throws SQLException {
        // Arrange
        int songId1 = 101;
        int songId2 = 102;
        int userId = 1;

        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("count")).thenReturn(2);

        // Act
        boolean result = userSongService.checkSongsBelongToUser(songId1, songId2, userId);

        // Assert
        assertTrue(result);
        verify(mockStmt).setInt(1, songId1);
        verify(mockStmt).setInt(2, songId2);
        verify(mockStmt).setInt(3, userId);
    }

    @Test
    public void testCheckSongsBelongToUser_OneSongDoesNotBelong() throws SQLException {
        // Arrange
        int songId1 = 101;
        int songId2 = 102;
        int userId = 1;

        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("count")).thenReturn(1); // Only one song belongs

        // Act
        boolean result = userSongService.checkSongsBelongToUser(songId1, songId2, userId);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testCheckSongsBelongToUser_ResultSetEmpty() throws SQLException {
        // Arrange
        int songId1 = 101;
        int songId2 = 102;
        int userId = 1;

        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false); // No results

        // Act
        boolean result = userSongService.checkSongsBelongToUser(songId1, songId2, userId);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testCheckSongsBelongToUser_ResourceClosingExceptions() throws SQLException {
        // Arrange
        int songId1 = 101;
        int songId2 = 102;
        int userId = 1;

        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt("count")).thenReturn(2);

        // Make closing throw exceptions to test exception handling
        doThrow(new SQLException("Error closing ResultSet")).when(mockRs).close();
        doThrow(new SQLException("Error closing PreparedStatement")).when(mockStmt).close();

        // Act
        boolean result = userSongService.checkSongsBelongToUser(songId1, songId2, userId);

        // Assert
        assertTrue(result);

        // Verify close was called on both resources
        verify(mockRs).close();
        verify(mockStmt).close();
    }

    @Test
    public void testUpdateSongPositions_ExceptionDuringUpdate() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        PreparedStatement mockStmt = mock(PreparedStatement.class);

        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockStmt);
        when(mockStmt.executeUpdate()).thenThrow(new SQLException("Update failed"));

        // Act & Assert
        assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        // Verify transaction was rolled back
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).rollback();
        verify(mockConnection).setAutoCommit(true);
    }

    @Test
    public void testReorderSongs_SongsNotBelongToUser() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;
        int userId = 1;

        // Create a partial mock of UserSongService
        UserSongService spyService = spy(userSongService);

        // Mock the helper methods
        doReturn(false).when(spyService).checkSongsBelongToUser(songId1, songId2, userId);

        // Act
        boolean result = spyService.reorderSongs(songId1, position1, songId2, position2, userId);

        // Assert
        assertFalse(result);

        // Verify only the first helper method was called
        verify(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        verify(spyService, never()).updateSongPositions(any(Integer.class), any(Integer.class), any(Integer.class), any(Integer.class));
    }

    @Test
    public void testCheckSongsBelongToUser_NullResultSet() throws SQLException {
        // Arrange
        int songId1 = 101;
        int songId2 = 102;
        int userId = 1;

        // Create a PreparedStatement that returns null for executeQuery
        PreparedStatement mockStmt = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(null);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                userSongService.checkSongsBelongToUser(songId1, songId2, userId));

        // Verify that the finally block will hit the branch where rs is null
        // We can't directly verify the branch, but we can verify the setup
        verify(mockStmt).executeQuery();
    }

    @Test
    public void testCheckSongsBelongToUser_NullPreparedStatement() throws SQLException {
        // Arrange
        int songId1 = 101;
        int songId2 = 102;
        int userId = 1;

        // Mock the connection to return null for prepareStatement
        when(mockConnection.prepareStatement(anyString())).thenReturn(null);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                userSongService.checkSongsBelongToUser(songId1, songId2, userId));

        // Verify that connection.prepareStatement was called
        // The finally block will hit the branch where checkStmt is null
        verify(mockConnection).prepareStatement(anyString());
    }

    @Test
    public void testAddSongSuccessfully() throws SQLException {
        int userId = 1;
        String title = "New Song";
        String artist = "New Artist";
        String year = "2023";

        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);
        ResultSet mockCheckRs = mock(ResultSet.class);

        // First prepareStatement call is the "check" query
        when(mockConnection.prepareStatement(contains("SELECT COUNT(*) FROM userSongs"))).thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockCheckRs);
        when(mockCheckRs.next()).thenReturn(true);
        when(mockCheckRs.getInt(1)).thenReturn(0); // 0 means song doesn't exist

        // Second prepareStatement call is the "insert" query
        when(mockConnection.prepareStatement(startsWith("INSERT INTO userSongs"))).thenReturn(mockInsertStmt);

        // Act
        boolean added = userSongService.addSong(userId, title, artist, year);

        // Assert
        assertTrue(added);
        verify(mockCheckStmt).setInt(1, userId);
        verify(mockCheckStmt).setString(2, title);
        verify(mockCheckStmt).setString(3, artist);
        verify(mockCheckStmt).executeQuery();

        verify(mockInsertStmt).setInt(1, userId);
        verify(mockInsertStmt).setString(2, title);
        verify(mockInsertStmt).setString(3, artist);
        verify(mockInsertStmt).setString(4, year);
        verify(mockInsertStmt).setInt(5, userId);
        verify(mockInsertStmt).executeUpdate();
    }

    @Test
    public void testAddSongAlreadyExists() throws SQLException {
        int userId = 1;
        String title = "Existing Song";
        String artist = "Existing Artist";
        String year = "2023";

        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockCheckRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement(contains("SELECT COUNT(*) FROM userSongs"))).thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockCheckRs);
        when(mockCheckRs.next()).thenReturn(true);
        when(mockCheckRs.getInt(1)).thenReturn(1); // already exists

        boolean added = userSongService.addSong(userId, title, artist, year);

        assertFalse(added);
        verify(mockCheckStmt).setInt(1, userId);
        verify(mockCheckStmt).setString(2, title);
        verify(mockCheckStmt).setString(3, artist);
        verify(mockCheckStmt).executeQuery();
    }

    @Test
    public void testAddSong_QueryReturnsZeroCount() throws SQLException {
        int userId = 1;
        String title = "New Song";
        String artist = "New Artist";
        String year = "2023";

        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);
        ResultSet mockCheckRs = mock(ResultSet.class);

        // Mock the check query - next() returns true but getInt(1) returns 0
        when(mockConnection.prepareStatement(contains("SELECT COUNT(*) FROM userSongs"))).thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockCheckRs);
        when(mockCheckRs.next()).thenReturn(true);
        when(mockCheckRs.getInt(1)).thenReturn(0); // Song doesn't exist (count is 0)

        // Mock the insert query
        when(mockConnection.prepareStatement(startsWith("INSERT INTO userSongs"))).thenReturn(mockInsertStmt);

        // Act
        boolean result = userSongService.addSong(userId, title, artist, year);

        // Assert
        assertTrue(result);

        // Verify check query was executed
        verify(mockCheckStmt).setInt(1, userId);
        verify(mockCheckStmt).setString(2, title);
        verify(mockCheckStmt).setString(3, artist);
        verify(mockCheckRs).next();
        verify(mockCheckRs).getInt(1);

        // Verify insert query was executed
        verify(mockInsertStmt).setInt(1, userId);
        verify(mockInsertStmt).setString(2, title);
        verify(mockInsertStmt).setString(3, artist);
        verify(mockInsertStmt).setString(4, year);
        verify(mockInsertStmt).setInt(5, userId);
        verify(mockInsertStmt).executeUpdate();
    }

    @Test
    public void testAddSong_EmptyResultSet() throws SQLException {
        int userId = 1;
        String title = "New Song";
        String artist = "New Artist";
        String year = "2023";

        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);
        ResultSet mockCheckRs = mock(ResultSet.class);

        // Mock the check query - next() returns false (empty result set)
        when(mockConnection.prepareStatement(contains("SELECT COUNT(*) FROM userSongs"))).thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockCheckRs);
        when(mockCheckRs.next()).thenReturn(false); // Empty result set
        // No need to mock getInt(1) because it won't be called when next() is false

        // Mock the insert query
        when(mockConnection.prepareStatement(startsWith("INSERT INTO userSongs"))).thenReturn(mockInsertStmt);

        // Act
        boolean result = userSongService.addSong(userId, title, artist, year);

        // Assert
        assertTrue(result);

        // Verify check query was executed
        verify(mockCheckStmt).setInt(1, userId);
        verify(mockCheckStmt).setString(2, title);
        verify(mockCheckStmt).setString(3, artist);
        verify(mockCheckRs).next();
        // Verify getInt(1) was NOT called since next() returned false
        verify(mockCheckRs, never()).getInt(1);

        // Verify insert query was executed
        verify(mockInsertStmt).setInt(1, userId);
        verify(mockInsertStmt).setString(2, title);
        verify(mockInsertStmt).setString(3, artist);
        verify(mockInsertStmt).setString(4, year);
        verify(mockInsertStmt).setInt(5, userId);
        verify(mockInsertStmt).executeUpdate();
    }

    @Test
    public void testDeleteSong_CheckStatementCloseException() throws SQLException {
        // Arrange
        int songId = 101;
        int userId = 1;

        // Mock the check statement and result set
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        when(mockConnection.prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?"))
                .thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockRs);

        // Make the result set indicate the song doesn't exist
        when(mockRs.next()).thenReturn(false);

        // Setup the exception to be thrown when closing checkStmt
        doThrow(new SQLException("Error closing statement")).when(mockCheckStmt).close();

        // Act - This should succeed despite the exception when closing
        boolean result = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);

        // Assert
        assertFalse(result); // Should return false since the song doesn't exist

        // Verify close was called on the statement
        verify(mockCheckStmt).close();

        // Verify the correct flow happened
        verify(mockConnection).prepareStatement("SELECT user_id FROM userSongs WHERE song_id = ?");
        verify(mockCheckStmt).setInt(1, songId);
        verify(mockRs).next();

        // Verify the delete statement was never created since the song doesn't exist
        verify(mockConnection, never()).prepareStatement("DELETE FROM userSongs WHERE song_id = ?");
    }

    @Test
    public void testGetArtistAndYearBySongTitleNotFound() throws SQLException {
        // Arrange
        when(mockResultSet.next()).thenReturn(false);

        // Act
        Map<String, String> result = userSongService.getArtistAndYearBySongTitle("Unknown Song");

        // Assert
        assertEquals("Unknown", result.get("artist"));
        assertEquals("Unknown", result.get("year"));

        verify(mockConnection).prepareStatement("SELECT artist, year FROM userSongs WHERE song_title = ? LIMIT 1");
        verify(mockPreparedStatement).setString(1, "Unknown Song");
        verify(mockPreparedStatement).executeQuery();
    }

    @Test
    public void testAddSong_NullPreparedStatement() throws SQLException {
        // Arrange
        int userId = 1;
        String title = "Test Song";
        String artist = "Test Artist";
        String year = "2023";

        // Create mocks with special setup for the connection
        Connection mockConn = mock(Connection.class);

        // This is key - return null for the first prepareStatement call
        when(mockConn.prepareStatement(contains("SELECT COUNT(*)"))).thenReturn(null);

        // Create service with mocked connection
        UserSongService service = new UserSongService(mockConn);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                service.addSong(userId, title, artist, year)
        );

        // The test will pass if it throws NullPointerException, which should happen
        // when trying to use the null checkStmt. The finally block will then execute
        // with checkStmt = null, covering that branch.
    }

    @Test
    public void testAddSong_NullResultSet() throws SQLException {
        // Arrange
        int userId = 1;
        String title = "Test Song";
        String artist = "Test Artist";
        String year = "2023";

        // Create mocks
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);

        // Use a custom answer to simulate a more complex behavior
        when(mockCheckStmt.executeQuery()).thenAnswer(invocation -> {
            // This will cause a NullPointerException when the method calls rs.next()
            // But we'll still have checkStmt != null and rs == null in the finally block
            throw new SQLException("Database error");
        });

        // Setup only the necessary mock
        when(mockConn.prepareStatement(contains("SELECT COUNT(*)"))).thenReturn(mockCheckStmt);

        // Create service with mocked connection
        UserSongService service = new UserSongService(mockConn);

        // Act & Assert - the SQLException will be propagated
        assertThrows(SQLException.class, () ->
                service.addSong(userId, title, artist, year)
        );

        // Verify executeQuery was called, which will reach our finally block
        verify(mockCheckStmt).executeQuery();
    }

    @Test
    public void testAddSong_ResultSetCloseException() throws SQLException {
        // Arrange
        int userId = 1;
        String title = "Test Song";
        String artist = "Test Artist";
        String year = "2023";

        // Create mocks
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);

        // Setup the mocks
        when(mockConn.prepareStatement(contains("SELECT COUNT(*)"))).thenReturn(mockCheckStmt);
        when(mockConn.prepareStatement(startsWith("INSERT INTO"))).thenReturn(mockInsertStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false); // Song doesn't exist

        // This is key - make rs.close() throw an exception
        doThrow(new SQLException("Error closing ResultSet")).when(mockRs).close();

        // Create service with mocked connection
        UserSongService service = new UserSongService(mockConn);

        // Act
        boolean result = service.addSong(userId, title, artist, year);

        // Assert
        assertTrue(result); // Should still succeed despite the exception

        // Verify rs.close() was called
        verify(mockRs).close();
        verify(mockInsertStmt).executeUpdate();
    }

    @Test
    public void testAddSong_PreparedStatementCloseException() throws SQLException {
        // Arrange
        int userId = 1;
        String title = "Test Song";
        String artist = "Test Artist";
        String year = "2023";

        // Create mocks
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);

        // Setup mocks
        when(mockConn.prepareStatement(contains("SELECT COUNT(*)"))).thenReturn(mockCheckStmt);
        when(mockConn.prepareStatement(startsWith("INSERT INTO"))).thenReturn(mockInsertStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false); // Song doesn't exist

        // This is key - make checkStmt.close() throw an exception
        doThrow(new SQLException("Error closing PreparedStatement")).when(mockCheckStmt).close();

        // Create service with mocked connection
        UserSongService service = new UserSongService(mockConn);

        // Act
        boolean result = service.addSong(userId, title, artist, year);

        // Assert
        assertTrue(result); // Should still succeed despite the exception

        // Verify checkStmt.close() was called
        verify(mockCheckStmt).close();
        verify(mockInsertStmt).executeUpdate();
    }

    @Test
    public void testGetArtistAndYearBySongTitleWithResourceCloseException() throws SQLException {
        // Arrange
        String songTitle = "Test Song";

        // Create mocks with special behavior
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        // Mock normal query execution
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getString("artist")).thenReturn("Test Artist");
        when(mockRs.getString("year")).thenReturn("2023");

        // This is the key: make close() throw an exception
        doThrow(new SQLException("Error closing statement")).when(mockStmt).close();

        // Create service with our mocked connection
        UserSongService service = new UserSongService(mockConn);

        // Act
        Map<String, String> result = service.getArtistAndYearBySongTitle(songTitle);

        // Assert
        assertEquals("Test Artist", result.get("artist"));
        assertEquals("2023", result.get("year"));

        // Verify interactions
        verify(mockConn).prepareStatement(eq("SELECT artist, year FROM userSongs WHERE song_title = ? LIMIT 1"));
        verify(mockStmt).setString(1, songTitle);
        verify(mockStmt).executeQuery();
        verify(mockStmt).close(); // Verify close was called, which would trigger the exception
    }

    @Test
    public void testGetArtistAndYearBySongTitleWithNullResultSet() throws SQLException {
        // Arrange
        String songTitle = "Test Song";

        // Create a custom connection that will lead to a null ResultSet scenario
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);

        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        // This will cause rs to be null, testing the if (rs != null) branch
        when(mockStmt.executeQuery()).thenThrow(new SQLException("Database error"));

        UserSongService service = new UserSongService(mockConn);

        // Act & Assert
        assertThrows(SQLException.class, () ->
                service.getArtistAndYearBySongTitle(songTitle)
        );

        // Verify the interactions that did occur
        verify(mockConn).prepareStatement(anyString());
        verify(mockStmt).setString(1, songTitle);
        verify(mockStmt).executeQuery();
    }

    @Test
    public void testGetArtistAndYearBySongTitleWithNullStatement() throws SQLException {
        // Arrange
        String songTitle = "Test Song";

        // Create a connection that returns null for prepareStatement
        Connection mockConn = mock(Connection.class);
        when(mockConn.prepareStatement(anyString())).thenReturn(null);

        UserSongService service = new UserSongService(mockConn);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                service.getArtistAndYearBySongTitle(songTitle)
        );

        // Verify prepareStatement was called
        verify(mockConn).prepareStatement(anyString());
    }

    @Test
    public void testGetArtistAndYearBySongTitleWithResultSetCloseException() throws SQLException {
        // Arrange
        String songTitle = "Test Song";

        // Create mocks
        Connection mockConn = mock(Connection.class);
        PreparedStatement mockStmt = mock(PreparedStatement.class);
        ResultSet mockRs = mock(ResultSet.class);

        // Set up normal execution
        when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
        when(mockStmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getString("artist")).thenReturn("Test Artist");
        when(mockRs.getString("year")).thenReturn("2023");

        // Make rs.close() throw exception
        doThrow(new SQLException("Error closing ResultSet")).when(mockRs).close();

        UserSongService service = new UserSongService(mockConn);

        // Act - should succeed despite close exception
        Map<String, String> result = service.getArtistAndYearBySongTitle(songTitle);

        // Assert the method still works
        assertEquals("Test Artist", result.get("artist"));
        assertEquals("2023", result.get("year"));

        // Verify close was called
        verify(mockRs).close();
    }

    @Test
    public void testUpdateSongPositionsSuccess() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mocks for all of the prepared statements
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockTempStmt2 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt2 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(anyBoolean());
        doNothing().when(mockConnection).commit();

        // Setup the return values for prepareStatement calls in sequence
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1)
                .thenReturn(mockTempStmt2)
                .thenReturn(mockUpdateStmt1)
                .thenReturn(mockUpdateStmt2);

        // Setup each prepared statement's executeUpdate to return 1 (indicating success)
        when(mockTempStmt1.executeUpdate()).thenReturn(1);
        when(mockTempStmt2.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt1.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt2.executeUpdate()).thenReturn(1);

        // Act
        boolean result = userSongService.updateSongPositions(songId1, position1, songId2, position2);

        // Assert
        assertTrue(result);

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).commit();
        verify(mockConnection).setAutoCommit(true);

        // Verify first temporary update
        verify(mockTempStmt1).setInt(1, -position1);
        verify(mockTempStmt1).setInt(2, songId1);
        verify(mockTempStmt1).executeUpdate();

        // Verify second temporary update
        verify(mockTempStmt2).setInt(1, -position2);
        verify(mockTempStmt2).setInt(2, songId2);
        verify(mockTempStmt2).executeUpdate();

        // Verify first final position update
        verify(mockUpdateStmt1).setInt(1, position1);
        verify(mockUpdateStmt1).setInt(2, songId1);
        verify(mockUpdateStmt1).executeUpdate();

        // Verify second final position update
        verify(mockUpdateStmt2).setInt(1, position2);
        verify(mockUpdateStmt2).setInt(2, songId2);
        verify(mockUpdateStmt2).executeUpdate();
    }

    @Test
    public void testUpdateSongPositionsFirstTempUpdateFails() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mock for the first prepared statement that will throw an exception
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(anyBoolean());
        doNothing().when(mockConnection).rollback();

        // Setup the return value for the first prepareStatement call
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1);

        // Setup the first prepared statement to throw an exception
        when(mockTempStmt1.executeUpdate()).thenThrow(new SQLException("First temp update failed"));

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("First temp update failed", exception.getMessage());

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).rollback();
        verify(mockConnection).setAutoCommit(true);

        // Verify the first temp update was attempted
        verify(mockTempStmt1).setInt(1, -position1);
        verify(mockTempStmt1).setInt(2, songId1);
        verify(mockTempStmt1).executeUpdate();
    }

    @Test
    public void testUpdateSongPositionsSecondTempUpdateFails() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mocks for the prepared statements
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockTempStmt2 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(anyBoolean());
        doNothing().when(mockConnection).rollback();

        // Setup the return values for prepareStatement calls
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1)
                .thenReturn(mockTempStmt2);

        // First statement succeeds, second fails
        when(mockTempStmt1.executeUpdate()).thenReturn(1);
        when(mockTempStmt2.executeUpdate()).thenThrow(new SQLException("Second temp update failed"));

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("Second temp update failed", exception.getMessage());

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).rollback();
        verify(mockConnection).setAutoCommit(true);

        // Verify first temp update was successful
        verify(mockTempStmt1).setInt(1, -position1);
        verify(mockTempStmt1).setInt(2, songId1);
        verify(mockTempStmt1).executeUpdate();

        // Verify second temp update was attempted
        verify(mockTempStmt2).setInt(1, -position2);
        verify(mockTempStmt2).setInt(2, songId2);
        verify(mockTempStmt2).executeUpdate();
    }

    @Test
    public void testUpdateSongPositionsFirstFinalUpdateFails() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mocks for the prepared statements
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockTempStmt2 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt1 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(anyBoolean());
        doNothing().when(mockConnection).rollback();

        // Setup the return values for prepareStatement calls
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1)
                .thenReturn(mockTempStmt2)
                .thenReturn(mockUpdateStmt1);

        // First two statements succeed, third fails
        when(mockTempStmt1.executeUpdate()).thenReturn(1);
        when(mockTempStmt2.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt1.executeUpdate()).thenThrow(new SQLException("First final update failed"));

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("First final update failed", exception.getMessage());

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).rollback();
        verify(mockConnection).setAutoCommit(true);

        // Verify first temp update was successful
        verify(mockTempStmt1).setInt(1, -position1);
        verify(mockTempStmt1).setInt(2, songId1);
        verify(mockTempStmt1).executeUpdate();

        // Verify second temp update was successful
        verify(mockTempStmt2).setInt(1, -position2);
        verify(mockTempStmt2).setInt(2, songId2);
        verify(mockTempStmt2).executeUpdate();

        // Verify first final update was attempted
        verify(mockUpdateStmt1).setInt(1, position1);
        verify(mockUpdateStmt1).setInt(2, songId1);
        verify(mockUpdateStmt1).executeUpdate();
    }

    @Test
    public void testUpdateSongPositionsSecondFinalUpdateFails() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mocks for the prepared statements
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockTempStmt2 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt2 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(anyBoolean());
        doNothing().when(mockConnection).rollback();

        // Setup the return values for prepareStatement calls
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1)
                .thenReturn(mockTempStmt2)
                .thenReturn(mockUpdateStmt1)
                .thenReturn(mockUpdateStmt2);

        // First three statements succeed, fourth fails
        when(mockTempStmt1.executeUpdate()).thenReturn(1);
        when(mockTempStmt2.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt1.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt2.executeUpdate()).thenThrow(new SQLException("Second final update failed"));

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("Second final update failed", exception.getMessage());

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).rollback();
        verify(mockConnection).setAutoCommit(true);

        // Verify the execution of each statement
        verify(mockTempStmt1).executeUpdate();
        verify(mockTempStmt2).executeUpdate();
        verify(mockUpdateStmt1).executeUpdate();
        verify(mockUpdateStmt2).executeUpdate();
    }

    @Test
    public void testUpdateSongPositionsCommitFails() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mocks for the prepared statements
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockTempStmt2 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt2 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(false);
        // Simulate commit failure
        doThrow(new SQLException("Commit failed")).when(mockConnection).commit();
        doNothing().when(mockConnection).rollback();
        doNothing().when(mockConnection).setAutoCommit(true);

        // Setup the return values for prepareStatement calls
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1)
                .thenReturn(mockTempStmt2)
                .thenReturn(mockUpdateStmt1)
                .thenReturn(mockUpdateStmt2);

        // All statements execute successfully
        when(mockTempStmt1.executeUpdate()).thenReturn(1);
        when(mockTempStmt2.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt1.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt2.executeUpdate()).thenReturn(1);

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("Commit failed", exception.getMessage());

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).commit(); // Commit was attempted
        verify(mockConnection).rollback(); // Rollback due to failed commit
        verify(mockConnection).setAutoCommit(true);

        // Verify all statements were executed
        verify(mockTempStmt1).executeUpdate();
        verify(mockTempStmt2).executeUpdate();
        verify(mockUpdateStmt1).executeUpdate();
        verify(mockUpdateStmt2).executeUpdate();
    }

    @Test
    public void testUpdateSongPositionsRollbackFails() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mock for the first prepared statement that will throw an exception
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(false);
        // Simulate rollback failure
        doThrow(new SQLException("Rollback failed")).when(mockConnection).rollback();

        // Setup the return value for the first prepareStatement call
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1);

        // Setup the first prepared statement to throw an exception
        when(mockTempStmt1.executeUpdate()).thenThrow(new SQLException("First temp update failed"));

        // Act & Assert
        // We expect the rollback exception to be thrown since it overwrites the original exception
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("Rollback failed", exception.getMessage());

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).rollback(); // Rollback was attempted
        verify(mockConnection).setAutoCommit(true);
    }

    @Test
    public void testUpdateSongPositionsSetAutoCommitFalseThrowsException() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Setup connection to throw exception on setAutoCommit(false)
        doThrow(new SQLException("Failed to set auto commit")).when(mockConnection).setAutoCommit(false);

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("Failed to set auto commit", exception.getMessage());

        // Verify interaction
        verify(mockConnection).setAutoCommit(false);
        // No rollback should be called since we didn't enter the try block
        verify(mockConnection, never()).rollback();
        // AutoCommit(true) should not be called either
        verify(mockConnection, never()).setAutoCommit(true);
    }

    @Test
    public void testUpdateSongPositionsFinalSetAutoCommitThrowsException() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;

        // Create mocks for all of the prepared statements
        PreparedStatement mockTempStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockTempStmt2 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt1 = mock(PreparedStatement.class);
        PreparedStatement mockUpdateStmt2 = mock(PreparedStatement.class);

        // Setup connection behavior for transaction management
        doNothing().when(mockConnection).setAutoCommit(false);
        doNothing().when(mockConnection).commit();
        // The final setAutoCommit(true) will throw an exception
        doThrow(new SQLException("Failed to reset auto commit")).when(mockConnection).setAutoCommit(true);

        // Setup the return values for prepareStatement calls
        when(mockConnection.prepareStatement("UPDATE userSongs SET position = ? WHERE song_id = ?"))
                .thenReturn(mockTempStmt1)
                .thenReturn(mockTempStmt2)
                .thenReturn(mockUpdateStmt1)
                .thenReturn(mockUpdateStmt2);

        // All statements execute successfully
        when(mockTempStmt1.executeUpdate()).thenReturn(1);
        when(mockTempStmt2.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt1.executeUpdate()).thenReturn(1);
        when(mockUpdateStmt2.executeUpdate()).thenReturn(1);

        // Act & Assert
        // The method should have completed successfully before the finally block,
        // so the exception in finally shouldn't affect the result but should be thrown
        SQLException exception = assertThrows(SQLException.class, () ->
                userSongService.updateSongPositions(songId1, position1, songId2, position2));

        assertEquals("Failed to reset auto commit", exception.getMessage());

        // Verify transaction management
        verify(mockConnection).setAutoCommit(false);
        verify(mockConnection).commit();
        verify(mockConnection).setAutoCommit(true);

        // Verify all statements were executed
        verify(mockTempStmt1).executeUpdate();
        verify(mockTempStmt2).executeUpdate();
        verify(mockUpdateStmt1).executeUpdate();
        verify(mockUpdateStmt2).executeUpdate();
    }

    @Test
    public void testReorderSongs_UpdateSongPositionsReturnsTrue() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;
        int userId = 1;

        // Create a partial mock of UserSongService
        UserSongService spyService = spy(userSongService);

        // Mock the helper methods
        doReturn(true).when(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        doReturn(true).when(spyService).updateSongPositions(songId1, position1, songId2, position2);

        // Act
        boolean result = spyService.reorderSongs(songId1, position1, songId2, position2, userId);

        // Assert
        assertTrue(result);

        // Verify both helper methods were called
        verify(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        verify(spyService).updateSongPositions(songId1, position1, songId2, position2);
    }

    @Test
    public void testReorderSongs_UpdateSongPositionsReturnsFalse() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;
        int userId = 1;

        // Create a partial mock of UserSongService
        UserSongService spyService = spy(userSongService);

        // Mock the helper methods
        doReturn(true).when(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        doReturn(false).when(spyService).updateSongPositions(songId1, position1, songId2, position2);

        // Act
        boolean result = spyService.reorderSongs(songId1, position1, songId2, position2, userId);

        // Assert
        assertFalse(result);

        // Verify both helper methods were called
        verify(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        verify(spyService).updateSongPositions(songId1, position1, songId2, position2);
    }

    @Test
    public void testReorderSongs_UpdateSongPositionsThrowsException() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;
        int userId = 1;

        // Create a partial mock of UserSongService
        UserSongService spyService = spy(userSongService);

        // Mock the helper methods
        doReturn(true).when(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        doThrow(new SQLException("Database error")).when(spyService).updateSongPositions(songId1, position1, songId2, position2);

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                spyService.reorderSongs(songId1, position1, songId2, position2, userId));

        assertEquals("Database error", exception.getMessage());

        // Verify both helper methods were called
        verify(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        verify(spyService).updateSongPositions(songId1, position1, songId2, position2);
    }

    @Test
    public void testReorderSongs_CheckSongsBelongToUserThrowsException() throws SQLException {
        // Arrange
        int songId1 = 101;
        int position1 = 1;
        int songId2 = 102;
        int position2 = 2;
        int userId = 1;

        // Create a partial mock of UserSongService
        UserSongService spyService = spy(userSongService);

        // Mock the checkSongsBelongToUser method to throw an exception
        doThrow(new SQLException("Database error during check")).when(spyService)
                .checkSongsBelongToUser(songId1, songId2, userId);

        // Act & Assert
        SQLException exception = assertThrows(SQLException.class, () ->
                spyService.reorderSongs(songId1, position1, songId2, position2, userId));

        assertEquals("Database error during check", exception.getMessage());

        // Verify checkSongsBelongToUser was called but updateSongPositions was not
        verify(spyService).checkSongsBelongToUser(songId1, songId2, userId);
        verify(spyService, never()).updateSongPositions(anyInt(), anyInt(), anyInt(), anyInt());
    }
}