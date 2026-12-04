package com.example.github_mood_analyzer.controller;

import com.example.github_mood_analyzer.dto.MoodResponse;
import com.example.github_mood_analyzer.exception.InvalidRepositoryPathException;
import com.example.github_mood_analyzer.service.MoodService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MoodControllerTest {

    @Test
    void acceptsValidGitHubOwnerAndRepositoryNames() {
        MoodService moodService = mock(MoodService.class);
        MoodResponse response = mock(MoodResponse.class);
        when(moodService.analyzeRepoMood("octo-cat", "hello_world.v2"))
                .thenReturn(response);
        MoodController controller = new MoodController(moodService);

        assertSame(response, controller.mood("octo-cat", "hello_world.v2"));
        verify(moodService).analyzeRepoMood("octo-cat", "hello_world.v2");
    }

    @Test
    void rejectsInvalidOwnerOrRepositoryNamesBeforeCallingService() {
        MoodService moodService = mock(MoodService.class);
        MoodController controller = new MoodController(moodService);

        assertThrows(InvalidRepositoryPathException.class, () -> controller.mood("-octocat", "repo"));
        assertThrows(InvalidRepositoryPathException.class, () -> controller.mood("octocat", "../repo"));
        assertThrows(InvalidRepositoryPathException.class, () -> controller.mood("octocat", "x".repeat(101)));
        verifyNoInteractions(moodService);
    }
}
