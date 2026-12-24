package dev.langchain4j.practice.toolcalling.github;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class GitHubRepositoryTools {

    private final GitHubRepositoryService repositoryService;

    public GitHubRepositoryTools(GitHubRepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @Tool("Look up metadata for a public GitHub repository using its owner and repository name.")
    public RepositoryLookupResult lookupPublicRepository(
            @P("GitHub username or organization that owns the repository") String owner,
            @P("Repository name without an owner prefix") String repository
    ) {
        try {
            return new RepositoryLookupResult(
                    true,
                    "Repository found.",
                    repositoryService.lookup(owner, repository)
            );
        } catch (GitHubRepositoryService.RepositoryNotFoundException exception) {
            return new RepositoryLookupResult(false, exception.getMessage(), null);
        }
    }
}
