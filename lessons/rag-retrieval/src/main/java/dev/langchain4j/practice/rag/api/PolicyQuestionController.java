package dev.langchain4j.practice.rag.api;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/policy")
public class PolicyQuestionController {

    private final PolicyQuestionService questionService;

    public PolicyQuestionController(PolicyQuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/questions")
    public AnswerResponse answer(@Valid @RequestBody QuestionRequest request) {
        return questionService.answer(request.question());
    }
}
