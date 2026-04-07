INSERT INTO system_configs (config_key, config_value) VALUES 
('ACTIVE_MODEL', 'llama3.2:3b'),
('HARDWARE_PRIORITY', 'AUTO'),
('OLLAMA_ENDPOINT', 'http://localhost:11434'),
('MAINTENANCE_MODE', 'false'),
('JWT_EXPIRATION_HOURS', '24'),
('SYSTEM_BROADCAST_MSG', 'Bem-vindo ao Sentinel, sua IA privada.')
ON CONFLICT (config_key) DO NOTHING;