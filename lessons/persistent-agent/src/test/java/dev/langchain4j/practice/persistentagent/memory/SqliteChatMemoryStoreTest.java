package dev.langchain4j.practice.persistentagent.memory;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.data.message.UserMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SqliteChatMemoryStoreTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void messagesSurviveOpeningANewStoreForTheSameDatabase() {
        Path databaseFile = temporaryDirectory.resolve("chat-memory.db");
        SqliteChatMemoryStore storeBeforeRestart = newStore(databaseFile);
        List<ChatMessage> messages = List.of(
                UserMessage.from("Please remember that my preferred language is Java."),
                AiMessage.from("I will keep that in mind.")
        );

        storeBeforeRestart.updateMessages("conversation-1", messages);

        SqliteChatMemoryStore storeAfterRestart = newStore(databaseFile);

        assertThat(ChatMessageSerializer.messagesToJson(storeAfterRestart.getMessages("conversation-1")))
                .isEqualTo(ChatMessageSerializer.messagesToJson(messages));
    }

    @Test
    void messagesAreSeparatedByConversationAndCanBeDeleted() {
        SqliteChatMemoryStore store = newStore(temporaryDirectory.resolve("chat-memory.db"));
        List<ChatMessage> messages = List.of(UserMessage.from("A private conversation"));
        store.updateMessages("conversation-1", messages);
        store.updateMessages("conversation-2", List.of(UserMessage.from("Another conversation")));

        store.deleteMessages("conversation-1");

        assertThat(store.getMessages("conversation-1")).isEmpty();
        assertThat(store.getMessages("conversation-2")).hasSize(1);
    }

    private static SqliteChatMemoryStore newStore(Path databaseFile) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:sqlite:" + databaseFile.toAbsolutePath()
        );
        dataSource.setDriverClassName("org.sqlite.JDBC");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS chat_memory (
                    memory_id TEXT PRIMARY KEY,
                    messages_json TEXT NOT NULL
                )
                """);
        return new SqliteChatMemoryStore(jdbcTemplate);
    }
}
