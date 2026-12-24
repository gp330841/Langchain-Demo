package dev.langchain4j.practice.toolcalling.github;

import com.fasterxml.jackson.annotation.JsonProperty;

record GitHubRepositoryPayload(
        @JsonProperty("full_name") String fullName,
        String description,
        @JsonProperty("html_url") String htmlUrl,
        @JsonProperty("stargazers_count") int stars,
        @JsonProperty("forks_count") int forks,
        String language
) {

    GitHubRepository toRepository() {
        return new GitHubRepository(fullName, description, htmlUrl, stars, forks, language);
    }
}
