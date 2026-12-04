package com.example.github_mood_analyzer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Schema(description = "Sentiment and language-signal summary for a GitHub repository.")
public class MoodResponse {

    @Getter
    @Schema(description = "Repository analyzed in owner/repository format.", example = "octocat/Hello-World")
    private String repository;
    @Getter
    @Schema(description = "GitHub data source used for the analysis.", example = "pull_request_review_comments")
    private String source;
    @Getter
    @Schema(description = "Number of review comments analyzed.", example = "42")
    private int totalComments;
    @Getter
    @Schema(
            description = "Overall mood based on positive (+1), neutral (0), and negative (-1) comment scores.",
            allowableValues = {"POSITIVE", "NEUTRAL", "NEGATIVE"}
    )
    private String overallMood;
    @Getter
    @Schema(description = "Number of comments classified into each sentiment.")
    private SentimentBreakdown sentimentBreakdown;
    @Getter
    @Schema(description = "True if any analyzed comment matched the configured potentially offensive language list.")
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

    @Schema(description = "Counts of review comments by sentiment classification.")
    public static class SentimentBreakdown {
        @Getter
        @Schema(description = "Positive comments.", example = "20")
        private int positive;
        @Getter
        @Schema(description = "Neutral comments.", example = "12")
        private int neutral;
        @Getter
        @Schema(description = "Negative comments.", example = "10")
        private int negative;

        public SentimentBreakdown(int positive, int neutral, int negative) {
            this.positive = positive;
            this.neutral = neutral;
            this.negative = negative;
        }
    }
}
