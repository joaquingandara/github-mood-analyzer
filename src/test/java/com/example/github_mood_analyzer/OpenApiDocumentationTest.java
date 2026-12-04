package com.example.github_mood_analyzer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "github.token=test-token")
class OpenApiDocumentationTest {

    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void publishesMoodEndpointAndResponseSchema() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("GitHub Repository Mood Analyzer API"))
                .andExpect(jsonPath("$.paths['/mood/{owner}/{repo}'].get.summary")
                        .value("Analyze a repository's pull request review comments"))
                .andExpect(jsonPath(
                        "$.components.schemas.MoodResponse.properties.sentimentBreakdown"
                ).exists())
                .andExpect(jsonPath(
                        "$.components.schemas.MoodResponse.properties.positiveExamples.maxItems"
                ).value(2))
                .andExpect(jsonPath(
                        "$.components.schemas.MoodResponse.properties.potentiallyOffensiveLanguageExamples.maxItems"
                ).value(2));
    }
}
