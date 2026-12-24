package dev.langchain4j.practice.toolcalling.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuestionRequest(@NotBlank @Size(max = 2000) String question) {
}
