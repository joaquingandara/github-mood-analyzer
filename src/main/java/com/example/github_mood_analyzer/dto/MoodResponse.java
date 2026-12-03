package com.example.github_mood_analyzer.dto;

import lombok.Getter;

public class MoodResponse {

    @Getter
    private String repository;
    @Getter
    private String source;
    @Getter
    private int totalComments;
    @Getter
    private String overallMood;
    @Getter
    private SentimentBreakdown sentimentBreakdown;
    @Getter
    private boolean potentiallyOffensiveLanguageDetected;

    public MoodResponse(
            String repository,
            String source,
            int totalComments,
            String overallMood,
            SentimentBreakdown sentimentBreakdown,
            boolean potentiallyOffensiveLanguageDetected
    ) {
        this.repository = repository;
        this.source = source;
        this.totalComments = totalComments;
        this.overallMood = overallMood;
        this.sentimentBreakdown = sentimentBreakdown;
        this.potentiallyOffensiveLanguageDetected = potentiallyOffensiveLanguageDetected;
    }

    public static class SentimentBreakdown {
        @Getter
        private int positive;
        @Getter
        private int neutral;
        @Getter
        private int negative;

        public SentimentBreakdown(int positive, int neutral, int negative) {
            this.positive = positive;
            this.neutral = neutral;
            this.negative = negative;
        }
    }
}
