package com.example.github_mood_analyzer.service;

import com.example.github_mood_analyzer.dto.GitHubRepoDto;
import com.example.github_mood_analyzer.dto.MoodResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MoodServiceTest {

    @Test
    void analyzesAllCommentsAndReturnsSentimentCounts() {
        GithubService githubService = mock(GithubService.class);
        StanfordSentimentAnalyzer sentimentAnalyzer = mock(StanfordSentimentAnalyzer.class);
        BadWordDetector badWordDetector = mock(BadWordDetector.class);
        GitHubRepoDto positive = comment("Positive");
        GitHubRepoDto neutral = comment("Neutral");
        GitHubRepoDto negative = comment("Negative");
        when(githubService.getAllPullRequestComments("octocat", "hello-world"))
                .thenReturn(List.of(positive, neutral, negative));
        when(sentimentAnalyzer.analyze("Positive")).thenReturn(MoodService.SentimentLabel.POSITIVE);
        when(sentimentAnalyzer.analyze("Neutral")).thenReturn(MoodService.SentimentLabel.NEUTRAL);
        when(sentimentAnalyzer.analyze("Negative")).thenReturn(MoodService.SentimentLabel.NEGATIVE);
        when(badWordDetector.containsBadWords("Positive")).thenReturn(false);
        when(badWordDetector.containsBadWords("Neutral")).thenReturn(true);
        when(badWordDetector.containsBadWords("Negative")).thenReturn(false);

        MoodResponse response = new MoodService(githubService, sentimentAnalyzer, badWordDetector)
                .analyzeRepoMood("octocat", "hello-world");

        assertEquals("octocat/hello-world", response.getRepository());
        assertEquals("pull_request_review_comments", response.getSource());
        assertEquals(3, response.getTotalComments());
        assertEquals("NEUTRAL", response.getOverallMood());
        assertEquals(1, response.getSentimentBreakdown().getPositive());
        assertEquals(1, response.getSentimentBreakdown().getNeutral());
        assertEquals(1, response.getSentimentBreakdown().getNegative());
        assertTrue(response.isPotentiallyOffensiveLanguageDetected());
    }

    @Test
    void emptyRepositoryHasNeutralMoodAndZeroCounts() {
        GithubService githubService = mock(GithubService.class);
        StanfordSentimentAnalyzer sentimentAnalyzer = mock(StanfordSentimentAnalyzer.class);
        BadWordDetector badWordDetector = mock(BadWordDetector.class);
        when(githubService.getAllPullRequestComments("octocat", "empty")).thenReturn(List.of());

        MoodResponse response = new MoodService(githubService, sentimentAnalyzer, badWordDetector)
                .analyzeRepoMood("octocat", "empty");

        assertEquals("NEUTRAL", response.getOverallMood());
        assertEquals(0, response.getTotalComments());
        assertEquals(0, response.getSentimentBreakdown().getPositive());
        assertEquals(0, response.getSentimentBreakdown().getNeutral());
        assertEquals(0, response.getSentimentBreakdown().getNegative());
        assertFalse(response.isPotentiallyOffensiveLanguageDetected());
    }

    @Test
    void calculateMoodScoresPositiveAndNegativeCommentsInOppositeDirections() {
        StanfordSentimentAnalyzer sentimentAnalyzer = mock(StanfordSentimentAnalyzer.class);
        MoodService service = new MoodService(
                mock(GithubService.class),
                sentimentAnalyzer,
                mock(BadWordDetector.class)
        );
        GitHubRepoDto positive = comment("Positive");
        GitHubRepoDto negative = comment("Negative");
        when(sentimentAnalyzer.analyze("Positive")).thenReturn(MoodService.SentimentLabel.POSITIVE);
        when(sentimentAnalyzer.analyze("Negative")).thenReturn(MoodService.SentimentLabel.NEGATIVE);

        assertEquals("POSITIVE", service.calculateMood(List.of(positive, positive)));
        assertEquals("NEGATIVE", service.calculateMood(List.of(negative, negative)));
    }

    private static GitHubRepoDto comment(String body) {
        GitHubRepoDto comment = mock(GitHubRepoDto.class);
        when(comment.getBody()).thenReturn(body);
        return comment;
    }
}
