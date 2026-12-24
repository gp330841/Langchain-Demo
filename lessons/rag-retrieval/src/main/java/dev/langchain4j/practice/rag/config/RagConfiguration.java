package dev.langchain4j.practice.rag.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.practice.rag.agent.PolicyAssistant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Configuration
public class RagConfiguration {

    @Bean
    ChatModel chatModel(
            @Value("${demo.openai.api-key}") String apiKey,
            @Value("${demo.openai.chat-model}") String modelName
    ) {
        requireApiKey(apiKey);
        return OpenAiChatModel.builder().apiKey(apiKey).modelName(modelName).build();
    }

    @Bean
    EmbeddingModel embeddingModel(
            @Value("${demo.openai.api-key}") String apiKey,
            @Value("${demo.openai.embedding-model}") String modelName
    ) {
        requireApiKey(apiKey);
        return OpenAiEmbeddingModel.builder().apiKey(apiKey).modelName(modelName).build();
    }

    @Bean
    EmbeddingStore<TextSegment> embeddingStore(
            EmbeddingModel embeddingModel,
            ResourcePatternResolver resourceResolver
    ) throws IOException {
        List<Document> documents = loadDocuments(resourceResolver);
        if (documents.isEmpty()) {
            throw new IllegalStateException("No policy documents found under classpath:knowledge/.");
        }
        InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(450, 60))
                .embeddingModel(embeddingModel)
                .embeddingStore(store)
                .build();
        ingestor.ingest(documents, store);
        return store;
    }

    @Bean
    ContentRetriever contentRetriever(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModel
    ) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(4)
                .minScore(0.55)
                .build();
    }

    @Bean
    PolicyAssistant policyAssistant(ChatModel chatModel, ContentRetriever contentRetriever) {
        return AiServices.builder(PolicyAssistant.class)
                .chatModel(chatModel)
                .contentRetriever(contentRetriever)
                .build();
    }

    private static List<Document> loadDocuments(ResourcePatternResolver resourceResolver) throws IOException {
        Resource[] resources = resourceResolver.getResources("classpath:knowledge/*.md");
        return Arrays.stream(resources)
                .sorted(Comparator.comparing(resource -> resource.getFilename() == null ? "" : resource.getFilename()))
                .map(resource -> {
                    try (var input = resource.getInputStream()) {
                        String source = resource.getFilename() == null ? "unknown" : resource.getFilename();
                        return Document.from(
                                new String(input.readAllBytes(), StandardCharsets.UTF_8),
                                Metadata.from(Map.of("source", source))
                        );
                    } catch (IOException exception) {
                        throw new IllegalStateException("Failed to load policy document " + resource.getFilename(), exception);
                    }
                })
                .toList();
    }

    private static void requireApiKey(String apiKey) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Set OPENAI_API_KEY before starting the rag-retrieval lesson.");
        }
    }
}
