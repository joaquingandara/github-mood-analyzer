package com.example.github_mood_analyzer.service;

import com.example.github_mood_analyzer.dto.GitHubRepoDto;
import com.example.github_mood_analyzer.dto.MoodResponse;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;

@Service
public class MoodService {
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
        boolean hasBadWords = false;
        for (GitHubRepoDto comment : comments) {
            SentimentLabel label = sentimentAnalyzer.analyze(comment.getBody());
            sentimentCounts.merge(label, 1, Integer::sum);
            totalScore += switch (label) {
                case POSITIVE -> 1;
                case NEUTRAL -> 0;
                case NEGATIVE -> -1;
            };
            hasBadWords |= badWordDetector.containsBadWords(comment.getBody());
        }

        double averageScore = comments.isEmpty() ? 0 : totalScore / comments.size();
        SentimentLabel overallMood = moodForScore(averageScore);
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
                hasBadWords
        );
    }

    public String calculateMood(List<GitHubRepoDto> comments) {
        double totalScore = 0;
        for (GitHubRepoDto comment : comments) {
            SentimentLabel result = sentimentAnalyzer.analyze(comment.getBody());
            totalScore += switch (result) {
                case POSITIVE -> 1;
                case NEUTRAL -> 0;
                case NEGATIVE -> -1;
            };
        }

        double averageScore = comments.isEmpty() ? 0 : totalScore / comments.size();
        return moodForScore(averageScore).name();
    }

    private SentimentLabel moodForScore(double averageScore) {
        if (averageScore > 0.2) return SentimentLabel.POSITIVE;
        if (averageScore < -0.2) return SentimentLabel.NEGATIVE;
        return SentimentLabel.NEUTRAL;
    }
}
