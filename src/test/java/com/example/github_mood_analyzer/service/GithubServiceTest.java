package com.example.github_mood_analyzer.service;

import com.example.github_mood_analyzer.client.GitHubClient;
import com.example.github_mood_analyzer.dto.GitHubRepoDto;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GithubServiceTest {

    @Test
    void fetchesPagesUntilGitHubReturnsAnEmptyPage() {
        GitHubClient client = mock(GitHubClient.class);
        GithubService service = new GithubService(client);
        GitHubRepoDto comment = mock(GitHubRepoDto.class);
        when(client.fetchPullRequestCommentsPage("octocat", "hello-world", 1))
                .thenReturn(List.of(comment));
        when(client.fetchPullRequestCommentsPage("octocat", "hello-world", 2))
                .thenReturn(List.of());

        List<GitHubRepoDto> comments = service.getAllPullRequestComments("octocat", "hello-world");

        assertEquals(List.of(comment), comments);
        verify(client).fetchPullRequestCommentsPage("octocat", "hello-world", 2);
    }

    @Test
    void rejectsRepositoriesBeyondTheConfiguredPageLimit() {
        GitHubClient client = mock(GitHubClient.class);
        GithubService service = new GithubService(client);
        when(client.fetchPullRequestCommentsPage("octocat", "hello-world", 101))
                .thenReturn(List.of(mock(GitHubRepoDto.class)));
        when(client.fetchPullRequestCommentsPage("octocat", "hello-world", 1))
                .thenReturn(Collections.nCopies(100, null));
        when(client.fetchPullRequestCommentsPage("octocat", "hello-world", 2))
                .thenReturn(Collections.nCopies(100, null));
        when(client.fetchPullRequestCommentsPage("octocat", "hello-world", 3))
                .thenReturn(Collections.nCopies(100, null));
        for (int page = 4; page <= 100; page++) {
            when(client.fetchPullRequestCommentsPage("octocat", "hello-world", page))
                    .thenReturn(Collections.nCopies(100, null));
        }

        assertThrows(
                GitHubCommentsLimitExceededException.class,
                () -> service.getAllPullRequestComments("octocat", "hello-world")
        );
        verify(client).fetchPullRequestCommentsPage("octocat", "hello-world", 101);
    }
}
