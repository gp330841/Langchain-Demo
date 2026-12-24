# LangChain practice for Java developers

A Maven multi-module learning project for building practical LLM features with Java and Spring Boot. Each lesson is a runnable backend service, with the design explained in familiar Spring terms: controllers, services, persistence, configuration, and tests.

## Lessons

Each lesson is a separate Spring Boot application with its own README, configuration, and tests:

1. [Persistent agents with LangSmith](lessons/persistent-agent/README.md) — SQLite-backed conversation memory and OpenTelemetry trace export.
2. [RAG and document retrieval](lessons/rag-retrieval/README.md) — load, split, embed, retrieve, and cite support-policy documents.
3. [Tool calling with a real API](lessons/tool-calling-api/README.md) — safely expose a read-only GitHub repository lookup to an agent.
4. [Evaluation with LangSmith](lessons/evaluation/README.md) — score predictions against a dataset and upload experiment results.

## Quick start

Requirements: Java 21+ and Maven 3.9+.

Choose a lesson and follow its README for provider-specific configuration. For example, start the persistent-agent lesson:

```bash
export OPENAI_API_KEY="your-openai-api-key"
mvn -pl lessons/persistent-agent spring-boot:run
```

Send a message:

```bash
curl -X POST http://localhost:8080/api/conversations/demo-1/messages \
  -H 'Content-Type: application/json' \
  -d '{"message":"Can you check ticket DEMO-1001?"}'
```

The `demo-1` conversation is the memory key. Send a follow-up using the same key; use a different key for another conversation. The database is created at `lessons/persistent-agent/persistent-agent.db`.

Run all lesson tests from the repository root:

```bash
mvn test
```

Each lesson may call external model or tracing APIs when you run it. Tests are designed to run locally without API credentials; see each lesson's README for required environment variables and limitations.
