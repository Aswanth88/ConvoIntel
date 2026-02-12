package com.convointel.service;

import com.convointel.dto.DTOs.*;
import com.convointel.repository.ConversationRepository;
import com.convointel.repository.MessageRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public AnalyticsService(ConversationRepository conversationRepository,
                            MessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    public AnalyticsDashboardDTO getDashboard() {
        int totalConversations = (int) conversationRepository.count();
        int activeConversations = conversationRepository.countByStatus("ACTIVE");
        int totalMessages = (int) messageRepository.count();
        Double avgSentiment = messageRepository.averageSentimentScore();

        Map<String, Long> sentimentDist = new LinkedHashMap<>();
        for (Object[] row : messageRepository.countBySentiment()) {
            sentimentDist.put((String) row[0], (Long) row[1]);
        }

        Map<String, Long> intentDist = new LinkedHashMap<>();
        for (Object[] row : messageRepository.countByIntent()) {
            intentDist.put((String) row[0], (Long) row[1]);
        }

        // Sentiment trend for last 30 days
        List<SentimentTrendDTO> trend = messageRepository
                .sentimentTrendSince(LocalDateTime.now().minusDays(30))
                .stream()
                .map(row -> SentimentTrendDTO.builder()
                        .date(row[0].toString())
                        .avgScore(row[1] != null ? ((Number) row[1]).doubleValue() : 0.0)
                        .messageCount(row[2] != null ? ((Number) row[2]).longValue() : 0)
                        .build())
                .collect(Collectors.toList());

        // Recent conversations
        List<ConversationDTO> recent = conversationRepository.findRecentConversations()
                .stream()
                .limit(10)
                .map(c -> ConversationDTO.builder()
                        .id(c.getId())
                        .title(c.getTitle())
                        .status(c.getStatus())
                        .channel(c.getChannel())
                        .overallSentiment(c.getOverallSentiment())
                        .sentimentScore(c.getSentimentScore())
                        .primaryIntent(c.getPrimaryIntent())
                        .messageCount(c.getMessages() != null ? c.getMessages().size() : 0)
                        .createdAt(c.getCreatedAt())
                        .updatedAt(c.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());

        return AnalyticsDashboardDTO.builder()
                .totalConversations(totalConversations)
                .activeConversations(activeConversations)
                .totalMessages(totalMessages)
                .avgSentimentScore(avgSentiment != null ? avgSentiment : 0.0)
                .sentimentDistribution(sentimentDist)
                .intentDistribution(intentDist)
                .sentimentTrend(trend)
                .recentConversations(recent)
                .build();
    }
}
