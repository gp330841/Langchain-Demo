package dev.langchain4j.practice.evaluation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langchain.smith.core.JsonValue;
import com.langchain.smith.evaluation.EvaluationResult;
import com.langchain.smith.models.examples.Example;
import com.langchain.smith.models.runs.RunIngest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RequiredPhraseEvaluatorTest {

    private final RequiredPhraseEvaluator evaluator = new RequiredPhraseEvaluator(new ObjectMapper());

    @Test
    void scoresRequiredPhraseMatch() {
        EvaluationResult result = evaluate("You have 30 calendar days to request a refund.", "30 calendar days");

        assertThat(result.getKey()).isEqualTo("required_phrase_match");
        assertThat(result.getScore()).isEqualTo(1.0);
        assertThat(result.getValue()).isEqualTo(true);
    }

    @Test
    void scoresMissingRequiredPhraseAsFailure() {
        EvaluationResult result = evaluate("Refunds are sometimes possible.", "30 calendar days");

        assertThat(result.getScore()).isEqualTo(0.0);
        assertThat(result.getComment()).contains("missing");
    }

    private EvaluationResult evaluate(String answer, String requiredPhrase) {
        RunIngest.Outputs runOutputs = RunIngest.Outputs.builder()
                .putAdditionalProperty("answer", JsonValue.from(answer))
                .build();
        RunIngest run = RunIngest.builder()
                .id("run-1")
                .outputs(runOutputs)
                .build();
        Example.Outputs referenceOutputs = Example.Outputs.builder()
                .putAdditionalProperty("required_phrase", JsonValue.from(requiredPhrase))
                .build();
        Example example = Example.builder()
                .id("example-1")
                .datasetId("dataset-1")
                .name("test example")
                .inputs(Example.Inputs.builder()
                        .putAdditionalProperty("question", JsonValue.from("question"))
                        .build())
                .outputs(referenceOutputs)
                .build();

        return (EvaluationResult) evaluator.evaluateRun(run, example, "evaluator-run-1");
    }
}
