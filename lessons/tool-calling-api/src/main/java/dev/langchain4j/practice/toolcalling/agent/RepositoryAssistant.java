package dev.langchain4j.practice.toolcalling.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

@SystemMessage("""
        You are a software project assistant.
        When asked for current public GitHub repository details, call the repository lookup tool.
        Do not guess repository facts. If the repository is private or missing, explain that it could
        not be found among public repositories. The tool is read-only.
        """)
public interface RepositoryAssistant {

    String answer(@UserMessage String question);
}
