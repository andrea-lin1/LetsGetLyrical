package edu.usc.csci310.project.requests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SongReorderRequestTest {

    private SongReorderRequest request;

    @BeforeEach
    public void setUp() {
        request = new SongReorderRequest();
    }

    @Test
    public void testSongId1GetterAndSetter() {
        // Test initial value is default (0)
        assertEquals(0, request.getSongId1());

        // Test setter works
        request.setSongId1(5);
        assertEquals(5, request.getSongId1());

        // Test another value
        request.setSongId1(10);
        assertEquals(10, request.getSongId1());
    }

    @Test
    public void testPosition1GetterAndSetter() {
        // Test initial value is default (0)
        assertEquals(0, request.getPosition1());

        // Test setter works
        request.setPosition1(3);
        assertEquals(3, request.getPosition1());

        // Test another value
        request.setPosition1(7);
        assertEquals(7, request.getPosition1());
    }

    @Test
    public void testSongId2GetterAndSetter() {
        // Test initial value is default (0)
        assertEquals(0, request.getSongId2());

        // Test setter works
        request.setSongId2(8);
        assertEquals(8, request.getSongId2());

        // Test another value
        request.setSongId2(15);
        assertEquals(15, request.getSongId2());
    }

    @Test
    public void testPosition2GetterAndSetter() {
        // Test initial value is default (0)
        assertEquals(0, request.getPosition2());

        // Test setter works
        request.setPosition2(4);
        assertEquals(4, request.getPosition2());

        // Test another value
        request.setPosition2(9);
        assertEquals(9, request.getPosition2());
    }

    @Test
    public void testAllFieldsSetAndGet() {
        // Set all fields
        request.setSongId1(1);
        request.setPosition1(2);
        request.setSongId2(3);
        request.setPosition2(4);

        // Verify all fields were set correctly
        assertEquals(1, request.getSongId1());
        assertEquals(2, request.getPosition1());
        assertEquals(3, request.getSongId2());
        assertEquals(4, request.getPosition2());
    }
}