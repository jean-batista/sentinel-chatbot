# 🛡️ Sentinel Chatbot

**Sentinel** é um ecossistema de chat privado e seguro, focado em processamento de inteligência artificial local e monitoramento de performance de hardware em tempo real.

O projeto foi concebido para oferecer uma alternativa soberana aos chatbots de nuvem, garantindo que as conversas e os dados de hardware permaneçam sob controle total do usuário.

## 🚀 Proposta do Projeto

O Sentinel utiliza o **Ollama** para rodar modelos de linguagem (LLMs) diretamente no hardware local.

- **Privacidade:** Nenhum dado de conversa sai da sua máquina.
    
- **Transparência:** Monitoramento em tempo real do impacto da IA no seu CPU/GPU.
    
- **Multiplataforma:** Desenvolvido com foco em **Linux** (Fedora/Ubuntu) e **Windows**, garantindo compatibilidade via containers.
    

## 🛠️ Tech Stack Core

- **Backend:** Java 21 (LTS), Spring Boot 4.0.5, Spring AI, Spring Security (JWT).
    
- **Database:** PostgreSQL 17 + Flyway Migrations.
    
- **AI:** Ollama (Llama 3.2:3b).
    
- **Frontend:** React, Tailwind CSS, Lucide Icons, React-Toastify.
    
- **Infra:** Docker, Podman, Docker Compose.
    
- **Observability:** OSHI (Operating System and Hardware Information).
    

## 🏗️ Arquitetura e Design

O projeto segue os princípios de **Vertical Slicing** (Fatias Verticais) e **Clean Code**.

- **Agnóstico de IA:** Preparado para alternar entre Ollama e APIs (Gemini/OpenAI) via configuração de banco de dados.
    
- **Segurança:** Autenticação Stateless com JWT e controle de acesso baseado em perfis (RBAC).
    
- **Eficiência:** Uso de Java Records para DTOs e MapStruct para mapeamentos de alta performance.
    

## 📋 Pré-requisitos

Antes de começar, você precisará ter instalado em sua máquina:

- **Java 21** ou superior.
    
- **Maven 3.9+** (Gerenciador de dependências Java).
    
- **Node.js** (LTS) e **npm**.
    
- **Docker** ou **Podman** (com Docker Compose/Podman Compose).
    
- **Ollama** (Rodando localmente com o modelo `llama3.2` baixado).
    

## 🏁 Passo a Passo para Execução

### 1. Clonar o Repositório

``` bash
git clone [https://github.com/jean-batista/sentinel-chatbot.git](https://github.com/jean-batista/sentinel-chatbot.git)
cd sentinel-chatbot
```

### 2. Subir o Banco de Dados (PostgreSQL 17)

Certifique-se de que o Docker/Podman está em execução.

``` bash
docker-compose up -d
```

### 3. Configurar e Rodar o Backend

Abra uma nova aba no terminal:

``` bash
cd backend
mvn clean install
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

_O sistema aplicará as migrações do Flyway automaticamente na primeira execução._

### 4. Configurar e Rodar o Frontend

Abra uma nova aba no terminal:

``` bash
cd frontend
npm install
npm run dev
```

## 📂 Documentação Detalhada

Para mais detalhes sobre as decisões técnicas, consulte os arquivos na pasta `docs/`:

1. **Arquitetura do Sistema**: Diagramas e fluxos.
    
2. **Mapa do Backend**: Estrutura de pacotes e classes.
    
3. **Regras de Negócio**: Validações e restrições.
    
4. **Especificação UI/UX**: Guia visual e telas.
    
