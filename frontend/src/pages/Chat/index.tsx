import { Bot, Megaphone } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { ChatSidebar } from '../../components/ChatSidebar';
import { ChatHeader } from '../../components/ChatHeader';
import { ChatMessageBubble } from '../../components/ChatMessageBubble';
import { ChatInput } from '../../components/ChatInput';
import { useAuth } from '../../contexts/AuthContext';
import { chatService } from '../../services/chatService';
import { ApiError } from '../../adapters/httpClient';
import { notify } from '../../adapters/notify';
import type {
  ChatMessageResponse,
  ChatSummaryResponse,
} from '../../interfaces/chat';

const formatTime = (isoDate: string) =>
  new Date(isoDate).toLocaleTimeString('pt-BR', {
    hour: '2-digit',
    minute: '2-digit',
  });

export const Chat = () => {
  const { user } = useAuth();

  const [chats, setChats] = useState<ChatSummaryResponse[]>([]);
  const [activeChatId, setActiveChatId] = useState<string | null>(null);
  const [messages, setMessages] = useState<ChatMessageResponse[]>([]);
  const [inputValue, setInputValue] = useState('');
  const [isLoadingChats, setIsLoadingChats] = useState(true);
  const [isLoadingHistory, setIsLoadingHistory] = useState(false);
  const [isThinking, setIsThinking] = useState(false);
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const messagesEndRef = useRef<HTMLDivElement | null>(null);
  const activeChat = chats.find(c => c.id === activeChatId) ?? null;

  const [activeModel, setActiveModel] = useState<string>('');
  const [broadcastMessage, setBroadcastMessage] = useState<string>('');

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

  // 1. Carrega os chats ativos do usuário ao abrir a página
  useEffect(() => {
    if (!user?.id) return;

    const loadChats = async () => {
      try {
        setIsLoadingChats(true);
        const data = await chatService.findActiveByUserId(user.id);
        setChats(data);
      } catch (error) {
        notify.error(
          error instanceof ApiError
            ? error.message
            : 'Não foi possível carregar suas conversas.',
        );
      } finally {
        setIsLoadingChats(false);
      }
    };

    loadChats();
  }, [user?.id]);

  // 2. Seleciona um chat e busca o histórico no backend
  const handleSelectChat = async (id: string) => {
    setActiveChatId(id);
    setIsSidebarOpen(false);

    try {
      setIsLoadingHistory(true);
      const data = await chatService.getHistory(id);
      setMessages(data.messages);
    } catch (error) {
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Não foi possível carregar o histórico da conversa.',
      );
    } finally {
      setIsLoadingHistory(false);
    }
  };

  // 3. Volta para o modo de nova conversa (o chat só é criado no banco ao enviar a 1ª mensagem)
  const handleNewChat = () => {
    setActiveChatId(null);
    setMessages([]);
    setIsSidebarOpen(false);
  };

  // 4. Renomeia o título de um chat no backend
  const handleRenameChat = async (id: string, newTitle: string) => {
    const trimmed = newTitle.trim();
    if (!trimmed) return;

    try {
      await chatService.updateTitle(id, { title: trimmed });
      setChats(prev =>
        prev.map(c => (c.id === id ? { ...c, title: trimmed } : c)),
      );
      notify.success('Título atualizado.');
    } catch (error) {
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Não foi possível renomear a conversa.',
      );
    }
  };

  // 5. Desativa (soft-delete) um chat no backend
  const handleDeleteChat = async (id: string) => {
    try {
      await chatService.deactivateChat(id);
      setChats(prev => prev.filter(c => c.id !== id));

      if (activeChatId === id) {
        setActiveChatId(null);
        setMessages([]);
      }

      notify.success('Conversa removida.');
    } catch (error) {
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Não foi possível remover a conversa.',
      );
    }
  };

  // 6. Envia mensagem (cria o chat se for novo, ou continua o existente)
  const handleSendMessage = async () => {
    const trimmed = inputValue.trim();
    if (!trimmed || isThinking) return;

    const tempUserMessage: ChatMessageResponse = {
      id: `temp-${Date.now()}`,
      role: 'USER',
      content: trimmed,
      createdAt: new Date().toISOString(),
    };

    // Atualização otimista: mostra a mensagem do usuário imediatamente
    setMessages(prev => [...prev, tempUserMessage]);
    setInputValue('');
    setIsThinking(true);

    try {
      if (!activeChatId) {
        const created = await chatService.createChat({ prompt: trimmed });
        setActiveChatId(created.id);
        setMessages(created.messages);
        setChats(prev => [
          {
            id: created.id,
            title: created.title,
            createdAt: created.createdAt,
          },
          ...prev,
        ]);
      } else {
        const updated = await chatService.sendMessage(activeChatId, {
          prompt: trimmed,
        });
        setMessages(updated.messages);
      }
    } catch (error) {
      // Desfaz a mensagem temporária se a requisição falhar
      setMessages(prev => prev.filter(msg => msg.id !== tempUserMessage.id));
      setInputValue(trimmed);
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Erro ao enviar mensagem para o Sentinel.',
      );
    } finally {
      setIsThinking(false);
    }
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
        onDeleteChat={handleDeleteChat}
        onRenameChat={handleRenameChat}
      />

      <main className='flex min-h-0 flex-1 flex-col bg-neutral-950'>
        <ChatHeader
          title={activeChat?.title ?? 'Nova Conversa'}
          activeModel={activeModel}
          onOpenSidebar={() => setIsSidebarOpen(true)}
          onDeleteActiveChat={() =>
            activeChat && handleDeleteChat(activeChat.id)
          }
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
              messages.map(msg => (
                <ChatMessageBubble
                  key={msg.id}
                  message={{
                    ...msg,
                    timestamp: formatTime(msg.createdAt),
                  }}
                />
              ))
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
          onSend={handleSendMessage}
        />
      </main>
    </div>
  );
};
