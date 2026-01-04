package edu.usc.csci310.project.exception;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;
import java.util.Map;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler h = new GlobalExceptionHandler();

    @Test
    void handleSQLException() {
        SQLException ex = new SQLException("Database connection error");
        ResponseEntity<Map<String, String>> response = h.handleSQLException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Database connection error", response.getBody().get("error"));
    }

    @Test
    void handleGenericException() {
        Exception ex = new RuntimeException("Something went wrong");
        ResponseEntity<Map<String, String>> response = h.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred", response.getBody().get("error"));
        assertEquals("Something went wrong", response.getBody().get("details"));
    }
}