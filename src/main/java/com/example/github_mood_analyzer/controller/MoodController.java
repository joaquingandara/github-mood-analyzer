package com.example.github_mood_analyzer.controller;

import com.example.github_mood_analyzer.dto.MoodResponse;
import com.example.github_mood_analyzer.exception.InvalidRepositoryPathException;
import com.example.github_mood_analyzer.service.MoodService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.regex.Pattern;

@RestController
@RequestMapping("/mood")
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
    public MoodResponse mood(
            @PathVariable String owner,
            @PathVariable String repo
    ) {
        if (!OWNER_PATTERN.matcher(owner).matches()
                || !REPOSITORY_PATTERN.matcher(repo).matches()) {
            throw new InvalidRepositoryPathException();
        }
        return moodService.analyzeRepoMood(owner, repo);
    }
}
