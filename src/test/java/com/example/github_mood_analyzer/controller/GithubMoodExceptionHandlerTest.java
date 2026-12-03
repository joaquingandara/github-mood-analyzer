package com.example.github_mood_analyzer.controller;

import com.example.github_mood_analyzer.exception.InvalidRepositoryPathException;
import com.example.github_mood_analyzer.service.GitHubCommentsLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GithubMoodExceptionHandlerTest {

    private final GithubMoodExceptionHandler handler = new GithubMoodExceptionHandler();
    private final HttpServletRequest request = request("/mood/octocat/repo");

    @Test
    void returnsBadRequestForInvalidRepositoryPath() {
        ProblemDetail problem = handler.handleInvalidRepositoryPath(
                new InvalidRepositoryPathException(),
                request
        ).getBody();

        assertEquals(400, problem.getStatus());
        assertEquals("/mood/octocat/repo", problem.getInstance().toString());
    }

    @Test
    void mapsGitHubNotFoundWithoutReturningUpstreamDetails() {
        ProblemDetail problem = handler.handleGitHubHttpError(
                HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND,
                        "Not Found",
                        null,
                        "private upstream detail".getBytes(),
                        null
                ),
                request
        ).getBody();

        assertEquals(404, problem.getStatus());
        assertFalse(problem.getDetail().contains("private upstream detail"));
    }

    @Test
    void mapsAnalysisLimitToUnprocessableContent() {
        ProblemDetail problem = handler.handleCommentLimitExceeded(
                new GitHubCommentsLimitExceededException(100),
                request
        ).getBody();

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT.value(), problem.getStatus());
    }

    @Test
    void mapsGitHubRateLimitToTooManyRequests() {
        ProblemDetail problem = handler.handleGitHubHttpError(
                HttpClientErrorException.create(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Too Many Requests",
                        null,
                        new byte[0],
                        null
                ),
                request
        ).getBody();

        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), problem.getStatus());
    }

    @Test
    void recognizesGitHubForbiddenRateLimitResponses() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-RateLimit-Remaining", "0");
        ProblemDetail problem = handler.handleGitHubHttpError(
                HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        headers,
                        new byte[0],
                        null
                ),
                request
        ).getBody();

        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), problem.getStatus());
    }

    @Test
    void mapsGitHubConnectionFailuresToBadGateway() {
        ProblemDetail problem = handler.handleGitHubConnectionError(
                new RestClientException("internal connection detail"),
                request
        ).getBody();

        assertEquals(HttpStatus.BAD_GATEWAY.value(), problem.getStatus());
        assertFalse(problem.getDetail().contains("internal connection detail"));
    }

    @Test
    void doesNotExposeUnexpectedExceptionMessages() {
        ProblemDetail problem = handler.handleGenericException(
                new IllegalStateException("sensitive internal detail"),
                request
        ).getBody();

        assertEquals(500, problem.getStatus());
        assertFalse(problem.getDetail().contains("sensitive internal detail"));
    }

    private static HttpServletRequest request(String uri) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn(uri);
        return request;
    }
}
