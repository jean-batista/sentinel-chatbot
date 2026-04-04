# 🏗️ Arquitetura do Sistema - Sentinel Chatbot

Este documento detalha a estrutura de dados, o design de classes e as decisões arquiteturais que sustentam o **Sentinel**, um ecossistema de chat privado com inteligência artificial.

## 📊 Diagrama de Classes (Mermaid)

Este diagrama representa a estrutura do domínio e as relações entre as entidades principais do sistema.

![Diagrama de classes](./assets/architecture/class-diagram-setinel-chatbot.jpg)

## 📂 Camadas do Sistema

O projeto segue uma abordagem de **Arquitetura em Camadas** com foco em **Vertical Slicing** (Fatias Verticais):

1. **Domain (Model):** Entidades JPA representando as tabelas do PostgreSQL 17. Uso de **UUID v4** para identificadores únicos e seguros.
    
2. **Repository:** Persistência via **Spring Data JPA**. Inclui métodos de busca otimizados por índices (`idx_`).
    
3. **Service:** Lógica de negócio, incluindo a integração com **Spring AI** para orquestrar as chamadas ao **Ollama**.
    
4. **Controller (Web):** Endpoints REST documentados via Swagger/OpenAPI.
    
5. **Security:** Segurança baseada em **JWT (JSON Web Token)** e criptografia BCrypt para senhas.
    

## ⚙️ Decisões de Design (Tech Stack)

### 🐘 Persistência com PostgreSQL 17

- **UUID-OSSP:** Extensão para geração de IDs universais, garantindo autonomia ao banco de dados.
    
- **Índices Estratégicos:** Implementação de índices em `username`, `user_id` e `chat_id` para garantir performance em escala.
    
- **Flyway:** Versionamento rigoroso de scripts (DDL e DML separados em arquivos distintos).
    

![Tabela de configurações do sistema](./assets/architecture/system-configs-table.png)

![Tabela de usuários](./assets/architecture/users-table.png)

![Tabela de papéis dos usuários](./assets/architecture/user-roles-table.png)

![Tabela de chats](./assets/architecture/chats-table.png)

![Tabela de mensagens](./assets/architecture/chat-messages-table.png)

### 🐳 Infraestrutura com Podman

- **Rootless Mode:** Execução de containers sem privilégios de root, aumentando a segurança do host.
    
- **Volumes Persistentes:** Garantia de durabilidade dos dados de chat e configurações.
    

### 🧠 Inteligência Artificial Local (Ollama)

- **Privacidade:** Processamento 100% local, garantindo que as conversas nunca saiam da infraestrutura do usuário.
    
- **Dinamismo:** O modelo ativo (ex: `llama3.2:3b`) é definido dinamicamente pela tabela `system_configs`.
    

## 🔄 Fluxo de Dados (Prompt Flow)

1. **Request:** O Frontend (React) envia uma mensagem com o Token JWT.
    
2. **Auth:** O Spring Security valida o token e identifica o `User`.
    
3. **Context:** O `ChatService` recupera o histórico de mensagens do banco.
    
4. **AI Processing:** O Spring AI envia o contexto + novo prompt para o **Ollama**.
    
5. **Persistence:** A resposta da IA é salva na tabela `chat_messages`.
    
6. **Response:** O conteúdo é retornado ao usuário com metadados de telemetria.
    

### 🛡️ Notas de Segurança

- **Soft Delete:** Usuários não são removidos fisicamente, apenas marcados como `active = false`.
    
- **RBAC:** Apenas usuários com `ROLE_ADMIN` podem visualizar logs de hardware e alterar `system_configs`.

