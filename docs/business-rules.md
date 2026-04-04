# ⚖️ Regras de Negócio (RN) - Sentinel Chatbot

Este documento define as regras lógicas e restrições que regem o comportamento do sistema **Sentinel**. Estas regras devem ser implementadas nas camadas de **Service**, **Validation** e **Security**.

## 👤 1. Gestão de Utilizadores

|ID|Nome|Descrição|
|---|---|---|
|**RN-U01**|**Unicidade de Identidade**|O `username` deve ser único em toda a base de dados. Não podem existir dois utilizadores com o mesmo identificador de login.|
|**RN-U02**|**Maioridade Legal**|O utilizador deve ter, no mínimo, **18 anos** de idade no momento do registo. A validação deve ser feita com base no campo `birthDate`.|
|**RN-U03**|**Segurança de Credenciais**|As palavras-passe nunca devem ser armazenadas em texto simples. É obrigatória a utilização de algoritmos de hash (ex: BCrypt) antes da persistência.|
|**RN-U04**|**Níveis de Acesso (RBAC)**|O sistema possui dois perfis: `ROLE_USER` (padrão) e `ROLE_ADMIN` (gestão de hardware e configs).|
|**RN-U05**|**Remoção Lógica (Soft Delete)**|Ao "eliminar" um utilizador, o sistema deve apenas marcar o atributo `active` como `false`. O registo físico deve permanecer para integridade de histórico.|

## 💬 2. Sistema de Chat e Mensagens

|ID|Nome|Descrição|
|---|---|---|
|**RN-C01**|**Isolamento de Dados**|Um utilizador apenas tem permissão para visualizar, criar ou apagar chats que lhe pertencem (vinculados ao seu `user_id`).|
|**RN-C02**|**Persistência de Contexto**|Todas as interações (pergunta e resposta) devem ser gravadas na tabela `messages` com o respetivo `timestamp` e tipo de emissor (`USER` ou `ASSISTANT`).|
|**RN-C03**|**Eliminação em Cascata**|Se um `Chat` for removido, todas as `Messages` associadas a ele devem ser removidas automaticamente do banco de dados (Hard Delete para mensagens).|
|**RN-C04**|**Titulação Automática**|No momento da criação do primeiro prompt, o sistema deve gerar um título curto para o chat (ou usar as primeiras palavras do prompt).|

## 🧠 3. Inteligência Artificial (Ollama/Spring AI)

|ID|Nome|Descrição|
|---|---|---|
|**RN-IA01**|**Processamento Local**|Por padrão, todas as requisições de IA devem ser processadas localmente via **Ollama**, garantindo a privacidade dos dados.|
|**RN-IA02**|**Seleção Dinâmica de Modelo**|O `ChatService` deve consultar a tabela `system_configs` para determinar qual o modelo ativo (ex: `llama3.2`) antes de enviar o prompt.|
|**RN-IA03**|**Gestão de Contexto**|O sistema deve enviar as últimas _N_ mensagens do chat como contexto para a IA, garantindo a continuidade da conversa.|

## ⚙️ 4. Configurações e Telemetria

|ID|Nome|Descrição|
|---|---|---|
|**RN-S01**|**Acesso Administrativo**|Apenas utilizadores com `ROLE_ADMIN` podem aceder aos endpoints de telemetria de hardware e alteração de configurações de sistema.|
|**RN-S02**|**Modo de Manutenção**|Se a flag `MAINTENANCE_MODE` estiver ativa em `system_configs`, utilizadores comuns (`ROLE_USER`) não podem iniciar novos chats.|
|**RN-S03**|**Auditoria de Configuração**|Toda alteração em `system_configs` deve atualizar o campo `updated_at` para registo da última modificação.|

## 🛠️ Notas de Implementação

1. **Validações (Bean Validation):** Regras como a **RN-U01** e **RN-U02** devem ser validadas nos `Records` de entrada (`UserRequest`) usando anotações como `@NotBlank`, `@Size` e validações customizadas para a data.
    
2. **Exceções:** Falhas no cumprimento destas regras devem retornar códigos HTTP semânticos (ex: `409 Conflict` para username duplicado ou `403 Forbidden` para acesso negado a chats alheios).
    
3. **Segurança:** O **Spring Security** deve ser o responsável por garantir a **RN-C01** através de filtros que validam o `Principal` do utilizador logado contra o dono do recurso solicitado.