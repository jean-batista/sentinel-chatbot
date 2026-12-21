import { Cpu, Lock, MessageSquare, Server, Trash2, Users } from 'lucide-react';
import type { FeatureItem, TechStackItem } from '../interfaces/landing';

export const LANDING_FEATURES: FeatureItem[] = [
  {
    icon: Lock,
    title: 'Criptografia AES-256',
    description:
      'Utilizamos JPA Attribute Converters para embaralhar cada mensagem antes de atingir o banco de dados. Seus dados nunca são armazenados em texto puro.',
  },
  {
    icon: Cpu,
    title: 'Llama 3.2 Offline',
    description:
      'Integração nativa com Ollama. O processamento ocorre na sua máquina local, garantindo que nada saia da sua rede privada.',
  },
  {
    icon: MessageSquare,
    title: 'Sessões Dinâmicas',
    description:
      'Organize seus pensamentos com múltiplos chats. Cada conversa possui seu próprio UUID único e histórico persistente no Postgres.',
  },
  {
    icon: Trash2,
    title: 'BlackBox Persistence',
    description:
      'Lógica de Soft Delete avançada. Desative chats ou usuários mantendo a integridade referencial e auditoria total do sistema.',
  },
  {
    icon: Users,
    title: 'Gestão de Níveis',
    description:
      'Controle de acesso baseado em Roles (USER/ADMIN/SUPER_ADMIN). Segurança granular para endpoints e gerenciamento de permissões.',
  },
  {
    icon: Server,
    title: 'Spring Boot 3',
    description:
      'Backend robusto em Java, utilizando as melhores práticas de Clean Code, DTOs e validações sintáticas com Jakarta Validation.',
  },
];

export const SECURITY_HIGHLIGHTS: string[] = [
  'Zero-Knowledge: Nem mesmo os DBAs conseguem ler o conteúdo das mensagens.',
  'Chaves dinâmicas armazenadas em variáveis de ambiente seguras.',
];

export const TECH_STACK: TechStackItem[] = [
  { content: 'Spring Boot 3', color: 'green' },
  { content: 'React + Tailwind', color: 'blue' },
  { content: 'Ollama Llama 3.2', color: 'cyan' },
  { content: 'PostgreSQL', color: 'indigo' },
];