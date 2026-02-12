import { useState, useEffect, useCallback } from 'react';
import { conversationApi } from '../../services/api';
import { authStore } from '../../services/auth';
import { useWebSocket } from '../../hooks/useWebSocket';
import MessageList, { MessageData } from './MessageList';
import MessageInput from './MessageInput';
import SentimentIndicator from './SentimentIndicator';
import { Plus, Hash, X, MessageSquare } from 'lucide-react';

interface ConversationItem {
  id: number;
  title: string;
  status: string;
  overallSentiment: string | null;
  sentimentScore: number | null;
  messageCount: number;
  updatedAt: string;
}

export default function ChatWindow() {
  const [conversations, setConversations] = useState<ConversationItem[]>([]);
  const [activeConvoId, setActiveConvoId] = useState<number | null>(null);
  const [messages, setMessages] = useState<MessageData[]>([]);
  const [loading, setLoading] = useState(false);

  const user = authStore.getUser();

  const handleWsMessage = useCallback((wsMsg: any) => {
    if (wsMsg.type === 'MESSAGE') {
      setMessages((prev) => {
        const exists = prev.some((m) => m.id === wsMsg.payload.id);
        return exists ? prev : [...prev, wsMsg.payload];
      });
    } else if (wsMsg.type === 'SENTIMENT_UPDATE') {
      setMessages((prev) =>
        prev.map((m) =>
          m.id === wsMsg.payload.id ? { ...m, ...wsMsg.payload } : m
        )
      );
    }
  }, []);

  useWebSocket(activeConvoId, handleWsMessage);

  useEffect(() => {
    loadConversations();
  }, []);

  const loadConversations = async () => {
    try {
      const res = await conversationApi.list();
      setConversations(res.data);
    } catch (err) {
      console.error('Failed to load conversations:', err);
    }
  };

  const selectConversation = async (id: number) => {
    setActiveConvoId(id);
    setLoading(true);
    try {
      const res = await conversationApi.get(id);
      setMessages(res.data.messages || []);
    } catch (err) {
      console.error('Failed to load conversation:', err);
    } finally {
      setLoading(false);
    }
  };

  const createConversation = async () => {
    try {
      const res = await conversationApi.create({
        title: `Conversation ${conversations.length + 1}`,
      });
      setConversations((prev) => [res.data, ...prev]);
      selectConversation(res.data.id);
    } catch (err) {
      console.error('Failed to create conversation:', err);
    }
  };

  const sendMessage = async (content: string) => {
    if (!activeConvoId || !user) return;
    try {
      const res = await conversationApi.sendMessage(activeConvoId, {
        content,
        sender: user.username,
        senderType: 'USER',
      });
      setMessages((prev) => {
        const exists = prev.some((m) => m.id === res.data.id);
        return exists ? prev : [...prev, res.data];
      });
    } catch (err) {
      console.error('Failed to send message:', err);
    }
  };

  const closeConversation = async () => {
    if (!activeConvoId) return;
    try {
      await conversationApi.close(activeConvoId);
      loadConversations();
    } catch (err) {
      console.error('Failed to close conversation:', err);
    }
  };

  const activeConvo = conversations.find((c) => c.id === activeConvoId);

  return (
    <div className="flex h-full bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      {/* Sidebar */}
      <div className="w-80 border-r border-gray-200 flex flex-col">
        <div className="p-4 border-b border-gray-100">
          <button onClick={createConversation} className="btn-primary w-full flex items-center justify-center gap-2">
            <Plus className="w-4 h-4" /> New Conversation
          </button>
        </div>
        <div className="flex-1 overflow-y-auto">
          {conversations.map((convo) => (
            <button
              key={convo.id}
              onClick={() => selectConversation(convo.id)}
              className={`w-full text-left px-4 py-3 border-b border-gray-50 hover:bg-gray-50 transition-colors ${
                activeConvoId === convo.id ? 'bg-primary-50 border-l-2 border-l-primary-500' : ''
              }`}
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Hash className="w-3.5 h-3.5 text-gray-400" />
                  <span className="font-medium text-sm text-gray-800 truncate">{convo.title}</span>
                </div>
                <span className={`text-xs px-1.5 py-0.5 rounded ${
                  convo.status === 'ACTIVE' ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'
                }`}>
                  {convo.status}
                </span>
              </div>
              <div className="flex items-center gap-2 mt-1">
                <span className="text-xs text-gray-400">{convo.messageCount} msgs</span>
                {convo.overallSentiment && (
                  <SentimentIndicator sentiment={convo.overallSentiment} score={convo.sentimentScore} />
                )}
              </div>
            </button>
          ))}
          {conversations.length === 0 && (
            <div className="p-8 text-center text-gray-400 text-sm">
              No conversations yet
            </div>
          )}
        </div>
      </div>

      {/* Chat Area */}
      <div className="flex-1 flex flex-col">
        {activeConvoId ? (
          <>
            {/* Chat Header */}
            <div className="px-6 py-3 border-b border-gray-200 flex items-center justify-between bg-white">
              <div className="flex items-center gap-3">
                <MessageSquare className="w-5 h-5 text-primary-500" />
                <div>
                  <h3 className="font-semibold text-gray-800">{activeConvo?.title}</h3>
                  <div className="flex items-center gap-2">
                    {activeConvo?.overallSentiment && (
                      <SentimentIndicator
                        sentiment={activeConvo.overallSentiment}
                        score={activeConvo.sentimentScore}
                      />
                    )}
                  </div>
                </div>
              </div>
              {activeConvo?.status === 'ACTIVE' && (
                <button onClick={closeConversation} className="text-gray-400 hover:text-red-500 transition-colors" title="Close conversation">
                  <X className="w-5 h-5" />
                </button>
              )}
            </div>

            {loading ? (
              <div className="flex-1 flex items-center justify-center text-gray-400">Loading messages...</div>
            ) : (
              <MessageList messages={messages} />
            )}

            <MessageInput onSend={sendMessage} disabled={activeConvo?.status !== 'ACTIVE'} />
          </>
        ) : (
          <div className="flex-1 flex items-center justify-center text-gray-400">
            <div className="text-center">
              <MessageSquare className="w-16 h-16 mx-auto mb-4 opacity-20" />
              <p className="text-lg font-medium">Select or create a conversation</p>
              <p className="text-sm mt-1">Messages are analyzed for sentiment and intent in real-time</p>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
