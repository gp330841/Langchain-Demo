package dev.langchain4j.practice.toolcalling.api;

import dev.langchain4j.practice.toolcalling.agent.RepositoryAssistant;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class QuestionController {

    private final RepositoryAssistant assistant;

    public QuestionController(RepositoryAssistant assistant) {
        this.assistant = assistant;
    }

    @PostMapping("/questions")
    public String answer(@Valid @RequestBody QuestionRequest request) {
        return assistant.answer(request.question());
    }
}
