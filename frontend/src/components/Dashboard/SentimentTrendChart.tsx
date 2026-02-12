import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, ReferenceLine } from 'recharts';

interface TrendPoint {
  date: string;
  avgScore: number;
  messageCount: number;
}

interface Props {
  data: TrendPoint[];
}

export default function SentimentTrendChart({ data }: Props) {
  if (data.length === 0) {
    return (
      <div className="card">
        <h3 className="font-semibold text-gray-800 mb-4">Sentiment Trend (30 days)</h3>
        <div className="h-64 flex items-center justify-center text-gray-400 text-sm">
          Not enough data for trends yet
        </div>
      </div>
    );
  }

  return (
    <div className="card">
      <h3 className="font-semibold text-gray-800 mb-4">Sentiment Trend (30 days)</h3>
      <ResponsiveContainer width="100%" height={280}>
        <LineChart data={data}>
          <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
          <XAxis dataKey="date" tick={{ fontSize: 11 }} />
          <YAxis domain={[-1, 1]} tick={{ fontSize: 11 }} />
          <Tooltip
            formatter={(value: number) => [value.toFixed(3), 'Avg Sentiment']}
          />
          <ReferenceLine y={0} stroke="#94a3b8" strokeDasharray="3 3" />
          <Line
            type="monotone"
            dataKey="avgScore"
            stroke="#3b82f6"
            strokeWidth={2}
            dot={{ fill: '#3b82f6', r: 4 }}
            activeDot={{ r: 6 }}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
