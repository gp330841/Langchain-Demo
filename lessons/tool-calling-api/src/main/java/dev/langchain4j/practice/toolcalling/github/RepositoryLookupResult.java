package dev.langchain4j.practice.toolcalling.github;

public record RepositoryLookupResult(boolean found, String message, GitHubRepository repository) {
}
