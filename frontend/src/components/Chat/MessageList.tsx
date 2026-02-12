import { useEffect, useRef } from 'react';
import SentimentIndicator from './SentimentIndicator';
import { User, Bot } from 'lucide-react';

export interface MessageData {
  id: number;
  content: string;
  sender: string;
  senderType: string;
  sentiment: string | null;
  sentimentScore: number | null;
  intent: string | null;
  intentConfidence: number | null;
  createdAt: string;
}

interface Props {
  messages: MessageData[];
}

export default function MessageList({ messages }: Props) {
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  if (messages.length === 0) {
    return (
      <div className="flex-1 flex items-center justify-center text-gray-400">
        <div className="text-center">
          <Bot className="w-12 h-12 mx-auto mb-3 opacity-30" />
          <p>No messages yet. Start the conversation!</p>
        </div>
      </div>
    );
  }

  return (
    <div className="flex-1 overflow-y-auto chat-scroll p-4 space-y-4">
      {messages.map((msg) => {
        const isUser = msg.senderType === 'USER';
        return (
          <div key={msg.id} className={`flex ${isUser ? 'justify-end' : 'justify-start'}`}>
            <div className={`flex gap-2.5 max-w-[75%] ${isUser ? 'flex-row-reverse' : ''}`}>
              <div className={`flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center ${
                isUser ? 'bg-primary-100' : 'bg-gray-100'
              }`}>
                {isUser ? (
                  <User className="w-4 h-4 text-primary-600" />
                ) : (
                  <Bot className="w-4 h-4 text-gray-600" />
                )}
              </div>
              <div>
                <div className={`rounded-2xl px-4 py-2.5 ${
                  isUser
                    ? 'bg-primary-600 text-white rounded-tr-md'
                    : 'bg-white border border-gray-200 text-gray-800 rounded-tl-md'
                }`}>
                  <p className="text-sm leading-relaxed">{msg.content}</p>
                </div>
                <div className={`flex items-center gap-2 mt-1 ${isUser ? 'justify-end' : ''}`}>
                  <span className="text-xs text-gray-400">
                    {new Date(msg.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </span>
                  <SentimentIndicator sentiment={msg.sentiment} score={msg.sentimentScore} />
                  {msg.intent && (
                    <span className="text-xs text-gray-400 bg-gray-100 px-2 py-0.5 rounded-full">
                      {msg.intent}
                    </span>
                  )}
                </div>
              </div>
            </div>
          </div>
        );
      })}
      <div ref={bottomRef} />
    </div>
  );
}
