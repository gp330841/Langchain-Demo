package dev.langchain4j.practice.evaluation.service;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LangSmithEvaluationServiceTest {

    @Test
    void requiresDatasetExamplesToContainAQuestion() {
        assertThatThrownBy(() -> LangSmithEvaluationService.requireQuestion(Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nonblank `question`");
        assertThatThrownBy(() -> LangSmithEvaluationService.requireQuestion(Map.of("question", "  ")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void preservesTheDatasetQuestion() {
        assertThat(LangSmithEvaluationService.requireQuestion(Map.of("question", "How long for refunds?")))
                .isEqualTo("How long for refunds?");
    }
}
