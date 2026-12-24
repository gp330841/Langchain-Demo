package dev.langchain4j.practice.persistentagent.config;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import dev.langchain4j.practice.persistentagent.agent.SupportAssistant;
import dev.langchain4j.practice.persistentagent.agent.SupportTicketTools;
import dev.langchain4j.practice.persistentagent.memory.SqliteChatMemoryStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class AgentConfiguration {

    @Bean
    ChatMemoryStore chatMemoryStore(JdbcTemplate jdbcTemplate) {
        return new SqliteChatMemoryStore(jdbcTemplate);
    }

    @Bean
    ChatMemoryProvider chatMemoryProvider(ChatMemoryStore chatMemoryStore) {
        return conversationId -> MessageWindowChatMemory.builder()
                .id(conversationId)
                .maxMessages(20)
                .chatMemoryStore(chatMemoryStore)
                .build();
    }

    @Bean
    ChatModel chatModel(
            @Value("${demo.openai.api-key}") String apiKey,
            @Value("${demo.openai.model-name}") String modelName
    ) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Set OPENAI_API_KEY before starting the persistent-agent lesson.");
        }
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();
    }

    @Bean
    SupportAssistant supportAssistant(
            ChatModel chatModel,
            ChatMemoryProvider chatMemoryProvider,
            SupportTicketTools supportTicketTools
    ) {
        return AiServices.builder(SupportAssistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(chatMemoryProvider)
                .tools(supportTicketTools)
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.failInvocation())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
                .build();
    }
}
