package edu.usc.csci310.project.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

class DatabaseInitializerTest {

    private Connection connection;
    private Statement statement;
    private DatabaseInitializer initializer;

    @BeforeEach
    void setup() throws SQLException {
        connection = mock(Connection.class);
        statement = mock(Statement.class);
        when(connection.createStatement()).thenReturn(statement);
        initializer = new DatabaseInitializer(connection);
    }

    @Test
    void initializeDatabase_success() throws SQLException {
        // Act
        initializer.initializeDatabase();

        // Assert
        verify(connection).createStatement();
        verify(statement, times(6)).executeUpdate(anyString());
        verify(statement).executeUpdate(contains("CREATE TABLE IF NOT EXISTS users"));
        verify(statement).executeUpdate(contains("CREATE TABLE IF NOT EXISTS userSongs"));
        verify(statement).close();
    }

    @Test
    void initializeDatabase_sqlExceptionOnCreateStatement() throws SQLException {
        // Arrange
        when(connection.createStatement()).thenThrow(new SQLException("Error creating statement"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> initializer.initializeDatabase());
        assertEquals("Error initializing the database schema", exception.getMessage());
        assertTrue(exception.getCause() instanceof SQLException);
    }

    @Test
    void initializeDatabase_sqlExceptionOnExecuteUpdate() throws SQLException {
        // Arrange
        when(statement.executeUpdate(anyString())).thenThrow(new SQLException("Error executing update"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> initializer.initializeDatabase());
        assertEquals("Error initializing the database schema", exception.getMessage());
        assertTrue(exception.getCause() instanceof SQLException);
    }

    @Test
    void initializeDatabase_sqlExceptionOnClose() throws SQLException {
        // Arrange
        doThrow(new SQLException("Error closing statement")).when(statement).close();

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> initializer.initializeDatabase());
        assertEquals("Error initializing the database schema", exception.getMessage());
        assertTrue(exception.getCause() instanceof SQLException);

        // Verify that both execute updates were still attempted
        verify(statement, times(6)).executeUpdate(anyString());
    }
}