package com.example.github_mood_analyzer.service;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BadWordDetectorTest {

    private final BadWordDetector detector = createDetector();

    @Test
    void matchesConfiguredTermsAsWholeWords() {
        assertTrue(detector.containsBadWords("This hack is not helpful."));
        assertFalse(detector.containsBadWords("The hackathon starts tomorrow."));
    }

    @Test
    void matchesConfiguredPhrasesAcrossPunctuationAndWhitespace() {
        assertTrue(detector.containsBadWords("This is wrong; please fix it."));
        assertTrue(detector.containsBadWords("This   is\nwrong."));
    }

    @Test
    void matchesUnicodeTextWithoutTreatingAccentedLettersAsBoundaries() {
        assertFalse(detector.containsBadWords("Una palabra con éshit."));
        assertTrue(detector.containsBadWords("ｓｈｉｔ"));
    }

    @Test
    void handlesEmptyAndNullComments() {
        assertFalse(detector.containsBadWords(null));
        assertFalse(detector.containsBadWords("  "));
    }

    private static BadWordDetector createDetector() {
        try {
            return new BadWordDetector(new ObjectMapper());
        } catch (IOException ex) {
            throw new IllegalStateException("Could not load test bad-word configuration", ex);
        }
    }
}
