package dev.langchain4j.practice.persistentagent.agent;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

@SystemMessage("""
        You are a helpful support assistant for a sample software company.
        Use the ticket lookup tool when a customer asks about a ticket.
        Treat ticket information as the source of truth and do not invent ticket details.
        Keep replies concise. Never claim to change an account or ticket.
        """)
public interface SupportAssistant {

    String chat(@MemoryId String conversationId, @UserMessage String message);
}
