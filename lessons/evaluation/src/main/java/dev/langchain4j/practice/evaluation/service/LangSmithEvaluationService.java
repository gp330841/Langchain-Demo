package dev.langchain4j.practice.evaluation.service;

import com.langchain.smith.client.LangsmithClient;
import com.langchain.smith.evaluation.EvaluateParams;
import com.langchain.smith.evaluation.Evaluation;
import com.langchain.smith.evaluation.ExperimentResults;
import dev.langchain4j.practice.evaluation.agent.SupportPolicyAssistant;
import dev.langchain4j.practice.evaluation.api.EvaluationReport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Function;

@Service
public class LangSmithEvaluationService {

    private final LangsmithClient client;
    private final SupportPolicyAssistant assistant;
    private final RequiredPhraseEvaluator evaluator;
    private final String datasetName;
    private final String apiKey;

    public LangSmithEvaluationService(
            LangsmithClient client,
            SupportPolicyAssistant assistant,
            RequiredPhraseEvaluator evaluator,
            @Value("${demo.langsmith.dataset}") String datasetName,
            @Value("${demo.langsmith.api-key}") String apiKey
    ) {
        this.client = client;
        this.assistant = assistant;
        this.evaluator = evaluator;
        this.datasetName = datasetName;
        this.apiKey = apiKey;
    }

    public EvaluationReport run() {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Set LANGSMITH_API_KEY before running an uploaded evaluation.");
        }
        if (datasetName.isBlank()) {
            throw new IllegalStateException("Set LANGSMITH_DATASET to an existing LangSmith dataset name.");
        }

        EvaluateParams params = EvaluateParams.builder()
                .data(datasetName)
                .addEvaluator(evaluator)
                .experimentPrefix("support-policy")
                .description("Java support-policy assistant evaluated against required phrases")
                .uploadResults(true)
                .build();

        Function<Map<String, Object>, Object> target = inputs -> {
            String question = requireQuestion(inputs);
            return Map.of("answer", assistant.answer(question));
        };
        ExperimentResults results = Evaluation.evaluate(client, target, params);
        return new EvaluationReport(
                results.getExperimentName(),
                results.getExperimentId(),
                results.getRows().size()
        );
    }

    static String requireQuestion(Map<String, Object> inputs) {
        Object value = inputs.get("question");
        if (value instanceof String question && !question.isBlank()) {
            return question;
        }
        throw new IllegalArgumentException("Each LangSmith dataset example must have a nonblank `question` input.");
    }
}
