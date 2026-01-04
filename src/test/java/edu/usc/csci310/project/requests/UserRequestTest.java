package edu.usc.csci310.project.requests;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserRequestTest {

    @Test
    void testUsernameGetterAndSetter() {
        UserRequest request = new UserRequest();
        request.setUsername("User");
        assertEquals("User", request.getUsername());
    }

    @Test
    void testPasswordGetterAndSetter() {
        UserRequest request = new UserRequest();
        request.setPassword("pass");
        assertEquals("pass", request.getPassword());
    }
}
