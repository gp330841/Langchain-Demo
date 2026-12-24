package dev.langchain4j.practice.rag.api;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.practice.rag.agent.PolicyAssistant;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.service.Result;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PolicyQuestionServiceTest {

    @Test
    void returnsAnswerAndDistinctSourceDocuments() {
        PolicyAssistant assistant = mock(PolicyAssistant.class);
        @SuppressWarnings("unchecked")
        Result<String> result = mock(Result.class);
        when(result.content()).thenReturn("Refund requests are accepted within 30 days.");
        when(result.sources()).thenReturn(List.of(
                Content.from(TextSegment.from("First chunk", Metadata.from(Map.of("source", "refunds.md")))),
                Content.from(TextSegment.from("Second chunk", Metadata.from(Map.of("source", "refunds.md"))))
        ));
        when(assistant.answer("What is the refund window?")).thenReturn(result);

        AnswerResponse response = new PolicyQuestionService(assistant).answer("What is the refund window?");

        assertThat(response.answer()).contains("30 days");
        assertThat(response.sources()).containsExactly("refunds.md");
        verify(assistant).answer("What is the refund window?");
    }
}
