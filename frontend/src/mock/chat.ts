type MessageRole = "USER" | "ASSISTANT";

interface Message {
  id: string;
  role: MessageRole;
  content: string;
  timestamp: string;
}

interface ChatSession {
  id: string;
  title: string;
  messages: Message[];
}

// Dados mockados (serão substituídos por GET /api/chats na Fase 3)
export const INITIAL_SESSIONS: ChatSession[] = [
  {
    id: "chat-1",
    title: "Análise de Vulnerabilidade",
    messages: [
      {
        id: "m-1",
        role: "ASSISTANT",
        content:
          "Olá, Jean! Como posso auxiliar na sua análise de segurança hoje? Identifiquei que os protocolos AES-256 estão ativos.",
        timestamp: "10:45",
      },
      {
        id: "m-2",
        role: "USER",
        content:
          "Verifique o script de criptografia que implementamos ontem.\nHá algum risco de vazamento de memória no Java?",
        timestamp: "10:46",
      },
      {
        id: "m-3",
        role: "ASSISTANT",
        content:
          "Como as chaves são processadas em memória e o Conversor JPA utiliza Cipher por operação, o risco é baixo.\nPara blindagem extra, evite manter chaves sensíveis como Strings imutáveis por longos períodos.",
        timestamp: "10:46",
      },
    ],
  },
  {
    id: "chat-2",
    title: "Arquitetura Spring Boot 3",
    messages: [
      {
        id: "m-4",
        role: "ASSISTANT",
        content:
          "Sessão iniciada com Llama 3.2 local. Qual dúvida sobre Spring Boot 3 você gostaria de explorar?",
        timestamp: "09:12",
      },
    ],
  },
];