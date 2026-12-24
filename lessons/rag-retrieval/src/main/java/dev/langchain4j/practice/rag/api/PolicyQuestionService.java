package dev.langchain4j.practice.rag.api;

import dev.langchain4j.practice.rag.agent.PolicyAssistant;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.service.Result;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PolicyQuestionService {

    private final PolicyAssistant assistant;

    public PolicyQuestionService(PolicyAssistant assistant) {
        this.assistant = assistant;
    }

    public AnswerResponse answer(String question) {
        Result<String> result = assistant.answer(question);
        List<String> sources = result.sources().stream()
                .map(Content::textSegment)
                .map(segment -> segment.metadata().getString("source"))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return new AnswerResponse(result.content(), sources);
    }
}
