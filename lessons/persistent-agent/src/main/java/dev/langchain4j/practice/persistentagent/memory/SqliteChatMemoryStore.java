package dev.langchain4j.practice.persistentagent.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Objects;

public class SqliteChatMemoryStore implements ChatMemoryStore {

    private final JdbcTemplate jdbcTemplate;

    public SqliteChatMemoryStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String json = jdbcTemplate.query(
                "SELECT messages_json FROM chat_memory WHERE memory_id = ?",
                resultSet -> resultSet.next() ? resultSet.getString("messages_json") : null,
                requireMemoryId(memoryId)
        );
        return json == null ? List.of() : ChatMessageDeserializer.messagesFromJson(json);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        String json = ChatMessageSerializer.messagesToJson(Objects.requireNonNull(messages, "messages"));
        jdbcTemplate.update("""
                INSERT INTO chat_memory (memory_id, messages_json) VALUES (?, ?)
                ON CONFLICT(memory_id) DO UPDATE SET messages_json = excluded.messages_json
                """, requireMemoryId(memoryId), json);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        jdbcTemplate.update("DELETE FROM chat_memory WHERE memory_id = ?", requireMemoryId(memoryId));
    }

    private static String requireMemoryId(Object memoryId) {
        return Objects.requireNonNull(memoryId, "memoryId").toString();
    }
}
