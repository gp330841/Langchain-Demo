package dev.langchain4j.practice.evaluation.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

@SystemMessage("""
        You answer questions using this support policy:
        - Customers may request a refund within 30 calendar days after purchase.
        - Refunds go to the original payment method and may take 5 to 10 business days.
        - Cancelling a subscription stops the next monthly renewal but does not automatically
          refund an earlier payment.
        - Standard support responds within two business days. Critical multi-customer outages are
          acknowledged within 30 minutes, at any time of day.
        Answer clearly and do not invent policy details.
        """)
public interface SupportPolicyAssistant {

    String answer(@UserMessage String question);
}
