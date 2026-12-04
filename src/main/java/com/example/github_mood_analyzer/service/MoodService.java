package com.example.github_mood_analyzer.service;

import com.example.github_mood_analyzer.dto.GitHubRepoDto;
import com.example.github_mood_analyzer.dto.MoodResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;

@Service
public class MoodService {
    private static final int MAX_EXAMPLES_PER_CATEGORY = 2;
    private static final int MAX_EXCERPT_CODE_POINTS = 240;

    private final GithubService githubService;

    private final StanfordSentimentAnalyzer sentimentAnalyzer;

    private final BadWordDetector badWordDetector;

    public enum SentimentLabel {
        POSITIVE,
        NEUTRAL,
        NEGATIVE
    }

    public MoodService(GithubService gitHubClient, StanfordSentimentAnalyzer sentimentAnalyzer, BadWordDetector badWordDetector) {
        this.githubService = gitHubClient;
        this.sentimentAnalyzer = sentimentAnalyzer;
        this.badWordDetector = badWordDetector;
    }

    public MoodResponse analyzeRepoMood(String owner, String repo) {
        List<GitHubRepoDto> comments =
                githubService.getAllPullRequestComments(owner, repo);
        EnumMap<SentimentLabel, Integer> sentimentCounts = new EnumMap<>(SentimentLabel.class);
        for (SentimentLabel label : SentimentLabel.values()) {
            sentimentCounts.put(label, 0);
        }

        double totalScore = 0;
        List<AnalyzedComment> analyzedComments = new ArrayList<>();
        for (GitHubRepoDto comment : comments) {
            String body = comment.getBody();
            StanfordSentimentAnalyzer.SentimentAnalysis analysis =
                    sentimentAnalyzer.analyzeWithDetails(body);
            sentimentCounts.merge(analysis.label(), 1, Integer::sum);
            totalScore += analysis.score();
            analyzedComments.add(new AnalyzedComment(
                    body,
                    analysis.label(),
                    analysis.strength(),
                    badWordDetector.containsBadWords(body)
            ));
        }

        double averageScore = comments.isEmpty() ? 0 : totalScore / comments.size();
        SentimentLabel overallMood = moodForScore(averageScore);
        boolean hasBadWords = analyzedComments.stream().anyMatch(AnalyzedComment::potentiallyOffensive);
        return new MoodResponse(
                owner + "/" + repo,
                "pull_request_review_comments",
                comments.size(),
                overallMood.name(),
                new MoodResponse.SentimentBreakdown(
                        sentimentCounts.get(SentimentLabel.POSITIVE),
                        sentimentCounts.get(SentimentLabel.NEUTRAL),
                        sentimentCounts.get(SentimentLabel.NEGATIVE)
                ),
                hasBadWords,
                examplesFor(analyzedComments, SentimentLabel.POSITIVE),
                examplesFor(analyzedComments, SentimentLabel.NEUTRAL),
                examplesFor(analyzedComments, SentimentLabel.NEGATIVE),
                offensiveExamples(analyzedComments)
        );
    }

    public String calculateMood(List<GitHubRepoDto> comments) {
        double totalScore = 0;
        for (GitHubRepoDto comment : comments) {
            totalScore += sentimentAnalyzer.analyzeWithDetails(comment.getBody()).score();
        }

        double averageScore = comments.isEmpty() ? 0 : totalScore / comments.size();
        return moodForScore(averageScore).name();
    }

    private SentimentLabel moodForScore(double averageScore) {
        if (averageScore > 0.2) return SentimentLabel.POSITIVE;
        if (averageScore < -0.2) return SentimentLabel.NEGATIVE;
        return SentimentLabel.NEUTRAL;
    }

    private List<String> examplesFor(List<AnalyzedComment> comments, SentimentLabel label) {
        return comments.stream()
                .filter(comment -> comment.label() == label && hasText(comment.body()))
                .sorted(Comparator.comparingDouble(AnalyzedComment::strength).reversed())
                .limit(MAX_EXAMPLES_PER_CATEGORY)
                .map(comment -> excerpt(comment.body()))
                .toList();
    }

    private List<String> offensiveExamples(List<AnalyzedComment> comments) {
        return comments.stream()
                .filter(comment -> comment.potentiallyOffensive() && hasText(comment.body()))
                .limit(MAX_EXAMPLES_PER_CATEGORY)
                .map(comment -> excerpt(comment.body()))
                .toList();
    }

    private boolean hasText(String text) {
        return text != null && !text.isBlank();
    }

    private String excerpt(String text) {
        String excerpt = text.strip();
        int codePointCount = excerpt.codePointCount(0, excerpt.length());
        if (codePointCount <= MAX_EXCERPT_CODE_POINTS) {
            return excerpt;
        }
        int end = excerpt.offsetByCodePoints(0, MAX_EXCERPT_CODE_POINTS - 3);
        return excerpt.substring(0, end) + "...";
    }

    private record AnalyzedComment(
            String body,
            SentimentLabel label,
            double strength,
            boolean potentiallyOffensive
    ) {
    }
}
