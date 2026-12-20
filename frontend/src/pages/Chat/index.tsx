import {
  Bot
} from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { INITIAL_SESSIONS } from "../../mock/chat";
import { ChatSidebar } from "../../components/ChatSidebar";
import { ChatHeader } from "../../components/ChatHeader";
import { ChatMessageBubble } from "../../components/ChatMessageBubble";
import { ChatInput } from "../../components/ChatInput";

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

const getCurrentTime = () =>
  new Date().toLocaleTimeString("pt-BR", {
    hour: "2-digit",
    minute: "2-digit",
  });


export const Chat = () => {
  const [sessions, setSessions] = useState<ChatSession[]>(INITIAL_SESSIONS);
  const [activeSessionId, setActiveSessionId] = useState<string>(
    INITIAL_SESSIONS[0].id,
  );
  const [inputValue, setInputValue] = useState("");
  const [isThinking, setIsThinking] = useState(false);
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const messagesEndRef = useRef<HTMLDivElement | null>(null);
  const activeSession =
    sessions.find((s) => s.id === activeSessionId) ?? sessions[0];

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [activeSession?.messages, isThinking]);

  const handleNewChat = () => {
    const newSession: ChatSession = {
      id: `chat-${Date.now()}`,
      title: "Nova Conversa",
      messages: [
        {
          id: `m-${Date.now()}`,
          role: "ASSISTANT",
          content:
            "Nova sessão encriptada iniciada. Em que posso ajudar você hoje?",
          timestamp: getCurrentTime(),
        },
      ],
    };

    setSessions((prev) => [newSession, ...prev]);
    setActiveSessionId(newSession.id);
    setIsSidebarOpen(false);
  };

  const handleDeleteChat = (id: string) => {
    const remaining = sessions.filter((s) => s.id !== id);
    if (remaining.length === 0) {
      handleNewChat();
      return;
    }
    setSessions(remaining);
    if (activeSessionId === id) {
      setActiveSessionId(remaining[0].id);
    }
  };

  const handleSendMessage = () => {
    const trimmed = inputValue.trim();
    if (!trimmed || isThinking || !activeSession) return;

    const userMessage: Message = {
      id: `m-${Date.now()}`,
      role: "USER",
      content: trimmed,
      timestamp: getCurrentTime(),
    };

    setSessions((prev) =>
      prev.map((session) => {
        if (session.id !== activeSession.id) return session;
        const shouldRename = session.title === "Nova Conversa";
        const newTitle =
          trimmed.length > 26 ? `${trimmed.slice(0, 26)}...` : trimmed;
        return {
          ...session,
          title: shouldRename ? newTitle : session.title,
          messages: [...session.messages, userMessage],
        };
      }),
    );

    setInputValue("");
    setIsThinking(true);

    setTimeout(() => {
      const assistantMessage: Message = {
        id: `m-${Date.now() + 1}`,
        role: "ASSISTANT",
        content: `[Resposta simulada do Llama 3.2]\nRecebi seu comando: "${trimmed}".\nNa Fase 3, esta resposta virá diretamente do backend Spring AI + Ollama com histórico salvo em AES-256.`,
        timestamp: getCurrentTime(),
      };

      setSessions((prev) =>
        prev.map((session) =>
          session.id === activeSession.id
            ? { ...session, messages: [...session.messages, assistantMessage] }
            : session,
        ),
      );
      setIsThinking(false);
    }, 900);
  };

  return (
    <div className="flex h-full w-full overflow-hidden">
      <ChatSidebar
        sessions={sessions}
        activeSessionId={activeSession?.id ?? ""}
        isOpen={isSidebarOpen}
        onClose={() => setIsSidebarOpen(false)}
        onNewChat={handleNewChat}
        onSelectChat={(id) => {
          setActiveSessionId(id);
          setIsSidebarOpen(false);
        }}
        onDeleteChat={handleDeleteChat}
      />

      <main className="relative flex flex-1 flex-col bg-neutral-950">
        <ChatHeader
          title={activeSession?.title ?? "Terminal Sentinel"}
          onOpenSidebar={() => setIsSidebarOpen(true)}
          onDeleteActiveChat={() =>
            activeSession && handleDeleteChat(activeSession.id)
          }
        />

        <section className="flex-1 space-y-6 overflow-y-auto px-4 py-8 pb-36 md:px-8">
          <div className="mx-auto max-w-3xl space-y-6">
            {activeSession?.messages.map((msg) => (
              <ChatMessageBubble key={msg.id} message={msg} />
            ))}

            {isThinking && (
              <div className="flex gap-3">
                <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-cyan-600 shadow-[0_0_10px_rgba(6,182,212,0.3)]">
                  <Bot className="h-4 w-4 text-white" />
                </div>
                <div className="flex items-center gap-1.5 rounded-2xl rounded-tl-none border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm text-neutral-400">
                  <span className="h-2 w-2 animate-bounce rounded-full bg-cyan-500 [animation-delay:-0.3s]" />
                  <span className="h-2 w-2 animate-bounce rounded-full bg-cyan-500 [animation-delay:-0.15s]" />
                  <span className="h-2 w-2 animate-bounce rounded-full bg-cyan-500" />
                </div>
              </div>
            )}

            <div ref={messagesEndRef} />
          </div>
        </section>

        <ChatInput
          value={inputValue}
          isThinking={isThinking}
          onChange={setInputValue}
          onSend={handleSendMessage}
        />
      </main>
    </div>
  );
};