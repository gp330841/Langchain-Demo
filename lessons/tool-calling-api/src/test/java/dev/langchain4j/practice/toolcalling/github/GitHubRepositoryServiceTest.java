package dev.langchain4j.practice.toolcalling.github;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;

class GitHubRepositoryServiceTest {

    @Test
    void mapsPublicRepositoryMetadata() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.github.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://api.github.test/repos/octo/demo"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "full_name": "octo/demo",
                          "description": "Example repository",
                          "html_url": "https://github.com/octo/demo",
                          "stargazers_count": 42,
                          "forks_count": 7,
                          "language": "Java"
                        }
                        """, MediaType.APPLICATION_JSON));

        GitHubRepository repository = new GitHubRepositoryService(builder.build()).lookup("octo", "demo");

        assertThat(repository.fullName()).isEqualTo("octo/demo");
        assertThat(repository.stars()).isEqualTo(42);
        assertThat(repository.primaryLanguage()).isEqualTo("Java");
        server.verify();
    }

    @Test
    void rejectsPathInjectionBeforeMakingRequest() {
        GitHubRepositoryService service = new GitHubRepositoryService(RestClient.builder().build());

        assertThatThrownBy(() -> service.lookup("octo/other", "demo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Owner");
    }

    @Test
    void translatesNotFoundWithoutLeakingResponseBody() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.github.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://api.github.test/repos/octo/missing"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"private internal details\"}"));

        assertThatThrownBy(() -> new GitHubRepositoryService(builder.build()).lookup("octo", "missing"))
                .isInstanceOf(GitHubRepositoryService.RepositoryNotFoundException.class)
                .hasMessage("Repository was not found or is not public.");
        server.verify();
    }

    @Test
    void returnsSafeNotFoundResultForTheAgent() {
        GitHubRepositoryService service = mock(GitHubRepositoryService.class);
        when(service.lookup("octo", "missing"))
                .thenThrow(new GitHubRepositoryService.RepositoryNotFoundException());

        RepositoryLookupResult result = new GitHubRepositoryTools(service)
                .lookupPublicRepository("octo", "missing");

        assertThat(result.found()).isFalse();
        assertThat(result.message()).isEqualTo("Repository was not found or is not public.");
        assertThat(result.repository()).isNull();
    }
}
