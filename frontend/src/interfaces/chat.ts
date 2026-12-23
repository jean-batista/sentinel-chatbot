import type { MessageRole } from '../types/chat';

export interface ChatMessageRequest {
  prompt: string;
}

export interface UpdateChatTitleRequest {
  title: string;
}

export interface ChatMessageResponse {
  id: string;
  content: string;
  role: MessageRole;
  createdAt: string;
}

export interface ChatSummaryResponse {
  id: string;
  title: string;
  createdAt: string;
}

export interface ChatResponse {
  id: string;
  title: string;
  createdAt: string;
  messages: ChatMessageResponse[];
}

export interface ChatSidebarSession {
  id: string;
  title: string;
}

export interface PublicConfigResponse {
  activeModel: string;
  broadcastMessage: string;
}
