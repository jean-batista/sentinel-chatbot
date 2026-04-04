# 🗺️ Project Blueprint - Sentinel Backend

Este documento serve como o mapa oficial da estrutura de pacotes e stack tecnológica do backend do **Sentinel**.

## 🛠️ Tech Stack & Dependências

- **Core:** Java 21+, Spring Boot 4.x
    
- **Data:** PostgreSQL 17, Spring Data JPA, Flyway (Migrations)
    
- **Security:** Spring Security (JWT + BCrypt)
    
- **AI/LLM:** Spring AI (Ollama Module) + Ollama (Llama 3.2:3b)
    
- **Observability:** Spring Boot Actuator, OSHI (Hardware Telemetry)
    
- **Mapping & Boilerplate:** MapStruct, Lombok, Jakarta Validation
    
- **Documentation:** SpringDoc OpenAPI (Swagger)
    
- **Testing:** JUnit 5, Mockito, Rest Assured, Testcontainers
    

## 📂 Estrutura de Pacotes (Package Strategy)

A estrutura segue o padrão de **Camadas por Domínio**, otimizada para _Vertical Slicing_.

```
src/main/java/com/jeanbatista/sentinel
├── configs/                 # Configurações globais (Security, OpenAPI, CORS)
├── controllers/            # Entrypoints REST (Exposição da API)
├── service/                # Lógica de Negócio e Orquestração
│   └── providers/          # Implementações específicas (Hardware/AI)
├── domain/                 # O "Coração" do sistema
│   ├── model/              # Entidades JPA (Persistência)
│   ├── dto/                # Records para transferência de dados (Req/Res)
│   ├── mapper/             # Interfaces MapStruct
│   ├── repository/         # Interfaces Spring Data JPA
│   └── enums/              # Tipos enumerados e constantes
└── security/               # Componentes específicos de JWT e Filtros
```

## 🏗️ Esquema Detalhado de Classes

### 🗝️ Core Domain (Models)

- `User.java`: Gestão de usuários e roles.
    
- `Chat.java`: Agrupador de mensagens.
    
- `ChatMessage.java`: Conteúdo das interações.
    
- `SystemConfig.java`: Parâmetros dinâmicos do sistema.
    

### 🚄 Data Transfer (Records)

- **Auth:** `UserCredentialsRequest`, `UserAuthInfoResponse`.
    
- **Chat:** `ChatMessageRequest`, `ChatResponse`.
    
- **Hardware:** `HardwareMetricsResponse`.
    

### ⚙️ Telemetry Providers (Strategy Pattern)

- `HardwareProvider.java` (Interface)
    
- `LinuxNvidiaProvider.java` / `GenericCpuProvider.java`
    

## 🗄️ Recursos & Infra (Resources)

- **db/migration:** Scripts versionados para o Flyway.
    
- **application.yml:** Configurações base.
    
- **application-dev/prod.yml:** Perfis de ambiente (Postgres Dev vs Prod).
    

### 🛡️ Notas de Manutenção

1. **Padrão de Nomenclatura:** DTOs de entrada terminam em `Request`, de saída em `Response`.
    
2. **Imutabilidade:** Todos os DTOs devem ser implementados como `record`.
    
3. **Desacoplamento:** O Controller nunca deve conhecer a Entidade, apenas o DTO.