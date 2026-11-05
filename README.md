# GitHub Repository Mood Analyzer

Backend project built with **Java 17 and Spring Boot** that consumes the **GitHub REST API** to fetch pull request review comments from public repositories and analyze the tone of the discussions.

It focuses on backend architecture, API integration, pagination handling and basic text analysis.

## Features

- **GitHub API integration:** fetches pull request review comments from public repositories, handling API pagination.
- **Sentiment analysis:** basic NLP-based analysis to infer the overall mood of a pull request discussion.
- **Bad word detection:** rule-based detector that flags potentially toxic or unprofessional language in review comments.

## Tech Stack

- Java 17
- Spring Boot
- Gradle
- GitHub REST API
- Basic NLP / text analysis
- Rule-based bad word detection

## How it works

1. The application requests the review comments of a pull request from the GitHub REST API, following pagination until all comments are retrieved.
2. Each comment goes through the sentiment analysis and the bad word detector.
3. The results are aggregated to describe the overall mood of the discussion and to flag problematic comments.

## Getting started

### Requirements

- JDK 17
- Internet access (the app calls the public GitHub API)

### Build and run

```bash
git clone https://github.com/joaquingandara/github-mood-analyzer.git
cd github-mood-analyzer

./gradlew build
./gradlew bootRun
```

### Run the tests

```bash
./gradlew test
```

## Usage


## Limitations

- The sentiment analysis is basic and rule-based; it is not a machine learning model, so sarcasm and context are not detected.
- Only public repositories are analyzed.
- The GitHub API enforces rate limits, which can restrict how many requests can be made in a given period.

## Possible next steps

- Add a more robust NLP model for sentiment analysis.
- Add automated tests and a CI workflow.
- Containerize the application with Docker.