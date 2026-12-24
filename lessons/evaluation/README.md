# Lesson 4: Evaluation with LangSmith

This Spring Boot lesson evaluates a support-policy assistant against a LangSmith dataset. The target is a LangChain4j AI Service; the LangSmith Java SDK runs it for each dataset example and records an experiment with a custom required-phrase evaluator.

The LangSmith Java SDK (`com.langchain.smith:langsmith-java`) is currently beta. Confirm the SDK's release notes and API stability before adopting it in production.

## Prepare the dataset and run

Requirements: Java 21+, Maven 3.9+, an OpenAI API key, and a LangSmith API key.

1. In LangSmith, create a dataset named `support-agent-eval-v1`.
2. Import `lessons/evaluation/src/main/resources/support-agent-eval-v1.jsonl` using `inputs.question` and `outputs.required_phrase` as the example fields.
3. Export credentials as environment variables and start the service:

```bash
export OPENAI_API_KEY="your-openai-api-key"
export LANGSMITH_API_KEY="your-langsmith-api-key"
# Override if you named the imported dataset differently:
export LANGSMITH_DATASET="support-agent-eval-v1"
mvn -pl lessons/evaluation spring-boot:run
```

Trigger an evaluation:

```bash
curl -X POST http://localhost:8083/api/evaluations/run
```

The response gives the experiment name, LangSmith experiment ID, and number of evaluated examples. Open the experiment in LangSmith to inspect individual predictions and scores.

## How the workflow works

1. The service loads the configured dataset by name from LangSmith.
2. The evaluation target extracts `question`, calls the injected `SupportPolicyAssistant`, and returns an `answer` output.
3. `RequiredPhraseEvaluator` compares the answer with `required_phrase`, emits a numeric 1.0/0.0 score and explanatory feedback, and LangSmith stores the run and feedback.

This deliberately uses a simple code evaluator so its behavior is inspectable. Phrase matching is not semantic grading: paraphrases can fail, and a passing phrase does not prove an answer is correct or safe. Build a reviewed dataset, add evaluators for the failure modes that matter, and avoid using synthetic scores as a production release gate without validation.

## Configuration and privacy

| Variable | Required | Default / purpose |
| --- | --- | --- |
| `OPENAI_API_KEY` | Yes | Used by the prediction model; never commit it. |
| `OPENAI_MODEL` | No | `gpt-4o-mini` |
| `LANGSMITH_API_KEY` | Yes to run | Authorizes dataset reads and experiment uploads; never commit it. |
| `LANGSMITH_ENDPOINT` | No | SDK default is `https://api.smith.langchain.com`. |
| `LANGSMITH_DATASET` | No | `support-agent-eval-v1` |
| `SERVER_PORT` | No | `8083` |

Dataset inputs, predictions, and evaluator feedback are uploaded to LangSmith. Do not include personal or confidential data unless your workspace policy permits it. The endpoint is an unauthenticated local demo and must not be exposed publicly.

## Tests

```bash
mvn -pl lessons/evaluation test
```

The evaluator tests use SDK model objects locally; they need neither provider API keys nor network access.
