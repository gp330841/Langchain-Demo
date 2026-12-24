package dev.langchain4j.practice.persistentagent.agent;

import io.opentelemetry.api.OpenTelemetry;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class SupportAgentServiceTest {

    @Test
    void forwardsTheConversationAndMessageToTheAssistant() {
        AtomicReference<String> receivedConversationId = new AtomicReference<>();
        AtomicReference<String> receivedMessage = new AtomicReference<>();
        SupportAssistant assistant = (conversationId, message) -> {
            receivedConversationId.set(conversationId);
            receivedMessage.set(message);
            return "The ticket is in progress.";
        };
        SupportAgentService service = new SupportAgentService(
                assistant,
                OpenTelemetry.noop().getTracer("test")
        );

        String reply = service.reply("conversation-42", "Check ticket DEMO-1001");

        assertThat(reply).isEqualTo("The ticket is in progress.");
        assertThat(receivedConversationId).hasValue("conversation-42");
        assertThat(receivedMessage).hasValue("Check ticket DEMO-1001");
    }
}
