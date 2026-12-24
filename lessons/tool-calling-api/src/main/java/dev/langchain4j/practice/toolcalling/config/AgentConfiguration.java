package dev.langchain4j.practice.toolcalling.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.practice.toolcalling.agent.RepositoryAssistant;
import dev.langchain4j.practice.toolcalling.github.GitHubRepositoryTools;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfiguration {

    @Bean
    ChatModel chatModel(
            @Value("${demo.openai.api-key}") String apiKey,
            @Value("${demo.openai.model-name}") String modelName
    ) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Set OPENAI_API_KEY before starting the tool-calling-api lesson.");
        }
        return OpenAiChatModel.builder().apiKey(apiKey).modelName(modelName).build();
    }

    @Bean
    RepositoryAssistant repositoryAssistant(ChatModel chatModel, GitHubRepositoryTools repositoryTools) {
        return AiServices.builder(RepositoryAssistant.class)
                .chatModel(chatModel)
                .tools(repositoryTools)
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
                .build();
    }
}
