package com.example.github_mood_analyzer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StanfordSentimentAnalyzerTest {
    private StanfordSentimentAnalyzer analyzer;

    @BeforeAll
    void setUp() {
        analyzer = new StanfordSentimentAnalyzer();
    }


    @Test
    void mapsFiveClassProbabilitiesToPositiveSentimentAndContinuousScore() {
        StanfordSentimentAnalyzer.SentimentAnalysis analysis =
                StanfordSentimentAnalyzer.fromProbabilities(
                        new double[]{0.1, 0.2, 0.1, 0.4, 0.2}
                );

        assertEquals(MoodService.SentimentLabel.POSITIVE, analysis.label());
        assertEquals(0.3, analysis.score(), 1e-9);
        assertEquals(0.6, analysis.strength(), 1e-9);
    }

    @Test
    void mapsNeutralAndNegativeProbabilityMassesCorrectly() {
        StanfordSentimentAnalyzer.SentimentAnalysis neutral =
                StanfordSentimentAnalyzer.fromProbabilities(
                        new double[]{0.1, 0.1, 0.6, 0.1, 0.1}
                );
        StanfordSentimentAnalyzer.SentimentAnalysis negative =
                StanfordSentimentAnalyzer.fromProbabilities(
                        new double[]{0.5, 0.2, 0.1, 0.1, 0.1}
                );

        assertEquals(MoodService.SentimentLabel.NEUTRAL, neutral.label());
        assertEquals(0, neutral.score(), 1e-9);
        assertEquals(MoodService.SentimentLabel.NEGATIVE, negative.label());
        assertEquals(-0.5, negative.score(), 1e-9);
    }

    @Test
    void normalizesProbabilityMassAndBreaksTiesAsNeutral() {
        StanfordSentimentAnalyzer.SentimentAnalysis analysis =
                StanfordSentimentAnalyzer.fromProbabilities(
                        new double[]{1, 0, 0, 1, 0}
                );

        assertEquals(MoodService.SentimentLabel.NEUTRAL, analysis.label());
        assertEquals(0, analysis.score(), 1e-9);
    }

    @Test
    void rejectsMalformedProbabilityDistributions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StanfordSentimentAnalyzer.fromProbabilities(new double[]{0.5, 0.5})
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> StanfordSentimentAnalyzer.fromProbabilities(new double[]{0, 0, 0, 0, 0})
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> StanfordSentimentAnalyzer.fromProbabilities(new double[]{0, 0, -1, 0, 1})
        );
    }

    @Test
    void analyzesReviewTextUsingTheLoadedCoreNlpModel() {
        StanfordSentimentAnalyzer.SentimentAnalysis positive =
                analyzer.analyzeWithDetails("This is an excellent solution. Thank you for the thoughtful fix!");
        StanfordSentimentAnalyzer.SentimentAnalysis negative =
                analyzer.analyzeWithDetails("This is a terrible and broken solution.");
        StanfordSentimentAnalyzer.SentimentAnalysis empty =
                analyzer.analyzeWithDetails("  ");

        assertEquals(MoodService.SentimentLabel.POSITIVE, positive.label());
        assertEquals(MoodService.SentimentLabel.NEGATIVE, negative.label());
        assertEquals(MoodService.SentimentLabel.NEUTRAL, empty.label());
        assertEquals(0, empty.score(), 1e-9);
    }
}
