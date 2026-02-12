import { useState, useEffect } from 'react';
import { analyticsApi } from '../../services/api';
import MetricsCard from './MetricsCard';
import SentimentChart from './SentimentChart';
import IntentChart from './IntentChart';
import SentimentTrendChart from './SentimentTrendChart';
import LiveFeed from './LiveFeed';
import { MessageSquare, TrendingUp, Zap, Activity, RefreshCw } from 'lucide-react';

interface DashboardData {
  totalConversations: number;
  activeConversations: number;
  totalMessages: number;
  avgSentimentScore: number;
  sentimentDistribution: Record<string, number>;
  intentDistribution: Record<string, number>;
  sentimentTrend: Array<{ date: string; avgScore: number; messageCount: number }>;
  recentConversations: any[];
}

export default function Dashboard() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  const loadDashboard = async (isRefresh = false) => {
    if (isRefresh) setRefreshing(true);
    else setLoading(true);
    try {
      const res = await analyticsApi.dashboard();
      setData(res.data);
    } catch (err) {
      console.error('Failed to load dashboard:', err);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    loadDashboard();
    const interval = setInterval(() => loadDashboard(true), 30000); // Refresh every 30s
    return () => clearInterval(interval);
  }, []);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96 text-gray-400">
        <div className="text-center">
          <RefreshCw className="w-8 h-8 mx-auto mb-3 animate-spin" />
          <p>Loading analytics...</p>
        </div>
      </div>
    );
  }

  if (!data) return null;

  const sentimentLabel = data.avgSentimentScore > 0.2 ? 'Positive' :
    data.avgSentimentScore < -0.2 ? 'Negative' : 'Neutral';

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Analytics Dashboard</h2>
          <p className="text-gray-500 text-sm mt-1">Real-time conversation intelligence</p>
        </div>
        <button
          onClick={() => loadDashboard(true)}
          disabled={refreshing}
          className="btn-secondary flex items-center gap-2"
        >
          <RefreshCw className={`w-4 h-4 ${refreshing ? 'animate-spin' : ''}`} />
          Refresh
        </button>
      </div>

      {/* Metrics Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <MetricsCard
          title="Total Conversations"
          value={data.totalConversations}
          icon={MessageSquare}
          color="bg-blue-50 text-blue-600"
        />
        <MetricsCard
          title="Active Now"
          value={data.activeConversations}
          icon={Zap}
          color="bg-green-50 text-green-600"
        />
        <MetricsCard
          title="Total Messages"
          value={data.totalMessages}
          icon={Activity}
          color="bg-purple-50 text-purple-600"
        />
        <MetricsCard
          title="Avg Sentiment"
          value={data.avgSentimentScore.toFixed(3)}
          subtitle={sentimentLabel}
          icon={TrendingUp}
          color={data.avgSentimentScore >= 0 ? 'bg-green-50 text-green-600' : 'bg-red-50 text-red-600'}
        />
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <SentimentChart data={data.sentimentDistribution} />
        <IntentChart data={data.intentDistribution} />
      </div>

      {/* Trend + Feed */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <SentimentTrendChart data={data.sentimentTrend} />
        <LiveFeed conversations={data.recentConversations} />
      </div>
    </div>
  );
}
