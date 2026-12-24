package dev.langchain4j.practice.persistentagent.api;

import dev.langchain4j.practice.persistentagent.agent.SupportAgentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final SupportAgentService supportAgentService;

    public ConversationController(SupportAgentService supportAgentService) {
        this.supportAgentService = supportAgentService;
    }

    @PostMapping("/{conversationId}/messages")
    public ChatResponse sendMessage(
            @PathVariable @Pattern(regexp = "[A-Za-z0-9_-]{1,64}") String conversationId,
            @Valid @RequestBody ChatRequest request
    ) {
        return new ChatResponse(
                conversationId,
                supportAgentService.reply(conversationId, request.message())
        );
    }
}
