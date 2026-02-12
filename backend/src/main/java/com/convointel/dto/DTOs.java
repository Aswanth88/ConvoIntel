package com.convointel.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class DTOs {

    // === Auth DTOs ===
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {
        private String username;
        private String email;
        private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginRequest {
        private String username;
        private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuthResponse {
        private String token;
        private String username;
        private String email;
        private Long userId;
    }

    // === Message DTOs ===
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ChatMessageDTO {
        private Long conversationId;
        private String content;
        private String sender;
        private String senderType;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MessageResponseDTO {
        private Long id;
        private String content;
        private String sender;
        private String senderType;
        private String sentiment;
        private Double sentimentScore;
        private String intent;
        private Double intentConfidence;
        private LocalDateTime createdAt;
    }

    // === Conversation DTOs ===
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ConversationDTO {
        private Long id;
        private String title;
        private String status;
        private String channel;
        private String overallSentiment;
        private Double sentimentScore;
        private String primaryIntent;
        private String summary;
        private int messageCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ConversationDetailDTO {
        private Long id;
        private String title;
        private String status;
        private String channel;
        private String overallSentiment;
        private Double sentimentScore;
        private String primaryIntent;
        private String summary;
        private List<MessageResponseDTO> messages;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateConversationRequest {
        private String title;
        private String channel;
    }

    // === AI Analysis DTOs ===
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SentimentResultDTO {
        private String sentiment; // POSITIVE, NEGATIVE, NEUTRAL
        private Double score;     // -1.0 to 1.0
        private String explanation;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class IntentResultDTO {
        private String intent;
        private Double confidence;
        private String explanation;
    }

    // === Analytics DTOs ===
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AnalyticsDashboardDTO {
        private int totalConversations;
        private int activeConversations;
        private int totalMessages;
        private double avgSentimentScore;
        private Map<String, Long> sentimentDistribution;
        private Map<String, Long> intentDistribution;
        private List<SentimentTrendDTO> sentimentTrend;
        private List<ConversationDTO> recentConversations;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SentimentTrendDTO {
        private String date;
        private double avgScore;
        private long messageCount;
    }

    // === WebSocket DTOs ===
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WebSocketMessage {
        private String type; // MESSAGE, SENTIMENT_UPDATE, TYPING, CONVERSATION_UPDATE
        private Object payload;
    }
}
