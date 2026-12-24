package dev.langchain4j.practice.toolcalling.github;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.regex.Pattern;

@Service
public class GitHubRepositoryService {

    private static final Logger logger = LoggerFactory.getLogger(GitHubRepositoryService.class);
    private static final Pattern OWNER_PATTERN = Pattern.compile("[A-Za-z0-9](?:[A-Za-z0-9-]{0,37}[A-Za-z0-9])?");
    private static final Pattern REPOSITORY_PATTERN = Pattern.compile("[A-Za-z0-9_.-]{1,100}");

    private final RestClient restClient;

    public GitHubRepositoryService(RestClient gitHubRestClient) {
        this.restClient = gitHubRestClient;
    }

    public GitHubRepository lookup(String owner, String repository) {
        validate(owner, repository);
        try {
            GitHubRepositoryPayload payload = restClient.get()
                    .uri("/repos/{owner}/{repository}", owner, repository)
                    .retrieve()
                    .body(GitHubRepositoryPayload.class);
            if (payload == null) {
                throw new IllegalStateException("GitHub returned an empty repository response.");
            }
            return payload.toRepository();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new RepositoryNotFoundException();
            }
            logger.warn("GitHub repository lookup failed with HTTP status {}", exception.getStatusCode().value());
            throw new IllegalStateException("GitHub repository lookup is temporarily unavailable.");
        } catch (RestClientException exception) {
            logger.warn("GitHub repository lookup failed: {}", exception.getClass().getSimpleName());
            throw new IllegalStateException("GitHub repository lookup is temporarily unavailable.");
        }
    }

    private static void validate(String owner, String repository) {
        if (owner == null || !OWNER_PATTERN.matcher(owner).matches()) {
            throw new IllegalArgumentException("Owner must be a valid GitHub username or organization.");
        }
        if (repository == null || !REPOSITORY_PATTERN.matcher(repository).matches()
                || repository.equals(".") || repository.equals("..")) {
            throw new IllegalArgumentException("Repository must be a valid GitHub repository name.");
        }
    }

    public static final class RepositoryNotFoundException extends RuntimeException {
        public RepositoryNotFoundException() {
            super("Repository was not found or is not public.");
        }
    }
}
