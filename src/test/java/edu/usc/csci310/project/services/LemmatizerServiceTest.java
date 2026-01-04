package edu.usc.csci310.project.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LemmatizerServiceTest {

    private LemmatizerService lemmatizerService;

    @BeforeEach
    public void setUp() {
        lemmatizerService = new LemmatizerService();
    }

    @Test
    public void testConstructor() {
        assertNotNull(lemmatizerService, "LemmatizerService should be instantiated successfully.");
    }

    @Test
    public void testLemmatizeWithValidText() {
        String text = "Running is fun.";
        List<String> result = lemmatizerService.lemmatize(text);
        assertNotNull(result);
    }


}