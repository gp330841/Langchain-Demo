package dev.langchain4j.practice.persistentagent.agent;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

@Service
public class SupportTicketService {

    private final Map<String, String> demoTickets = Map.of(
            "DEMO-1001", "Status: in progress. Summary: user cannot reset a password.",
            "DEMO-1002", "Status: waiting for customer. Summary: invoice download is unavailable."
    );

    public String lookup(String ticketId) {
        String normalizedId = ticketId.trim().toUpperCase(Locale.ROOT);
        String ticket = demoTickets.get(normalizedId);
        return ticket == null
                ? "No demo ticket found with ID " + normalizedId + "."
                : normalizedId + ": " + ticket;
    }
}
