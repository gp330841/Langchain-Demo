package dev.langchain4j.practice.toolcalling.github;

public record GitHubRepository(
        String fullName,
        String description,
        String htmlUrl,
        int stars,
        int forks,
        String primaryLanguage
) {
}
