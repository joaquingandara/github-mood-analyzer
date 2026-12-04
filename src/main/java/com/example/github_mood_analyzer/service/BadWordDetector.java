package com.example.github_mood_analyzer.service;

import com.example.github_mood_analyzer.dto.BadWordsConfig;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class BadWordDetector {
    private static final String TOKEN_BOUNDARY = "(?<![\\p{L}\\p{N}_])";
    private static final String TOKEN_END = "(?![\\p{L}\\p{N}_])";

    private final List<Pattern> badWordPatterns;

    public BadWordDetector(ObjectMapper objectMapper) throws IOException {
        BadWordsConfig config;
        try (InputStream input = Objects.requireNonNull(
                getClass().getClassLoader().getResourceAsStream("bad-words.json"),
                "Missing bad-words.json resource"
        )) {
            config = objectMapper.readValue(input, BadWordsConfig.class);
        }

        if (config == null || config.badWords == null) {
            throw new IllegalStateException("bad-words.json must contain a badWords list");
        }
        this.badWordPatterns = config.badWords.stream()
                .map(BadWordDetector::normalize)
                .filter(term -> !term.isBlank())
                .map(BadWordDetector::wordPattern)
                .toList();
    }

    public boolean containsBadWords(String text) {
        if (text == null || text.isBlank()) return false;
        String normalized = normalize(text);
        return badWordPatterns.stream().anyMatch(pattern -> pattern.matcher(normalized).find());
    }

    private static Pattern wordPattern(String term) {
        String expression = Arrays.stream(term.split("\\s+"))
                .map(Pattern::quote)
                .collect(Collectors.joining("\\s+"));
        return Pattern.compile(TOKEN_BOUNDARY + expression + TOKEN_END);
    }

    private static String normalize(String text) {
        String compatibilityNormalized = Normalizer.normalize(text, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT);
        return compatibilityNormalized.replaceAll("[^\\p{L}\\p{N}_]+", " ").strip();
    }
}
