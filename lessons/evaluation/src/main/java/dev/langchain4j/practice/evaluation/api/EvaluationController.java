package dev.langchain4j.practice.evaluation.api;

import dev.langchain4j.practice.evaluation.service.LangSmithEvaluationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private final LangSmithEvaluationService evaluationService;

    public EvaluationController(LangSmithEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/run")
    public EvaluationReport run() {
        return evaluationService.run();
    }
}
