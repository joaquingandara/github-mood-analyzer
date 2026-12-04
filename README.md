# GitHub Repository Mood Analyzer

Backend project built with **Java 25 and Spring Boot** that consumes the **GitHub REST API** to fetch pull request review comments from public repositories and analyze the tone of the discussions.

It focuses on backend architecture, API integration, pagination handling and basic text analysis.

## Features

- **GitHub API integration:** fetches pull request review comments from public repositories, with a 100-page analysis limit.
- **Sentiment analysis:** classifies comments and reports both per-label counts and an overall mood.
- **Bad word detection:** rule-based detector that flags potentially toxic or unprofessional language in review comments.
- **API documentation:** interactive Swagger UI and an OpenAPI JSON specification.

## Tech Stack

- Java 17
- Spring Boot
- Gradle
- GitHub REST API
- Basic NLP / text analysis
- Rule-based bad word detection

## How it works

1. The application requests repository review comments from the GitHub REST API, following pagination up to 100 pages (10,000 comments).
2. Each comment goes through the sentiment analysis and the bad word detector.
3. The API returns sentiment counts, an overall mood, and whether any comment matched the configured language list.

## Getting started

### Requirements

- JDK 25
- Internet access (the app calls the public GitHub API)
- A GitHub API token configured as `github.token` in your local application configuration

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

## API usage

Analyze the review comments for a repository:

```bash
curl http://localhost:8080/mood/octocat/Hello-World
```

Example response:

```json
{
  "repository": "octocat/Hello-World",
  "source": "pull_request_review_comments",
  "totalComments": 42,
  "overallMood": "POSITIVE",
  "sentimentBreakdown": {
    "positive": 20,
    "neutral": 12,
    "negative": 10
  },
  "potentiallyOffensiveLanguageDetected": false
}
```

Sentiment counts are per comment. Overall mood uses positive `+1`, neutral `0`, and negative `-1` scores; averages above `0.2` are positive, below `-0.2` are negative, and the rest are neutral.

Interactive docs are available at [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html); the OpenAPI specification is at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

Invalid owner or repository names return `400`; missing repositories return `404`; GitHub rate limits return `429`; repositories beyond the 100-page analysis limit return `422`; GitHub connectivity/upstream failures return `502`. Errors use Spring's Problem Details format and do not expose internal exception messages.

## Limitations

- Sentiment classification is model-based but context and sarcasm can still be misread.
- Potentially offensive language detection is lexicon-based and may produce false positives or miss context.
- Only public repositories are analyzed.
- The GitHub API enforces rate limits, which can restrict how many requests can be made in a given period.
- Repositories with more than 10,000 review comments exceed the analysis limit.

## Possible next steps

- Add a more robust context-aware language detector.
- Add a CI workflow.
- Containerize the application with Docker.