import { Bot, ChevronDown, ChevronUp, User } from 'lucide-react';
import { useState } from 'react';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import type { ChatMessageResponse } from '../../interfaces/chat';

interface ChatMessageBubbleProps {
  message: ChatMessageResponse & { timestamp: string };
}

const LONG_MESSAGE_CHARS = 300;
const LONG_MESSAGE_LINES = 6;

export const ChatMessageBubble = ({ message }: ChatMessageBubbleProps) => {
  const isUser = message.role === 'USER';
  const [isExpanded, setIsExpanded] = useState(false);

  const lineCount = message.content.split('\n').length;
  const isLongUserMessage =
    isUser &&
    (message.content.length > LONG_MESSAGE_CHARS ||
      lineCount > LONG_MESSAGE_LINES);

  return (
    <div className={`flex gap-3 ${isUser ? 'flex-row-reverse' : 'flex-row'}`}>
      <div
        className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-lg ${
          isUser
            ? 'border border-neutral-700 bg-neutral-800 text-neutral-300'
            : 'bg-cyan-600 text-white shadow-[0_0_10px_rgba(6,182,212,0.3)]'
        }`}
      >
        {isUser ? <User className='h-4 w-4' /> : <Bot className='h-4 w-4' />}
      </div>

      <div
        className={`flex max-w-[82%] flex-col gap-1 ${
          isUser ? 'items-end' : 'items-start'
        }`}
      >
        <div
          className={`rounded-2xl px-4 py-3 text-sm leading-relaxed ${
            isUser
              ? 'rounded-tr-none bg-cyan-600 text-white whitespace-pre-wrap'
              : 'rounded-tl-none border border-neutral-800 bg-neutral-900 text-neutral-200'
          }`}
        >
          {isUser ? (
            <div>
              <div
                className={
                  isLongUserMessage && !isExpanded
                    ? 'line-clamp-4 overflow-hidden'
                    : ''
                }
              >
                {message.content}
              </div>

              {isLongUserMessage && (
                <button
                  type='button'
                  onClick={() => setIsExpanded(prev => !prev)}
                  className='mt-2 flex items-center gap-1 text-xs font-medium text-cyan-100/90 transition hover:text-white'
                >
                  {isExpanded ? (
                    <>
                      <ChevronUp className='h-3.5 w-3.5' />
                      Mostrar menos
                    </>
                  ) : (
                    <>
                      <ChevronDown className='h-3.5 w-3.5' />
                      Mostrar mais
                    </>
                  )}
                </button>
              )}
            </div>
          ) : (
            <ReactMarkdown
              remarkPlugins={[remarkGfm]}
              components={{
                p: ({ children }) => (
                  <p className='mb-3 last:mb-0'>{children}</p>
                ),
                strong: ({ children }) => (
                  <strong className='font-semibold text-white'>
                    {children}
                  </strong>
                ),
                ul: ({ children }) => (
                  <ul className='mb-3 list-disc space-y-1 pl-5 last:mb-0'>
                    {children}
                  </ul>
                ),
                ol: ({ children }) => (
                  <ol className='mb-3 list-decimal space-y-1 pl-5 last:mb-0'>
                    {children}
                  </ol>
                ),
                li: ({ children }) => (
                  <li className='marker:text-cyan-400'>{children}</li>
                ),
                a: ({ href, children }) => (
                  <a
                    href={href}
                    target='_blank'
                    rel='noreferrer'
                    className='text-cyan-400 underline hover:text-cyan-300'
                  >
                    {children}
                  </a>
                ),
                code: ({ className, children, ...props }) => {
                  const isBlock = Boolean(className);
                  return isBlock ? (
                    <code
                      className='block overflow-x-auto rounded-lg border border-neutral-800 bg-neutral-950 p-3 font-mono text-xs text-cyan-300'
                      {...props}
                    >
                      {children}
                    </code>
                  ) : (
                    <code
                      className='rounded bg-neutral-800 px-1.5 py-0.5 font-mono text-xs text-cyan-300'
                      {...props}
                    >
                      {children}
                    </code>
                  );
                },
                pre: ({ children }) => (
                  <pre className='mb-3 overflow-hidden rounded-lg last:mb-0'>
                    {children}
                  </pre>
                ),
                blockquote: ({ children }) => (
                  <blockquote className='mb-3 border-l-2 border-cyan-500 pl-3 text-neutral-400 italic last:mb-0'>
                    {children}
                  </blockquote>
                ),
                h1: ({ children }) => (
                  <h1 className='mb-2 text-lg font-bold text-white'>
                    {children}
                  </h1>
                ),
                h2: ({ children }) => (
                  <h2 className='mb-2 text-base font-semibold text-white'>
                    {children}
                  </h2>
                ),
                h3: ({ children }) => (
                  <h3 className='mb-1.5 text-sm font-semibold text-cyan-300'>
                    {children}
                  </h3>
                ),
              }}
            >
              {message.content}
            </ReactMarkdown>
          )}
        </div>

        <span className='px-1 text-[11px] uppercase tracking-wide text-neutral-500'>
          {isUser ? 'VOCÊ' : 'SENTINEL'} • {message.timestamp}
        </span>
      </div>
    </div>
  );
};
