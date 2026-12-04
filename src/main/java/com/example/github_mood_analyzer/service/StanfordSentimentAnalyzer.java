package com.example.github_mood_analyzer.service;

import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.neural.rnn.RNNCoreAnnotations;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;
import edu.stanford.nlp.trees.Tree;
import edu.stanford.nlp.util.CoreMap;
import org.ejml.simple.SimpleMatrix;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@Component
public class StanfordSentimentAnalyzer {
    private static final int CLASS_COUNT = 5;

    private final StanfordCoreNLP pipeline;

    public StanfordSentimentAnalyzer() {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize,ssplit,parse,sentiment");
        this.pipeline = new StanfordCoreNLP(props);
    }

    public double sentimentScore(String text) {
        return analyzeWithDetails(text).score();
    }

    public MoodService.SentimentLabel analyze(String text) {
        return analyzeWithDetails(text).label();
    }

    public SentimentAnalysis analyzeWithDetails(String text) {
        if (text == null || text.isBlank()) {
            return new SentimentAnalysis(MoodService.SentimentLabel.NEUTRAL, 0, 0);
        }

        Annotation annotation = new Annotation(text);
        pipeline.annotate(annotation);
        List<CoreMap> sentences = annotation.get(CoreAnnotations.SentencesAnnotation.class);
        if (sentences == null || sentences.isEmpty()) {
            return new SentimentAnalysis(MoodService.SentimentLabel.NEUTRAL, 0, 0);
        }

        double[] averageProbabilities = new double[CLASS_COUNT];
        int sentenceCount = 0;
        for (CoreMap sentence : sentences) {
            Tree sentimentTree = sentence.get(SentimentCoreAnnotations.SentimentAnnotatedTree.class);
            if (sentimentTree == null) {
                throw new IllegalStateException("CoreNLP did not produce a sentiment tree for a sentence");
            }
            SimpleMatrix predictions = RNNCoreAnnotations.getPredictions(sentimentTree);
            if (predictions == null || predictions.getNumElements() != CLASS_COUNT) {
                throw new IllegalStateException("CoreNLP returned an invalid sentiment probability distribution");
            }

            double[] probabilities = new double[CLASS_COUNT];
            for (int i = 0; i < CLASS_COUNT; i++) {
                probabilities[i] = predictions.get(i);
            }
            double[] normalizedProbabilities = normalize(probabilities);
            for (int i = 0; i < CLASS_COUNT; i++) {
                averageProbabilities[i] += normalizedProbabilities[i];
            }
            sentenceCount++;
        }

        for (int i = 0; i < CLASS_COUNT; i++) {
            averageProbabilities[i] /= sentenceCount;
        }
        return fromProbabilities(averageProbabilities);
    }

    static SentimentAnalysis fromProbabilities(double[] probabilities) {
        double[] normalized = normalize(probabilities);
        double negative = normalized[0] + normalized[1];
        double neutral = normalized[2];
        double positive = normalized[3] + normalized[4];

        double strongestMass = Math.max(positive, Math.max(neutral, negative));
        MoodService.SentimentLabel label;
        if (positive == strongestMass && positive > neutral && positive > negative) {
            label = MoodService.SentimentLabel.POSITIVE;
        } else if (negative == strongestMass && negative > neutral && negative > positive) {
            label = MoodService.SentimentLabel.NEGATIVE;
        } else {
            label = MoodService.SentimentLabel.NEUTRAL;
        }

        return new SentimentAnalysis(label, positive - negative, strongestMass);
    }

    private static double[] normalize(double[] probabilities) {
        if (probabilities == null || probabilities.length != CLASS_COUNT) {
            throw new IllegalArgumentException("Expected five CoreNLP sentiment probabilities");
        }
        double total = 0;
        for (double probability : probabilities) {
            if (!Double.isFinite(probability) || probability < 0) {
                throw new IllegalArgumentException("Sentiment probabilities must be finite and non-negative");
            }
            total += probability;
        }
        if (total <= 0) {
            throw new IllegalArgumentException("At least one sentiment probability must be positive");
        }
        double probabilityTotal = total;
        return Arrays.stream(probabilities).map(probability -> probability / probabilityTotal).toArray();
    }

    public record SentimentAnalysis(
            MoodService.SentimentLabel label,
            double score,
            double strength
    ) {
    }
}
