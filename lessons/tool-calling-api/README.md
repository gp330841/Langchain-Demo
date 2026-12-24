# Lesson 3: Tool calling with a real API

This Spring Boot agent can retrieve current public repository metadata from GitHub. LangChain4j exposes one narrow read-only tool; the tool adapter delegates to a Spring service, which validates the two path segments and calls GitHub's REST API through `RestClient`.

## Run it

Requirements: Java 21+, Maven 3.9+, and an OpenAI API key.

```bash
export OPENAI_API_KEY="your-openai-api-key"
mvn -pl lessons/tool-calling-api spring-boot:run
```

Ask about a repository:

```bash
curl -X POST http://localhost:8082/api/assistant/questions \
  -H 'Content-Type: application/json' \
  -d '{"question":"How many stars does spring-projects/spring-boot have?"}'
```

GitHub's public API works without a token but has lower rate limits. For higher limits, set `GITHUB_API_TOKEN` to a least-privilege token in your shell; never commit it.

## Backend design and boundaries

- `QuestionController` validates the HTTP request and delegates to the AI Service, comparable to a conventional Spring controller calling an application service.
- `RepositoryAssistant` is the model-facing interface. LangChain4j creates its implementation and decides when the model should call the tool.
- `GitHubRepositoryTools` is the minimal tool adapter. It exposes only a read operation and delegates to `GitHubRepositoryService`.
- `GitHubRepositoryService` validates owner/repository segments, maps the small subset of GitHub's JSON response used by the lesson, and replaces downstream exception bodies with safe messages. It never returns arbitrary GitHub response headers or error bodies to the model.

The model still chooses tool arguments, so input validation remains necessary. This sample has no authentication or authorization; do not expose it as an unrestricted proxy. In production, add caller authorization, per-user rate limits, timeouts, audit policy, and an allowlist if repository access must be constrained.

## Configuration and tests

| Variable | Required | Default / purpose |
| --- | --- | --- |
| `OPENAI_API_KEY` | Yes | Model provider credential; never commit it. |
| `OPENAI_MODEL` | No | `gpt-4o-mini` |
| `GITHUB_API_TOKEN` | No | Optional token for higher GitHub API rate limits. |
| `SERVER_PORT` | No | `8082` |

```bash
mvn -pl lessons/tool-calling-api test
```

The unit tests use Spring's mock HTTP server and do not call GitHub or OpenAI.
