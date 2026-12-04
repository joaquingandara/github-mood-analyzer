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
        when(sentimentAnalyzer.analyzeWithDetails("Positive"))
                .thenReturn(analysis(MoodService.SentimentLabel.POSITIVE, 0.8, 0.8));
        when(sentimentAnalyzer.analyzeWithDetails("Neutral"))
                .thenReturn(analysis(MoodService.SentimentLabel.NEUTRAL, 0, 0.7));
        when(sentimentAnalyzer.analyzeWithDetails("Negative"))
                .thenReturn(analysis(MoodService.SentimentLabel.NEGATIVE, -0.8, 0.8));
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
        assertEquals(List.of("Positive"), response.getPositiveExamples());
        assertEquals(List.of("Neutral"), response.getNeutralExamples());
        assertEquals(List.of("Negative"), response.getNegativeExamples());
        assertEquals(List.of("Neutral"), response.getPotentiallyOffensiveLanguageExamples());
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
        when(sentimentAnalyzer.analyzeWithDetails("Positive"))
                .thenReturn(analysis(MoodService.SentimentLabel.POSITIVE, 0.7, 0.9));
        when(sentimentAnalyzer.analyzeWithDetails("Negative"))
                .thenReturn(analysis(MoodService.SentimentLabel.NEGATIVE, -0.7, 0.9));

        assertEquals("POSITIVE", service.calculateMood(List.of(positive, positive)));
        assertEquals("NEGATIVE", service.calculateMood(List.of(negative, negative)));
    }

    @Test
    void selectsTopTwoSentimentExamplesAndFirstTwoFlaggedComments() {
        GithubService githubService = mock(GithubService.class);
        StanfordSentimentAnalyzer sentimentAnalyzer = mock(StanfordSentimentAnalyzer.class);
        BadWordDetector badWordDetector = mock(BadWordDetector.class);
        List<GitHubRepoDto> comments = List.of(
                comment("first flagged"),
                comment("strongest"),
                comment("second strongest")
        );
        when(githubService.getAllPullRequestComments("octocat", "examples")).thenReturn(comments);
        when(sentimentAnalyzer.analyzeWithDetails("first flagged"))
                .thenReturn(analysis(MoodService.SentimentLabel.POSITIVE, 0.5, 0.6));
        when(sentimentAnalyzer.analyzeWithDetails("strongest"))
                .thenReturn(analysis(MoodService.SentimentLabel.POSITIVE, 0.9, 0.95));
        when(sentimentAnalyzer.analyzeWithDetails("second strongest"))
                .thenReturn(analysis(MoodService.SentimentLabel.POSITIVE, 0.8, 0.85));
        when(badWordDetector.containsBadWords("first flagged")).thenReturn(true);
        when(badWordDetector.containsBadWords("strongest")).thenReturn(true);

        MoodResponse response = new MoodService(githubService, sentimentAnalyzer, badWordDetector)
                .analyzeRepoMood("octocat", "examples");

        assertEquals(List.of("strongest", "second strongest"), response.getPositiveExamples());
        assertEquals(
                List.of("first flagged", "strongest"),
                response.getPotentiallyOffensiveLanguageExamples()
        );
        assertEquals(List.of(), response.getNeutralExamples());
        assertEquals(List.of(), response.getNegativeExamples());
    }

    @Test
    void truncatesLongExamplesWithoutSplittingUnicodeCharacters() {
        GithubService githubService = mock(GithubService.class);
        StanfordSentimentAnalyzer sentimentAnalyzer = mock(StanfordSentimentAnalyzer.class);
        BadWordDetector badWordDetector = mock(BadWordDetector.class);
        String longComment = "a".repeat(236) + "😀" + "tail";
        GitHubRepoDto comment = comment(longComment);
        when(githubService.getAllPullRequestComments("octocat", "long")).thenReturn(List.of(comment));
        when(sentimentAnalyzer.analyzeWithDetails(longComment))
                .thenReturn(analysis(MoodService.SentimentLabel.NEGATIVE, -0.8, 0.9));

        MoodResponse response = new MoodService(githubService, sentimentAnalyzer, badWordDetector)
                .analyzeRepoMood("octocat", "long");
        String excerpt = response.getNegativeExamples().getFirst();

        assertEquals(240, excerpt.codePointCount(0, excerpt.length()));
        assertTrue(excerpt.endsWith("..."));
        assertTrue(excerpt.contains("😀"));
    }

    private static GitHubRepoDto comment(String body) {
        GitHubRepoDto comment = mock(GitHubRepoDto.class);
        when(comment.getBody()).thenReturn(body);
        return comment;
    }

    private static StanfordSentimentAnalyzer.SentimentAnalysis analysis(
            MoodService.SentimentLabel label,
            double score,
            double strength
    ) {
        return new StanfordSentimentAnalyzer.SentimentAnalysis(label, score, strength);
    }
}
