package dev.langchain4j.practice.evaluation.api;

public record EvaluationReport(String experimentName, String experimentId, int evaluatedExamples) {
}
