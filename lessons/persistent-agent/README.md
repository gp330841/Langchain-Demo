# Lesson 1: How to Build Persistent Agents with LangSmith

Build a support assistant that can look up sample ticket status, remembers a conversation between HTTP requests, and sends OpenTelemetry traces to LangSmith. The example uses Spring Boot and LangChain4j APIs rather than a Python-oriented LangChain port.

## Run it

Requirements: Java 21+, Maven 3.9+, and an OpenAI API key.

```bash
export OPENAI_API_KEY="your-openai-api-key"
mvn spring-boot:run
```

Run that command from `lessons/persistent-agent`, or from the repository root use:

```bash
mvn -pl lessons/persistent-agent spring-boot:run
```

Send a message:

```bash
curl -X POST http://localhost:8080/api/conversations/demo-1/messages \
  -H 'Content-Type: application/json' \
  -d '{"message":"What is the status of ticket DEMO-1001?"}'
```

Use the same conversation ID for a follow-up and the agent can use its saved memory:

```bash
curl -X POST http://localhost:8080/api/conversations/demo-1/messages \
  -H 'Content-Type: application/json' \
  -d '{"message":"What should I do next?"}'
```

The read-only ticket tool has two sample records: `DEMO-1001` and `DEMO-1002`. The SQLite database file is `persistent-agent.db` in the process working directory. Set `CHAT_MEMORY_JDBC_URL` to use a different JDBC URL.

## Optional LangSmith tracing

LangChain4j has no dedicated first-party LangSmith tracing adapter in this example. Instead, the lesson creates OpenTelemetry spans around each agent turn and exports them through LangSmith's documented OTLP HTTP endpoint. The trace contains the application-level agent-turn span; it does not claim to provide automatic LangChain4j model/tool child spans or token-usage metrics.

Create a LangSmith agent in your workspace, then set the API key and the agent ID/environment that receives the traces:

```bash
export LANGSMITH_TRACING_ENABLED=true
export LANGSMITH_API_KEY="your-langsmith-api-key"
export LANGSMITH_AGENT_ID="your-lowercase-agent-id"
export LANGSMITH_AGENT_ENVIRONMENT="local"
# Optional; defaults to the LangSmith US endpoint:
export LANGSMITH_ENDPOINT="https://api.smith.langchain.com"
mvn spring-boot:run
```

The supported agent environments are `local`, `development`, `staging`, and `production`. Tracing is disabled by default. The application does not put prompt text, ticket IDs, or conversation IDs in trace attributes; a turn's input character count and error type are recorded. LangSmith still receives traces and metadata, so only enable export for data covered by your workspace's privacy policy.

## How the request works

1. `ConversationController` validates the conversation ID and request body, then delegates to `SupportAgentService` like a Spring MVC controller calling a business service.
2. `SupportAgentService` opens a root OpenTelemetry `chain` span and invokes the LangChain4j `SupportAssistant` AI Service.
3. `AgentConfiguration` wires the `ChatModel`, a `ChatMemoryProvider`, and the read-only ticket tool. It also configures tool errors to fail safely rather than forwarding arbitrary exception messages to the model. The AI Service interface is a LangChain4j-created proxy, similar in spirit to injecting a Spring service.
4. Each invocation gets a `MessageWindowChatMemory` keyed by the request's conversation ID. LangChain4j loads and updates its messages through `SqliteChatMemoryStore`, which serializes messages to JSON and persists them with Spring JDBC. That store is what survives requests and process restarts.
5. `SupportTicketTools` delegates to `SupportTicketService`, keeping business logic outside the model-facing tool adapter.

Chat memory is a bounded context window, **not** an immutable transcript or audit log. The 20-message limit keeps prompts from growing without bound; messages removed from memory are also removed from the stored memory state. Add a separate history table if the product needs a complete transcript.

## Configuration and safety

| Variable | Required | Default / purpose |
| --- | --- | --- |
| `OPENAI_API_KEY` | Yes | Provider credential; never commit it. |
| `OPENAI_MODEL` | No | `gpt-4o-mini` |
| `CHAT_MEMORY_JDBC_URL` | No | `jdbc:sqlite:./persistent-agent.db` |
| `LANGSMITH_TRACING_ENABLED` | No | `false`; enable only when you want trace export. |
| `LANGSMITH_API_KEY` | When tracing | Sent only as the OTLP `x-api-key` header. |
| `LANGSMITH_AGENT_ID` | When tracing | Registered lowercase LangSmith agent identifier. |
| `LANGSMITH_AGENT_ENVIRONMENT` | When tracing | `local`, `development`, `staging`, or `production`. |
| `LANGSMITH_ENDPOINT` | No | `https://api.smith.langchain.com` |

The demo has no authentication: its conversation ID is a memory partition key, not an authorization boundary. Do not expose it publicly. In a real service, authenticate requests and derive the memory key from the authenticated user/tenant, then add retention, access controls, and concurrency handling appropriate to the database.

## Test and extend

From the repository root:

```bash
mvn -pl lessons/persistent-agent test
mvn test
```

The persistence test uses a temporary SQLite file and reopens it through a fresh store instance, so it does not need OpenAI or LangSmith credentials. Add future demos as separate modules under `lessons/` and list their progression in the root README; keep each lesson's provider setup and use case self-contained.

## References

- [LangChain4j AI Services](https://docs.langchain4j.dev/tutorials/ai-services/)
- [LangChain4j chat memory and custom persistence](https://docs.langchain4j.dev/tutorials/chat-memory/)
- [LangChain4j Spring Boot integration](https://docs.langchain4j.dev/tutorials/spring-boot-integration/)
- [LangSmith OpenTelemetry tracing](https://docs.langchain.com/langsmith/trace-with-opentelemetry)
