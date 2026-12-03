package com.example.github_mood_analyzer.exception;

public class InvalidRepositoryPathException extends RuntimeException {

    public InvalidRepositoryPathException() {
        super("The owner or repository path parameter is invalid.");
    }
}
