import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useRef,
  useState,
  type ReactNode,
} from 'react';
import { useAuth } from '../AuthContext';
import { chatService } from '../../services/chatService';
import { ApiError } from '../../adapters/httpClient';
import { notify } from '../../adapters/notify';
import type {
  ChatMessageResponse,
  ChatSummaryResponse,
} from '../../interfaces/chat';

interface ChatContextData {
  chats: ChatSummaryResponse[];
  activeChatId: string | null;
  activeChat: ChatSummaryResponse | null;
  messages: ChatMessageResponse[];
  inputValue: string;
  setInputValue: (value: string) => void;
  isLoadingChats: boolean;
  isLoadingHistory: boolean;
  isThinking: boolean;
  selectChat: (id: string) => Promise<void>;
  newChat: () => void;
  renameChat: (id: string, newTitle: string) => Promise<void>;
  deleteChat: (id: string) => Promise<void>;
  sendMessage: () => Promise<void>;
}

const ChatContext = createContext<ChatContextData | undefined>(undefined);

export const ChatProvider = ({ children }: { children: ReactNode }) => {
  const { user } = useAuth();

  const [chats, setChats] = useState<ChatSummaryResponse[]>([]);
  const [activeChatId, setActiveChatId] = useState<string | null>(null);
  const [messages, setMessages] = useState<ChatMessageResponse[]>([]);
  const [inputValue, setInputValue] = useState('');
  const [isLoadingChats, setIsLoadingChats] = useState(false);
  const [isLoadingHistory, setIsLoadingHistory] = useState(false);
  const [isThinking, setIsThinking] = useState(false);

  const activeChat = chats.find(c => c.id === activeChatId) ?? null;

  const activeChatIdRef = useRef<string | null>(null);

  useEffect(() => {
    activeChatIdRef.current = activeChatId;
  }, [activeChatId]);

  // Carrega os chats quando o usuário autentica (e limpa ao fazer logout)
  useEffect(() => {
    if (!user?.id) {
      setChats([]);
      setActiveChatId(null);
      setMessages([]);
      setInputValue('');
      setIsThinking(false);
      setIsLoadingChats(false);
      return;
    }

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

  const selectChat = useCallback(async (id: string) => {
    setActiveChatId(id);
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
  }, []);

  const newChat = useCallback(() => {
    setActiveChatId(null);
    setMessages([]);
  }, []);

  const renameChat = useCallback(async (id: string, newTitle: string) => {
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
  }, []);

  const deleteChat = useCallback(
    async (id: string) => {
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
    },
    [activeChatId],
  );

  const sendMessage = useCallback(async () => {
    const trimmed = inputValue.trim();
    if (!trimmed || isThinking) return;

    const targetChatId = activeChatId;

    const tempUserMessage: ChatMessageResponse = {
      id: `temp-${Date.now()}`,
      role: 'USER',
      content: trimmed,
      createdAt: new Date().toISOString(),
    };

    setMessages(prev => [...prev, tempUserMessage]);
    setInputValue('');
    setIsThinking(true);

    try {
      if (!targetChatId) {
        const created = await chatService.createChat({ prompt: trimmed });

        // A lista da sidebar sempre é atualizada
        setChats(prev => [
          {
            id: created.id,
            title: created.title,
            createdAt: created.createdAt,
          },
          ...prev,
        ]);

        // Só troca o chat aberto e injeta mensagens se o usuário ainda estiver na "Nova Conversa"
        if (activeChatIdRef.current === null) {
          setActiveChatId(created.id);
          setMessages(created.messages);
        }
      } else {
        const updated = await chatService.sendMessage(targetChatId, {
          prompt: trimmed,
        });

        // Só atualiza as mensagens na tela se o usuário ainda estiver nesse chat
        if (activeChatIdRef.current === targetChatId) {
          setMessages(updated.messages);
        }
      }
    } catch (error) {
      if (activeChatIdRef.current === targetChatId) {
        setMessages(prev => prev.filter(msg => msg.id !== tempUserMessage.id));
        setInputValue(trimmed);
      }
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Erro ao enviar mensagem para o Sentinel.',
      );
    } finally {
      setIsThinking(false);
    }
  }, [activeChatId, inputValue, isThinking]);

  return (
    <ChatContext.Provider
      value={{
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
      }}
    >
      {children}
    </ChatContext.Provider>
  );
};

export const useChat = () => {
  const context = useContext(ChatContext);
  if (!context) {
    throw new Error('useChat deve ser usado dentro de um ChatProvider.');
  }
  return context;
};
