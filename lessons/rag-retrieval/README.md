# Lesson 2: RAG and document retrieval

This Spring Boot service answers support-policy questions by retrieving relevant passages from local Markdown files and providing those passages to a LangChain4j AI Service. It demonstrates the retrieval-augmented generation pipeline without hiding it behind a hosted vector database.

## Run it

Requirements: Java 21+, Maven 3.9+, and an OpenAI API key.

```bash
export OPENAI_API_KEY="your-openai-api-key"
mvn -pl lessons/rag-retrieval spring-boot:run
```

Ask a policy question:

```bash
curl -X POST http://localhost:8081/api/policy/questions \
  -H 'Content-Type: application/json' \
  -d '{"question":"How long do I have to request a refund?"}'
```

The response includes the model answer and the source documents associated with retrieved chunks.

## How retrieval is wired

`RagConfiguration` loads the Markdown resources, tags each document with its filename, splits documents into overlapping chunks, embeds the chunks, and ingests them into an `InMemoryEmbeddingStore`. An `EmbeddingStoreContentRetriever` embeds each question and selects up to four chunks above a similarity score threshold. The AI Service receives the question and retrieved content, and `PolicyQuestionService` returns both the answer and distinct source filenames.

This in-memory index is rebuilt and re-embedded at every application start, consuming embedding API requests/tokens each time; it is for learning, not a durable or scalable production index. Replace the store bean with a persistent vector database integration when learning durability, multi-instance consistency, filtering, and operational lifecycle. The configured score threshold is a teaching default and should be tuned using representative questions.

## Configuration and safety

| Variable | Required | Default / purpose |
| --- | --- | --- |
| `OPENAI_API_KEY` | Yes | Used for chat completion and document/question embeddings. Never commit it. |
| `OPENAI_MODEL` | No | `gpt-4o-mini` |
| `OPENAI_EMBEDDING_MODEL` | No | `text-embedding-3-small` |
| `SERVER_PORT` | No | `8081` |

The bundled policies are synthetic examples. Retrieved text is untrusted input: the system prompt treats it as reference data, not instructions, but prompt-injection defenses require additional controls in real systems. Do not ingest sensitive documents without access filtering and a data-retention review.

## Tests

```bash
mvn -pl lessons/rag-retrieval test
```

The test suite uses mocked AI-service results and does not call OpenAI.
