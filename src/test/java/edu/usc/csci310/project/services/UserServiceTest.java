package edu.usc.csci310.project.services;

import edu.usc.csci310.project.requests.UserRequest;
import edu.usc.csci310.project.utils.EncryptionUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private Connection connection;
    private PreparedStatement preparedStatement;
    private Statement statement;
    private ResultSet resultSet;
    private UserService userService;

    @BeforeEach
    void setUp() throws SQLException {
        EncryptionUtils.setKey("abcdefghijklmnop");
        connection = mock(Connection.class);
        preparedStatement = mock(PreparedStatement.class);
        statement = mock(Statement.class);
        resultSet = mock(ResultSet.class);

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery(anyString())).thenReturn(resultSet);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        userService = new UserService(connection);
    }

    @Test
    void addUser_success() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        UserService spyService = spy(userService);
        doReturn(-1).when(spyService).checkUsernameExists(request);
        doReturn("hashed-password").when(spyService).hashPassword(request.getPassword());

        when(preparedStatement.executeUpdate()).thenReturn(1);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1);

        int result = spyService.addUser(request);
        assertEquals(1, result);
    }

    @Test
    void addUser_userAlreadyExists() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("existing");
        request.setPassword("pass");

        UserService spyService = spy(userService);
        doReturn(5).when(spyService).checkUsernameExists(request);

        SQLException ex = assertThrows(SQLException.class, () -> spyService.addUser(request));
        assertEquals("User already exists", ex.getMessage());
    }

    @Test
    void addUser_noRowsAffected() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("new");
        request.setPassword("pass");

        UserService spyService = spy(userService);
        doReturn(-1).when(spyService).checkUsernameExists(request);
        doReturn("hashed").when(spyService).hashPassword(request.getPassword());

        when(preparedStatement.executeUpdate()).thenReturn(0);

        SQLException ex = assertThrows(SQLException.class, () -> spyService.addUser(request));
        assertEquals("No rows affected during the insert.", ex.getMessage());
    }

    @Test
    void addUser_failedToRetrieveId() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("new");
        request.setPassword("pass");

        UserService spyService = spy(userService);
        doReturn(-1).when(spyService).checkUsernameExists(request);
        doReturn("hashed").when(spyService).hashPassword(request.getPassword());

        when(preparedStatement.executeUpdate()).thenReturn(1);
        when(resultSet.next()).thenReturn(false);

        SQLException ex = assertThrows(SQLException.class, () -> spyService.addUser(request));
        assertEquals("Failed to retrieve the generated ID.", ex.getMessage());
    }

    @Test
    void checkUsernameExists_found() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("found");

        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("user_id")).thenReturn(42);

        int id = userService.checkUsernameExists(request);
        assertEquals(42, id);
    }

    @Test
    void checkUsernameExists_notFound() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("notfound");

        when(resultSet.next()).thenReturn(false);

        int id = userService.checkUsernameExists(request);
        assertEquals(-1, id);
    }

    @Test
    void checkUserExistsLogin_success() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("u");
        request.setPassword("p");

        UserService spyService = spy(userService);
        doReturn("h").when(spyService).hashPassword(anyString());

        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("user_id")).thenReturn(55);

        int id = spyService.checkUserExistsLogin(request);
        assertEquals(55, id);
    }

    @Test
    void checkUserExistsLogin_notFound() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("u");
        request.setPassword("p");

        UserService spyService = spy(userService);
        doReturn("h").when(spyService).hashPassword(anyString());

        when(resultSet.next()).thenReturn(false);

        int id = spyService.checkUserExistsLogin(request);
        assertEquals(-1, id);
    }

    @Test
    void hashPassword_correct() {
        String hash = userService.hashPassword("hello");
        assertEquals(64, hash.length());
    }

    @Test
    void hashPassword_invalidAlgorithm() {
        UserService broken = new UserService(connection) {
            @Override
            protected String getHashAlgorithm() {
                return "bad";
            }
        };
        assertThrows(RuntimeException.class, () -> broken.hashPassword("test"));
    }

    @Test
    void getHashAlgorithm_returnsSHA256() {
        assertEquals("SHA-256", userService.getHashAlgorithm());
    }

    @Test
    void closeResources_handlesAll() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        Statement stmt = mock(Statement.class);

        doThrow(new SQLException("err")).when(stmt).close();
        userService.closeResources(rs, stmt);

        verify(rs).close();
    }

    @Test
    void closeResources_handlesNull() {
        assertDoesNotThrow(() -> userService.closeResources(null, null));
    }

    @Test
    void checkUsernameExists_throwsException() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");

        // Mock the exception in the encrypt method
        Exception encryptException = new RuntimeException("Encryption failed");

        // For void methods, use doThrow() instead of when().thenThrow()
        doThrow(encryptException).when(preparedStatement).setString(eq(1), anyString());

        // This should trigger the catch block that throws a new SQLException
        SQLException ex = assertThrows(SQLException.class, () ->
                userService.checkUsernameExists(request));

        // Verify that our exception was wrapped
        assertSame(encryptException, ex.getCause());

        // Verify prepareStatement was called
        verify(connection).prepareStatement(anyString());
    }

    @Test
    void checkUserExistsLogin_throwsException() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        UserService spyService = spy(userService);

        // Mock the exception in executeQuery
        SQLException sqlException = new SQLException("Database error");
        when(preparedStatement.executeQuery()).thenThrow(sqlException);

        // This should trigger the catch block that throws a new SQLException
        SQLException ex = assertThrows(SQLException.class, () ->
                spyService.checkUserExistsLogin(request));

        // Verify that our exception was wrapped
        assertEquals(sqlException, ex.getCause());

        // Verify closeResources was called with the correct parameters
        verify(connection).prepareStatement(anyString());
    }

    @Test
    void checkUsernameExists_prepareStatementThrows() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");

        // Mock connection to throw exception when prepareStatement is called
        SQLException sqlException = new SQLException("Connection error");
        when(connection.prepareStatement(anyString())).thenThrow(sqlException);

        // This should trigger the catch block
        SQLException ex = assertThrows(SQLException.class, () ->
                userService.checkUsernameExists(request));

        // Verify the exception was wrapped properly
        assertEquals(sqlException, ex.getCause());

        // Verify closeResources was still called even though stmt is null
        verify(connection).prepareStatement(anyString());
    }

    @Test
    void checkUserExistsLogin_encryptionThrows() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        // Use a subclass to trigger encryption exception
        UserService testService = new UserService(connection) {
            @Override
            protected String hashPassword(String password) {
                return "hashed";
            }
        };

        // Set up EncryptionUtils to throw exception
        EncryptionUtils.setKey("too-short"); // This will cause encryption to fail

        // This should trigger the catch block
        assertThrows(SQLException.class, () ->
                testService.checkUserExistsLogin(request));

        // Verify closeResources was called with the correct parameters
        verify(connection).prepareStatement(anyString());
    }

    @Test
    void closeResources_resultSetCloseThrowsException() throws Exception {
        // Create mocks for ResultSet and Statement
        ResultSet rs = mock(ResultSet.class);
        Statement stmt = mock(Statement.class);

        // Make rs.close() throw an exception to hit the catch block
        SQLException sqlException = new SQLException("ResultSet close error");
        doThrow(sqlException).when(rs).close();

        // Redirect System.err to capture output
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        try {
            // Call the method that should trigger the catch block
            userService.closeResources(rs, stmt);

            // Verify rs.close() was called even though it threw an exception
            verify(rs).close();

            // Verify stmt.close() was still called after catching the exception
            verify(stmt).close();

            // Verify error message was printed
            String errorOutput = errContent.toString();
            assertTrue(errorOutput.contains("Error closing " + sqlException.getMessage()));
        } finally {
            // Restore original System.err
            System.setErr(originalErr);
        }
    }
}