import SentimentIndicator from '../Chat/SentimentIndicator';
import { MessageSquare } from 'lucide-react';

interface ConversationItem {
  id: number;
  title: string;
  status: string;
  overallSentiment: string | null;
  sentimentScore: number | null;
  primaryIntent: string | null;
  messageCount: number;
  createdAt: string;
}

interface Props {
  conversations: ConversationItem[];
}

export default function LiveFeed({ conversations }: Props) {
  return (
    <div className="card">
      <h3 className="font-semibold text-gray-800 mb-4">Recent Conversations</h3>
      <div className="space-y-3 max-h-96 overflow-y-auto chat-scroll">
        {conversations.length === 0 ? (
          <p className="text-gray-400 text-sm text-center py-4">No conversations yet</p>
        ) : (
          conversations.map((convo) => (
            <div key={convo.id} className="flex items-center gap-3 p-3 rounded-lg hover:bg-gray-50 transition-colors">
              <div className="p-2 bg-primary-50 rounded-lg">
                <MessageSquare className="w-4 h-4 text-primary-500" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="font-medium text-sm text-gray-800 truncate">{convo.title}</p>
                <div className="flex items-center gap-2 mt-0.5">
                  <span className="text-xs text-gray-400">{convo.messageCount} msgs</span>
                  {convo.primaryIntent && (
                    <span className="text-xs bg-gray-100 text-gray-500 px-1.5 py-0.5 rounded">
                      {convo.primaryIntent}
                    </span>
                  )}
                </div>
              </div>
              <div className="flex flex-col items-end gap-1">
                <span className={`text-xs px-1.5 py-0.5 rounded ${
                  convo.status === 'ACTIVE' ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'
                }`}>
                  {convo.status}
                </span>
                <SentimentIndicator sentiment={convo.overallSentiment} score={convo.sentimentScore} />
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
