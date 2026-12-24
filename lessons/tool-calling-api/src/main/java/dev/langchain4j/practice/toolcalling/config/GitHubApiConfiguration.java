package dev.langchain4j.practice.toolcalling.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class GitHubApiConfiguration {

    @Bean
    RestClient gitHubRestClient(
            RestClient.Builder builder,
            @Value("${demo.github.api-token:}") String apiToken
    ) {
        RestClient.Builder configured = builder
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader(HttpHeaders.USER_AGENT, "langchain-java-practice");
        if (!apiToken.isBlank()) {
            configured.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken);
        }
        return configured.build();
    }
}
