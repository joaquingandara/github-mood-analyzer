package com.example.github_mood_analyzer.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.util.List;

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
    @Getter
    @ArraySchema(arraySchema = @Schema(description = "Up to two short excerpts from positive comments."), maxItems = 2)
    private List<String> positiveExamples;
    @Getter
    @ArraySchema(arraySchema = @Schema(description = "Up to two short excerpts from neutral comments."), maxItems = 2)
    private List<String> neutralExamples;
    @Getter
    @ArraySchema(arraySchema = @Schema(description = "Up to two short excerpts from negative comments."), maxItems = 2)
    private List<String> negativeExamples;
    @Getter
    @ArraySchema(
            arraySchema = @Schema(description = "Up to two short excerpts from comments that triggered the language detector."),
            maxItems = 2
    )
    private List<String> potentiallyOffensiveLanguageExamples;

    public MoodResponse(
            String repository,
            String source,
            int totalComments,
            String overallMood,
            SentimentBreakdown sentimentBreakdown,
            boolean potentiallyOffensiveLanguageDetected,
            List<String> positiveExamples,
            List<String> neutralExamples,
            List<String> negativeExamples,
            List<String> potentiallyOffensiveLanguageExamples
    ) {
        this.repository = repository;
        this.source = source;
        this.totalComments = totalComments;
        this.overallMood = overallMood;
        this.sentimentBreakdown = sentimentBreakdown;
        this.potentiallyOffensiveLanguageDetected = potentiallyOffensiveLanguageDetected;
        this.positiveExamples = List.copyOf(positiveExamples);
        this.neutralExamples = List.copyOf(neutralExamples);
        this.negativeExamples = List.copyOf(negativeExamples);
        this.potentiallyOffensiveLanguageExamples = List.copyOf(potentiallyOffensiveLanguageExamples);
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
