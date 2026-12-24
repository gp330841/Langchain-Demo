# LangChain practice for Java developers

A Maven multi-module learning project for building practical LLM features with Java and Spring Boot. Each lesson is a runnable backend service, with the design explained in familiar Spring terms: controllers, services, persistence, configuration, and tests.

## First lesson: How to Build Persistent Agents with LangSmith

The first module is [`lessons/persistent-agent`](lessons/persistent-agent/README.md). It builds a support assistant whose conversation memory is stored in SQLite, survives application restarts, and can be traced to LangSmith using its OpenTelemetry OTLP endpoint.

### Quick start

Requirements: Java 21+ and Maven 3.9+.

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

Run all module tests:

```bash
mvn test
```

### Lesson progression

The Maven parent is intentionally ready for additional independent lessons. The first lesson covers persistent conversation memory and tracing; add a new module under `lessons/` when its use case and learning goals are defined.
