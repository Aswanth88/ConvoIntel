interface Props {
  sentiment: string | null;
  score: number | null;
  size?: 'sm' | 'md';
}

export default function SentimentIndicator({ sentiment, score, size = 'sm' }: Props) {
  if (!sentiment) {
    return (
      <span className="inline-flex items-center gap-1 text-xs text-gray-400 sentiment-analyzing">
        <span className="w-1.5 h-1.5 rounded-full bg-gray-300" />
        Analyzing...
      </span>
    );
  }

  const config: Record<string, { color: string; bg: string; dot: string; label: string }> = {
    POSITIVE: { color: 'text-green-700', bg: 'bg-green-50 border-green-200', dot: 'bg-green-500', label: 'Positive' },
    NEGATIVE: { color: 'text-red-700', bg: 'bg-red-50 border-red-200', dot: 'bg-red-500', label: 'Negative' },
    NEUTRAL: { color: 'text-amber-700', bg: 'bg-amber-50 border-amber-200', dot: 'bg-amber-500', label: 'Neutral' },
  };

  const c = config[sentiment] || config.NEUTRAL;
  const sizeClasses = size === 'sm' ? 'text-xs px-2 py-0.5' : 'text-sm px-3 py-1';

  return (
    <span className={`inline-flex items-center gap-1.5 ${sizeClasses} ${c.bg} ${c.color} border rounded-full font-medium`}>
      <span className={`w-1.5 h-1.5 rounded-full ${c.dot}`} />
      {c.label}
      {score !== null && <span className="opacity-60">({score > 0 ? '+' : ''}{score.toFixed(2)})</span>}
    </span>
  );
}
