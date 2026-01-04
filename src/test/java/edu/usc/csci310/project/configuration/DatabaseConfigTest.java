package edu.usc.csci310.project.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DatabaseConfigTest {

    @Test
    void sqliteConnection_works() {
        DatabaseConfig databaseConfig = new DatabaseConfig();
        Connection mockConn = mock();

        try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
            driverManager.when(() -> DriverManager.getConnection("jdbc:sqlite:data.db")).thenReturn(mockConn);
            Connection result = databaseConfig.sqliteConnection();

            assertSame(mockConn, result);
            driverManager.verify(() -> DriverManager.getConnection("jdbc:sqlite:data.db"));
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}

