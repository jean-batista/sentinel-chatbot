import { Send } from 'lucide-react';
import { useEffect, useRef, type KeyboardEvent } from 'react';

interface ChatInputProps {
  value: string;
  isThinking: boolean;
  onChange: (value: string) => void;
  onSend: () => void;
}

const MAX_HEIGHT = 180; // px (~7-8 linhas)

export const ChatInput = ({
  value,
  isThinking,
  onChange,
  onSend,
}: ChatInputProps) => {
  const textareaRef = useRef<HTMLTextAreaElement | null>(null);

  useEffect(() => {
    const el = textareaRef.current;
    if (!el) return;

    el.style.height = 'auto';
    const nextHeight = Math.min(el.scrollHeight, MAX_HEIGHT);
    el.style.height = `${nextHeight}px`;
    el.style.overflowY = el.scrollHeight > MAX_HEIGHT ? 'auto' : 'hidden';
  }, [value]);

  const handleKeyDown = (e: KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      if (!isThinking && value.trim()) {
        onSend();
      }
    }
  };

  return (
    <div className='shrink-0 border-t border-neutral-900 bg-neutral-950 px-4 pb-5 pt-4 md:px-8'>
      <div className='mx-auto flex max-w-3xl items-end gap-2 rounded-2xl border border-neutral-800 bg-neutral-900 p-2 shadow-lg focus-within:border-cyan-500/60'>
        <textarea
          ref={textareaRef}
          rows={1}
          value={value}
          onChange={e => onChange(e.target.value)}
          onKeyDown={handleKeyDown}
          disabled={isThinking}
          placeholder='Envie um comando para o Sentinel...'
          className='max-h-[180px] min-h-[24px] flex-1 resize-none bg-transparent px-3 py-2 text-sm leading-relaxed text-neutral-100 placeholder-neutral-500 outline-none disabled:opacity-60'
        />

        <button
          type='button'
          onClick={onSend}
          disabled={isThinking || !value.trim()}
          className='flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-cyan-600 text-white transition hover:bg-cyan-500 disabled:cursor-not-allowed disabled:bg-neutral-800 disabled:text-neutral-500 cursor-pointer'
          aria-label='Enviar mensagem'
        >
          <Send className='h-4 w-4' />
        </button>
      </div>

      <p className='mt-2 text-center text-[11px] uppercase tracking-wider text-neutral-600'>
        Criptografia ponta-a-ponta ativa por padrão
      </p>
    </div>
  );
};
