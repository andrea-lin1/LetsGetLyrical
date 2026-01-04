package edu.usc.csci310.project.requests;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FriendsRequestTest {

    @Test
    void getFriendName() {
        FriendsRequest request = new FriendsRequest();
        request.setFriendName("John");
        assertEquals("John", request.getFriendName());
    }

    @Test
    void setFriendName() {
        FriendsRequest request = new FriendsRequest();
        request.setFriendName("John");
        assertEquals("John", request.getFriendName());
    }
}