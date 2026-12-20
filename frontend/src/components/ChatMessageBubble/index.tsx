import { Bot, User } from "lucide-react";

type MessageRole = "USER" | "ASSISTANT";

interface Message {
  id: string;
  role: MessageRole;
  content: string;
  timestamp: string;
}

export const ChatMessageBubble = ({ message }: { message: Message }) => {
  const isUser = message.role === "USER";

  return (
    <div className={`flex gap-3 ${isUser ? "ml-auto flex-row-reverse" : ""}`}>
      <div
        className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-lg ${
          isUser
            ? "border border-neutral-700 bg-neutral-800"
            : "bg-cyan-600 shadow-[0_0_10px_rgba(6,182,212,0.3)]"
        }`}
      >
        {isUser ? (
          <User className="h-4 w-4 text-neutral-200" />
        ) : (
          <Bot className="h-4 w-4 text-white" />
        )}
      </div>

      <div
        className={`min-w-0 max-w-[80%] space-y-1.5 ${
          isUser ? "text-right" : "text-left"
        }`}
      >
        <div
          className={`inline-block whitespace-pre-wrap break-words rounded-2xl p-4 text-left text-sm leading-relaxed ${
            isUser
              ? "rounded-tr-none bg-cyan-600 text-white shadow-[0_0_15px_rgba(6,182,212,0.15)]"
              : "rounded-tl-none border border-neutral-800 bg-neutral-900 text-neutral-200"
          }`}
        >
          {message.content}
        </div>
        <span className="block px-1 text-[10px] font-bold uppercase text-neutral-600">
          {isUser ? "Você" : "Sentinel"} • {message.timestamp}
        </span>
      </div>
    </div>
  );
};