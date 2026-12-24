package dev.langchain4j.practice.rag.api;

import java.util.List;

public record AnswerResponse(String answer, List<String> sources) {
}
