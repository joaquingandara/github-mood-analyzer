package com.example.github_mood_analyzer.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "GitHub Repository Mood Analyzer API",
                version = "0.0.1",
                description = "Analyzes GitHub pull request review comments for sentiment and potentially offensive language."
        )
)
public class OpenApiConfig {
}
