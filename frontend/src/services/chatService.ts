import { httpClient } from '../adapters/httpClient';
import type {
  ChatMessageRequest,
  ChatResponse,
  ChatSummaryResponse,
  PublicConfigResponse,
  UpdateChatTitleRequest,
} from '../interfaces/chat';

export const chatService = {
  findActiveByUserId: (userId: string) =>
    httpClient.get<ChatSummaryResponse[]>(`/api/v1/chats/${userId}`),

  getHistory: (chatId: string) =>
    httpClient.get<ChatResponse>(`/api/v1/chats/${chatId}/history`),

  createChat: (payload: ChatMessageRequest) =>
    httpClient.post<ChatResponse>('/api/v1/chats/create', payload),

  sendMessage: (chatId: string, payload: ChatMessageRequest) =>
    httpClient.post<ChatResponse>(`/api/v1/chats/${chatId}/messages`, payload),

  updateTitle: (chatId: string, payload: UpdateChatTitleRequest) =>
    httpClient.patch<void>(`/api/v1/chats/${chatId}/title`, payload),

  deactivateChat: (chatId: string) =>
    httpClient.delete<void>(`/api/v1/chats/${chatId}/deactivate`),

  getPublicConfigs: () =>
    httpClient.get<PublicConfigResponse>('/api/v1/configs/public'),
};
