# 🎨 Especificação de UI/UX - Sentinel Chatbot

Este documento centraliza a identidade visual, os fluxos de usuário e o detalhamento das interfaces do **Sentinel**.

## 🎨 1. Identidade Visual (Style Guide)

Para transmitir segurança, tecnologia e privacidade, utilizaremos uma paleta **Dark Mode** sofisticada.

- **Cores Primárias:**
    
    - `Background`: `#0F172A` (Deep Slate - Base do app)
        
    - `Surface`: `#1E293B` (Cards e Sidebars)
        
    - `Primary`: `#38BDF8` (Sky Blue - Ações principais e IA)
        
    - `Accent`: `#818CF8` (Indigo - Telemetria e Admin)
        
- **Tipografia:**
    
    - `Sans Serif`: **Inter** ou **Geist** (Legibilidade moderna)
        
    - `Monospace`: **JetBrains Mono** (Para logs de telemetria e snippets de código)
        
- **Bordas:** `Rounded-LG` (8px) para botões e containers.
    

## 🏠 2. Landing Page (Público)

A porta de entrada do Sentinel. Deve focar na proposta de valor: **IA Local e Privada.**

- **Hero Section:** * Título de impacto: "O Chatbot com Segurança Blindada."
    
    - Subtexto explicando o uso do Ollama e processamento local.
        
    - Botão "Começar Agora" (Redireciona para Login).
        
- **Cards de Funcionalidades:**
    
    - 🔒 **Privacidade Total:** Processamento offline.
        
    - ⚡ **Performance:** Monitoramento de hardware em tempo real.
        
    - 🛠️ **Customizável:** Troca de modelos (Llama, Phi, etc).

![Tela de landing page](./assets/ui-ux/landing-page-01.png)

## 🔐 3. Fluxo de Autenticação (Login/Cadastro)

Interfaces limpas e centralizadas.

- **Campos de Cadastro:** Nome, Sobrenome, Data de Nascimento (Validação RN03), Username e Senha.
    
- **Campos de Login:** Username e Senha.
    
- **Feedback:** Toast messages para erro de credenciais ou sucesso no cadastro.

![Tela de cadastro](./assets/ui-ux/register.png)

![Tela de login](./assets/ui-ux/login.png)

## 💬 4. Interface de Chat (Principal)

Onde o usuário passará 90% do tempo.

- **Sidebar Esquerda:**
    
    - Botão "Novo Chat".
        
    - Lista de histórico de conversas (UUIDs ocultos, títulos gerados ou data).
        
    - Perfil do usuário na base (Sair/Configurações).
        
- **Área de Mensagens:**
    
    - Bolhas diferenciadas: Usuário (Direita/Slate), IA (Esquerda/Primary Outline).
        
    - Suporte a Markdown para respostas da IA.
        
- **Input de Prompt:**
    
    - Barra fixa na base com auto-expand.
        
    - Ícone de status: "IA Pronta" (Verde) ou "IA Processando..." (Animação de pulso).
        

![Tela de chat](./assets/ui-ux/chat.png)

## 📊 5. Dashboard de Telemetria & Admin

Acesso restrito (`ROLE_ADMIN`).

- **Status de Hardware:**
    
    - Gráficos circulares ou barras para Uso de CPU, Memória RAM e GPU.
        
    - Log em tempo real do Ollama (saída do terminal).
        
- **Gerenciamento de Sistema:**
    
    - Dropdown para selecionar o `ACTIVE_MODEL`.
        
    - Input para `OLLAMA_ENDPOINT`.
        
    - Botão de "Modo Manutenção" (Ativa a flag na `system_configs`).
        

![Tela de administrador - Métricas de performance](./assets/ui-ux/admin-panel-02.png)

![Tela de administrador - Configurações do sistema](./assets/ui-ux/admin-panel-03.png)

## 📱 6. Responsividade (Mobile)

- A sidebar do chat deve se tornar um "Menu Hambúrguer" em dispositivos móveis.
    
- O input de texto deve garantir que o teclado do celular não cubra a última mensagem enviada.