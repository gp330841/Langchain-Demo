package dev.langchain4j.practice.persistentagent.agent;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class SupportTicketTools {

    private final SupportTicketService supportTicketService;

    public SupportTicketTools(SupportTicketService supportTicketService) {
        this.supportTicketService = supportTicketService;
    }

    @Tool("Look up the current status and summary of a support ticket by its ticket ID")
    public String lookupTicket(String ticketId) {
        return supportTicketService.lookup(ticketId);
    }
}
