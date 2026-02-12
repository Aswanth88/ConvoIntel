package com.convointel.repository;

import com.convointel.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    List<Conversation> findByUserIdOrderByUpdatedAtDesc(Long userId);
    List<Conversation> findByStatus(String status);
    int countByStatus(String status);

    @Query("SELECT c FROM Conversation c ORDER BY c.updatedAt DESC")
    List<Conversation> findRecentConversations();

    @Query("SELECT c.overallSentiment, COUNT(c) FROM Conversation c WHERE c.overallSentiment IS NOT NULL GROUP BY c.overallSentiment")
    List<Object[]> countBySentiment();

    @Query("SELECT c.primaryIntent, COUNT(c) FROM Conversation c WHERE c.primaryIntent IS NOT NULL GROUP BY c.primaryIntent")
    List<Object[]> countByIntent();

    @Query("SELECT c FROM Conversation c WHERE c.createdAt >= :since ORDER BY c.createdAt DESC")
    List<Conversation> findConversationsSince(@Param("since") LocalDateTime since);
}
