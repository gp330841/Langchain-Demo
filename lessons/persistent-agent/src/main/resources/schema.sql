CREATE TABLE IF NOT EXISTS chat_memory (
    memory_id TEXT PRIMARY KEY,
    messages_json TEXT NOT NULL
);
