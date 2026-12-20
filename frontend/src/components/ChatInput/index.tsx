import { Send } from "lucide-react";

interface ChatInputProps {
  value: string;
  isThinking: boolean;
  onChange: (value: string) => void;
  onSend: () => void;
}

export const ChatInput = ({ value, isThinking, onChange, onSend }: ChatInputProps) => {
  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      onSend();
    }
  };

  return (
    <section className="absolute bottom-0 w-full bg-gradient-to-t from-neutral-950 via-neutral-950 to-transparent px-4 pb-6 pt-8 md:px-8">
      <div className="relative mx-auto max-w-3xl">
        <textarea
          rows={1}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="Envie um comando para o Sentinel..."
          className="w-full resize-none rounded-2xl border border-neutral-800 bg-neutral-900 px-5 py-4 pr-14 text-sm text-white shadow-2xl placeholder:text-neutral-500 focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
        />
        <button
          type="button"
          onClick={onSend}
          disabled={!value.trim() || isThinking}
          className="absolute bottom-3 right-3 cursor-pointer rounded-xl bg-cyan-600 p-2 text-white shadow-lg transition-all hover:bg-cyan-500 active:scale-95 disabled:cursor-not-allowed disabled:bg-neutral-800 disabled:text-neutral-500"
          aria-label="Enviar mensagem"
        >
          <Send className="h-4 w-4" />
        </button>
      </div>
      <p className="mt-3 text-center text-[10px] uppercase tracking-[0.2em] text-neutral-600">
        Criptografia ponta-a-ponta ativa por padrão
      </p>
    </section>
  );
};