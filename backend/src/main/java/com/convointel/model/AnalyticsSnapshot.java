package com.convointel.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "analytics_snapshots")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AnalyticsSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_conversations")
    private Integer totalConversations;

    @Column(name = "active_conversations")
    private Integer activeConversations;

    @Column(name = "positive_sentiment_pct")
    private Double positiveSentimentPct;

    @Column(name = "negative_sentiment_pct")
    private Double negativeSentimentPct;

    @Column(name = "neutral_sentiment_pct")
    private Double neutralSentimentPct;

    @Column(name = "avg_sentiment_score")
    private Double avgSentimentScore;

    @Column(name = "total_messages")
    private Integer totalMessages;

    @Column(name = "avg_response_time_ms")
    private Long avgResponseTimeMs;

    @Column(name = "snapshot_at")
    @Builder.Default
    private LocalDateTime snapshotAt = LocalDateTime.now();
}
