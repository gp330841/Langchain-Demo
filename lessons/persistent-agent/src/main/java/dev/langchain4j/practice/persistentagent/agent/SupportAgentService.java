package dev.langchain4j.practice.persistentagent.agent;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import org.springframework.stereotype.Service;

@Service
public class SupportAgentService {

    private final SupportAssistant supportAssistant;
    private final Tracer tracer;

    public SupportAgentService(SupportAssistant supportAssistant, Tracer tracer) {
        this.supportAssistant = supportAssistant;
        this.tracer = tracer;
    }

    public String reply(String conversationId, String message) {
        Span span = tracer.spanBuilder("support-agent-turn")
                .setAttribute("langsmith.trace.name", "support-agent-turn")
                .setAttribute("langsmith.span.kind", "chain")
                .setAttribute("agent.lesson", "persistent-agent")
                .setAttribute("input.character_count", message.length())
                .startSpan();

        try (Scope ignored = span.makeCurrent()) {
            return supportAssistant.chat(conversationId, message);
        } catch (RuntimeException exception) {
            span.setAttribute("error.type", exception.getClass().getSimpleName());
            span.setStatus(StatusCode.ERROR);
            throw exception;
        } finally {
            span.end();
        }
    }
}
