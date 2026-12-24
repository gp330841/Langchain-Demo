package dev.langchain4j.practice.persistentagent.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Set;

@Configuration
public class TracingConfiguration {

    private static final Set<String> LANGSMITH_ENVIRONMENTS =
            Set.of("local", "development", "staging", "production");

    @Bean
    @ConditionalOnProperty(prefix = "demo.langsmith", name = "tracing-enabled", havingValue = "true")
    SdkTracerProvider langSmithTracerProvider(
            @Value("${demo.langsmith.api-key:}") String apiKey,
            @Value("${demo.langsmith.endpoint}") String endpoint,
            @Value("${demo.langsmith.agent-id:}") String agentId,
            @Value("${demo.langsmith.agent-environment:}") String agentEnvironment
    ) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Set LANGSMITH_API_KEY when LANGSMITH_TRACING_ENABLED=true.");
        }
        if (agentId.isBlank() || agentEnvironment.isBlank()) {
            throw new IllegalStateException(
                    "Set both LANGSMITH_AGENT_ID and LANGSMITH_AGENT_ENVIRONMENT when tracing is enabled."
            );
        }
        if (!agentId.matches("(?:[a-z]|[a-z][a-z0-9-]{0,61}[a-z0-9])")) {
            throw new IllegalStateException("LANGSMITH_AGENT_ID must be a lowercase agent identifier.");
        }
        if (!LANGSMITH_ENVIRONMENTS.contains(agentEnvironment)) {
            throw new IllegalStateException(
                    "LANGSMITH_AGENT_ENVIRONMENT must be local, development, staging, or production."
            );
        }

        String traceEndpoint = endpoint.replaceAll("/+$", "") + "/otel/v1/traces";
        OtlpHttpSpanExporter exporter = OtlpHttpSpanExporter.builder()
                .setEndpoint(traceEndpoint)
                .addHeader("x-api-key", apiKey)
                .addHeader("Langsmith-Agent-Id", agentId)
                .addHeader("Langsmith-Agent-Environment", agentEnvironment)
                .setTimeout(Duration.ofSeconds(10))
                .build();

        return SdkTracerProvider.builder()
                .addSpanProcessor(BatchSpanProcessor.builder(exporter).build())
                .build();
    }

    @Bean
    OpenTelemetry openTelemetry(ObjectProvider<SdkTracerProvider> tracerProviderProvider) {
        SdkTracerProvider tracerProvider = tracerProviderProvider.getIfAvailable();
        if (tracerProvider == null) {
            return OpenTelemetry.noop();
        }
        return OpenTelemetrySdk.builder()
                .setTracerProvider(tracerProvider)
                .build();
    }

    @Bean
    Tracer lessonTracer(OpenTelemetry openTelemetry) {
        return openTelemetry.getTracer("persistent-agent-lesson");
    }
}
