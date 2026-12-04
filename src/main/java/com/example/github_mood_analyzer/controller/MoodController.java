package com.example.github_mood_analyzer.controller;

import com.example.github_mood_analyzer.dto.MoodResponse;
import com.example.github_mood_analyzer.exception.InvalidRepositoryPathException;
import com.example.github_mood_analyzer.service.MoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.regex.Pattern;

@RestController
@RequestMapping("/mood")
@Tag(name = "Mood analysis")
public class MoodController {
    private static final Pattern OWNER_PATTERN =
            Pattern.compile("(?i)[a-z0-9](?:[a-z0-9]|-(?=[a-z0-9])){0,38}");
    private static final Pattern REPOSITORY_PATTERN =
            Pattern.compile("[A-Za-z0-9._-]{1,100}");

    private final MoodService moodService;

    public MoodController(MoodService moodService) {
        this.moodService = moodService;
    }

    @GetMapping("/{owner}/{repo}")
    @Operation(
            summary = "Analyze a repository's pull request review comments",
            description = "Fetches up to 100 pages of public review comments and returns per-comment sentiment counts, overall mood, and up to two short example excerpts per sentiment and for comments flagged by the language detector."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Mood analysis completed",
                    content = @Content(schema = @Schema(implementation = MoodResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Owner or repository path is invalid",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Repository or review comments were not found on GitHub",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Repository exceeds the analysis page limit",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "429",
                    description = "GitHub API rate limit has been reached",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "GitHub API is unavailable or rejected the request",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    public MoodResponse mood(
            @Parameter(
                    name = "owner",
                    in = ParameterIn.PATH,
                    description = "GitHub user or organization name",
                    example = "octocat"
            )
            @PathVariable String owner,
            @Parameter(
                    name = "repo",
                    in = ParameterIn.PATH,
                    description = "GitHub repository name",
                    example = "Hello-World"
            )
            @PathVariable String repo
    ) {
        if (!OWNER_PATTERN.matcher(owner).matches()
                || !REPOSITORY_PATTERN.matcher(repo).matches()) {
            throw new InvalidRepositoryPathException();
        }
        return moodService.analyzeRepoMood(owner, repo);
    }
}
