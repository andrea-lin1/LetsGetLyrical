package edu.usc.csci310.project.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class LemmatizerControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private LemmatizerController lemmatizerController;

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(lemmatizerController).build();
        objectMapper = new ObjectMapper(); // Initialize the ObjectMapper
    }

    @Test
    public void testLemmatizeWithValidText() throws Exception {
        String inputText = "Running is fun";

        String response = mockMvc.perform(post("/api/lemmatize")
                        .contentType("application/json")
                        .content(inputText))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Map<String, String>> result = parseJsonResponse(response);

        assertEquals(3, result.size(), "Expected 3 lemmatized words in the result.");
    }

    private List<Map<String, String>> parseJsonResponse(String response) throws Exception {
        return objectMapper.readValue(response, new TypeReference<List<Map<String, String>>>() {});
    }
}
