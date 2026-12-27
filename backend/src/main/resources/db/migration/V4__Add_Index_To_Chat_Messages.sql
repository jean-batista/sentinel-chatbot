CREATE INDEX IF NOT EXISTS idx_chat_messages_chat_id_created_at
    ON chat_messages (chat_id, created_at ASC);