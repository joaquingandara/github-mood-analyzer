package com.example.github_mood_analyzer.service;

import com.example.github_mood_analyzer.client.GitHubClient;
import com.example.github_mood_analyzer.dto.GitHubRepoDto;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GithubService {
    private static final int MAX_COMMENT_PAGES = 100;

    private final GitHubClient gitHubClient;

    public GithubService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    public List<GitHubRepoDto> getAllPullRequestComments(String owner, String repo) {
        List<GitHubRepoDto> allComments = new ArrayList<>();
        for (int page = 1; page <= MAX_COMMENT_PAGES + 1; page++) {
            List<GitHubRepoDto> pageComments = gitHubClient.fetchPullRequestCommentsPage(owner, repo, page);

            if (pageComments.isEmpty()) {
                return allComments;
            }

            if (page > MAX_COMMENT_PAGES) {
                throw new GitHubCommentsLimitExceededException(MAX_COMMENT_PAGES);
            }

            allComments.addAll(pageComments);
        }

        throw new IllegalStateException("Comment pagination ended unexpectedly");
    }

    // For testing purposes
    public List<GitHubRepoDto> getFirstPagePullRequestComments(String owner, String repo) {
        return gitHubClient.fetchPullRequestCommentsPage(owner, repo, 1);
    }
}
