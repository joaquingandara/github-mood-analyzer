package com.example.github_mood_analyzer.controller;

import com.example.github_mood_analyzer.exception.InvalidRepositoryPathException;
import com.example.github_mood_analyzer.service.GitHubCommentsLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;

import java.net.URI;

@Slf4j
@RestControllerAdvice
public class GithubMoodExceptionHandler {

    @ExceptionHandler(InvalidRepositoryPathException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRepositoryPath(
            InvalidRepositoryPathException ex,
            HttpServletRequest request
    ) {
        return problem(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(GitHubCommentsLimitExceededException.class)
    public ResponseEntity<ProblemDetail> handleCommentLimitExceeded(
            GitHubCommentsLimitExceededException ex,
            HttpServletRequest request
    ) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage(), request);
    }

    @ExceptionHandler(HttpStatusCodeException.class)
    public ResponseEntity<ProblemDetail> handleGitHubHttpError(
            HttpStatusCodeException ex,
            HttpServletRequest request
    ) {
        HttpStatus status;
        String detail;
        if (ex.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
            status = HttpStatus.NOT_FOUND;
            detail = "The repository or its pull request review comments were not found on GitHub.";
        } else if (isRateLimited(ex)) {
            status = HttpStatus.TOO_MANY_REQUESTS;
            detail = "The GitHub API rate limit has been reached. Try again later.";
        } else if (ex.getStatusCode().value() == HttpStatus.FORBIDDEN.value()) {
            status = HttpStatus.BAD_GATEWAY;
            detail = "GitHub denied the request. Check the configured token and API rate limit.";
        } else {
            status = HttpStatus.BAD_GATEWAY;
            detail = "GitHub returned an unsuccessful response.";
        }
        return problem(status, detail, request);
    }

    private boolean isRateLimited(HttpStatusCodeException ex) {
        if (ex.getStatusCode().value() == HttpStatus.TOO_MANY_REQUESTS.value()) {
            return true;
        }
        return ex.getStatusCode().value() == HttpStatus.FORBIDDEN.value()
                && ex.getResponseHeaders() != null
                && "0".equals(ex.getResponseHeaders().getFirst("X-RateLimit-Remaining"));
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ProblemDetail> handleGitHubConnectionError(
            RestClientException ex,
            HttpServletRequest request
    ) {
        log.warn("Unable to communicate with GitHub API", ex);
        return problem(HttpStatus.BAD_GATEWAY, "Unable to reach the GitHub API.", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unexpected error while analyzing repository mood", ex);
        return problem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred while analyzing repository mood.",
                request
        );
    }

    private ResponseEntity<ProblemDetail> problem(
            HttpStatus status,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        problem.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(status).body(problem);
    }
}
