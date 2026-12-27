import { Bot, Megaphone } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { ChatSidebar } from '../../components/ChatSidebar';
import { ChatHeader } from '../../components/ChatHeader';
import { ChatMessageBubble } from '../../components/ChatMessageBubble';
import { ChatInput } from '../../components/ChatInput';
import { useChat } from '../../contexts/ChatContext';
import { chatService } from '../../services/chatService';

export const Chat = () => {
  const {
    chats,
    activeChatId,
    activeChat,
    messages,
    inputValue,
    setInputValue,
    isLoadingChats,
    isLoadingHistory,
    isThinking,
    selectChat,
    newChat,
    renameChat,
    deleteChat,
    sendMessage,
  } = useChat();

  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [activeModel, setActiveModel] = useState<string>('');
  const [broadcastMessage, setBroadcastMessage] = useState<string>('');

  const INITIAL_VISIBLE_MESSAGES = 30;
  const LOAD_MORE_STEP = 30;

  const [visibleCount, setVisibleCount] = useState(INITIAL_VISIBLE_MESSAGES);

  // Reseta a janela visual ao trocar de conversa
  useEffect(() => {
    setVisibleCount(INITIAL_VISIBLE_MESSAGES);
  }, [activeChatId]);

  // Scroll automático apenas quando o total de mensagens muda ou a IA começa/para de pensar
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length, isThinking]);

  const hiddenCount = Math.max(0, messages.length - visibleCount);
  const visibleMessages =
    hiddenCount > 0 ? messages.slice(-visibleCount) : messages;

  const messagesEndRef = useRef<HTMLDivElement | null>(null);

  // Scroll automático ao receber/enviar mensagens
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, isThinking]);

  // Busca o modelo ativo e as mensagens de broadcast
  useEffect(() => {
    const loadPublicConfigs = async () => {
      try {
        const data = await chatService.getPublicConfigs();
        setActiveModel(data.activeModel);
        setBroadcastMessage(data.broadcastMessage?.trim() ?? '');
      } catch {
        setActiveModel('Modelo Local');
      }
    };

    loadPublicConfigs();

    const intervalId = window.setInterval(loadPublicConfigs, 30_000);
    const handleVisibilityChange = () => {
      if (document.visibilityState === 'visible') {
        loadPublicConfigs();
      }
    };

    document.addEventListener('visibilitychange', handleVisibilityChange);

    return () => {
      window.clearInterval(intervalId);
      document.removeEventListener('visibilitychange', handleVisibilityChange);
    };
  }, []);

  const handleSelectChat = async (id: string) => {
    setIsSidebarOpen(false);
    await selectChat(id);
  };

  const handleNewChat = () => {
    newChat();
    setIsSidebarOpen(false);
  };

  return (
    <div className='flex h-full w-full overflow-hidden'>
      <ChatSidebar
        sessions={chats}
        activeSessionId={activeChatId ?? ''}
        isOpen={isSidebarOpen}
        onClose={() => setIsSidebarOpen(false)}
        onNewChat={handleNewChat}
        onSelectChat={handleSelectChat}
        onDeleteChat={deleteChat}
        onRenameChat={renameChat}
      />

      <main className='flex min-h-0 flex-1 flex-col bg-neutral-950'>
        <ChatHeader
          title={activeChat?.title ?? 'Nova Conversa'}
          activeModel={activeModel}
          onOpenSidebar={() => setIsSidebarOpen(true)}
          onDeleteActiveChat={() => activeChat && deleteChat(activeChat.id)}
        />

        {broadcastMessage && (
          <div className='flex items-center gap-2.5 border-b border-cyan-500/20 bg-cyan-500/10 px-6 py-2.5 text-sm text-cyan-200'>
            <Megaphone className='h-4 w-4 shrink-0 text-cyan-400' />
            <span>{broadcastMessage}</span>
          </div>
        )}
        <section className='min-h-0 flex-1 space-y-6 overflow-y-auto px-4 py-8 pb-6 md:px-8'>
          <div className='mx-auto max-w-3xl space-y-6'>
            {isLoadingChats || isLoadingHistory ? (
              <p className='text-center text-sm text-neutral-500'>
                Carregando conversa...
              </p>
            ) : messages.length === 0 ? (
              <div className='flex flex-col items-center justify-center py-20 text-center text-neutral-400'>
                <div className='mb-4 flex h-12 w-12 items-center justify-center rounded-xl bg-cyan-600/20 text-cyan-400'>
                  <Bot className='h-6 w-6' />
                </div>
                <p className='text-base font-medium text-neutral-200'>
                  Nova sessão pronta
                </p>
                <p className='mt-1 text-sm text-neutral-500'>
                  Envie uma mensagem abaixo para iniciar a conversa com o
                  Sentinel.
                </p>
              </div>
            ) : (
              <>
                {hiddenCount > 0 && (
                  <div className='flex justify-center pb-2'>
                    <button
                      type='button'
                      onClick={() =>
                        setVisibleCount(prev => prev + LOAD_MORE_STEP)
                      }
                      className='rounded-full border border-neutral-800 bg-neutral-900 px-4 py-1.5 text-xs font-medium text-neutral-300 transition hover:border-cyan-500/40 hover:text-white'
                    >
                      Carregar mensagens anteriores ({hiddenCount} oculta
                      {hiddenCount > 1 ? 's' : ''})
                    </button>
                  </div>
                )}

                {visibleMessages.map(msg => (
                  <ChatMessageBubble key={msg.id} message={msg} />
                ))}
              </>
            )}

            {isThinking && (
              <div className='flex gap-3'>
                <div className='flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-cyan-600 shadow-[0_0_10px_rgba(6,182,212,0.3)]'>
                  <Bot className='h-4 w-4 text-white' />
                </div>
                <div className='flex items-center gap-1.5 rounded-2xl rounded-tl-none border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm text-neutral-400'>
                  <span className='h-2 w-2 animate-bounce rounded-full bg-cyan-500 [animation-delay:-0.3s]' />
                  <span className='h-2 w-2 animate-bounce rounded-full bg-cyan-500 [animation-delay:-0.15s]' />
                  <span className='h-2 w-2 animate-bounce rounded-full bg-cyan-500' />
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
          onSend={sendMessage}
        />
      </main>
    </div>
  );
};
