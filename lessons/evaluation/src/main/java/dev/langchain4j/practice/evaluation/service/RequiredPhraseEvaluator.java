package dev.langchain4j.practice.evaluation.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.langchain.smith.core.JsonValue;
import com.langchain.smith.evaluation.EvaluationOutput;
import com.langchain.smith.evaluation.EvaluationResult;
import com.langchain.smith.evaluation.RunEvaluator;
import com.langchain.smith.models.examples.Example;
import com.langchain.smith.models.runs.RunIngest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class RequiredPhraseEvaluator implements RunEvaluator {

    private final ObjectMapper objectMapper;

    public RequiredPhraseEvaluator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public EvaluationOutput evaluateRun(RunIngest run, Example example, String evaluatorRunId) {
        String answer = readString(run.outputs()
                .map(RunIngest.Outputs::_additionalProperties)
                .orElse(Map.of())
                .get("answer"));
        String requiredPhrase = example == null ? "" : readString(example.outputs()
                .map(Example.Outputs::_additionalProperties)
                .orElse(Map.of())
                .get("required_phrase"));

        boolean matched = !requiredPhrase.isBlank()
                && answer.toLowerCase(Locale.ROOT).contains(requiredPhrase.toLowerCase(Locale.ROOT));
        return new EvaluationResult(
                "required_phrase_match",
                matched ? 1.0 : 0.0,
                matched,
                null,
                matched ? "The answer includes the required phrase." : "The answer is missing the required phrase.",
                null,
                Map.of(),
                null,
                evaluatorRunId,
                run.id().orElse(null),
                null
        );
    }

    @Override
    public List<String> getFeedbackKeys() {
        return List.of("required_phrase_match");
    }

    private String readString(JsonValue value) {
        if (value == null) {
            return "";
        }
        JsonNode node = objectMapper.valueToTree(value);
        return node.isTextual() ? node.asText() : node.toString();
    }
}
