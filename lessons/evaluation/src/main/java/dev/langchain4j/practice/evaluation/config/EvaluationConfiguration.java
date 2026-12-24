package dev.langchain4j.practice.evaluation.config;

import com.langchain.smith.client.LangsmithClient;
import com.langchain.smith.client.okhttp.LangsmithOkHttpClient;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.practice.evaluation.agent.SupportPolicyAssistant;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvaluationConfiguration {

    @Bean
    ChatModel chatModel(
            @Value("${demo.openai.api-key}") String apiKey,
            @Value("${demo.openai.model-name}") String modelName
    ) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Set OPENAI_API_KEY before starting the evaluation lesson.");
        }
        return OpenAiChatModel.builder().apiKey(apiKey).modelName(modelName).build();
    }

    @Bean
    SupportPolicyAssistant supportPolicyAssistant(ChatModel chatModel) {
        return AiServices.builder(SupportPolicyAssistant.class)
                .chatModel(chatModel)
                .build();
    }

    @Bean
    LangsmithClient langsmithClient() {
        return LangsmithOkHttpClient.fromEnv();
    }
}
