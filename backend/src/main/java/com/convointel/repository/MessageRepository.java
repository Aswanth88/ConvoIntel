package com.convointel.repository;

import com.convointel.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByConversationIdOrderByCreatedAtAsc(Long conversationId);
    int countByConversationId(Long conversationId);

    @Query("SELECT m.sentiment, COUNT(m) FROM Message m WHERE m.sentiment IS NOT NULL GROUP BY m.sentiment")
    List<Object[]> countBySentiment();

    @Query("SELECT m.intent, COUNT(m) FROM Message m WHERE m.intent IS NOT NULL GROUP BY m.intent")
    List<Object[]> countByIntent();

    @Query("SELECT AVG(m.sentimentScore) FROM Message m WHERE m.sentimentScore IS NOT NULL")
    Double averageSentimentScore();

    @Query("SELECT CAST(m.createdAt AS DATE), AVG(m.sentimentScore), COUNT(m) " +
           "FROM Message m WHERE m.sentimentScore IS NOT NULL AND m.createdAt >= :since " +
           "GROUP BY CAST(m.createdAt AS DATE) ORDER BY CAST(m.createdAt AS DATE)")
    List<Object[]> sentimentTrendSince(@Param("since") LocalDateTime since);

    @Query("SELECT m FROM Message m WHERE m.createdAt >= :since ORDER BY m.createdAt DESC")
    List<Message> findMessagesSince(@Param("since") LocalDateTime since);
}
