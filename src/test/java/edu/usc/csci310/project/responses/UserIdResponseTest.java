package edu.usc.csci310.project.responses;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserIdResponseTest {

    @Test
    void testConstructorAndGetter() {
        UserIdResponse response = new UserIdResponse(42);
        assertEquals(42, response.getId());
    }

    @Test
    void testSetter() {
        UserIdResponse response = new UserIdResponse(0);
        response.setId(99);
        assertEquals(99, response.getId());
    }
}
