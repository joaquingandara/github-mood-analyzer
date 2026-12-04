package com.example.github_mood_analyzer.service;

public class GitHubCommentsLimitExceededException extends RuntimeException {

    public GitHubCommentsLimitExceededException(int maxPages) {
        super("Repository has more pull request review comments than the analysis limit of "
                + maxPages + " pages.");
    }
}
