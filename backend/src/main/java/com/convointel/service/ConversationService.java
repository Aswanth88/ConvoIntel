package com.convointel.service;

import com.convointel.dto.DTOs.*;
import com.convointel.model.Conversation;
import com.convointel.model.Message;
import com.convointel.model.User;
import com.convointel.repository.ConversationRepository;
import com.convointel.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConversationService {

    private static final Logger log = LoggerFactory.getLogger(ConversationService.class);

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final AIAnalysisService aiAnalysisService;
    private final SimpMessagingTemplate messagingTemplate;

    public ConversationService(ConversationRepository conversationRepository,
                               MessageRepository messageRepository,
                               AIAnalysisService aiAnalysisService,
                               SimpMessagingTemplate messagingTemplate) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.aiAnalysisService = aiAnalysisService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public ConversationDTO createConversation(User user, CreateConversationRequest request) {
        Conversation conversation = Conversation.builder()
                .title(request.getTitle() != null ? request.getTitle() : "New Conversation")
                .channel(request.getChannel() != null ? request.getChannel() : "WEB")
                .user(user)
                .build();

        conversation = conversationRepository.save(conversation);
        return toDTO(conversation);
    }

    public List<ConversationDTO> getUserConversations(Long userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ConversationDetailDTO getConversationDetail(Long conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);

        return ConversationDetailDTO.builder()
                .id(conversation.getId())
                .title(conversation.getTitle())
                .status(conversation.getStatus())
                .channel(conversation.getChannel())
                .overallSentiment(conversation.getOverallSentiment())
                .sentimentScore(conversation.getSentimentScore())
                .primaryIntent(conversation.getPrimaryIntent())
                .summary(conversation.getSummary())
                .messages(messages.stream().map(this::toMessageDTO).collect(Collectors.toList()))
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }

    @Transactional
    public MessageResponseDTO sendMessage(Long conversationId, ChatMessageDTO messageDTO) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        // Save message
        Message message = Message.builder()
                .content(messageDTO.getContent())
                .sender(messageDTO.getSender())
                .senderType(messageDTO.getSenderType() != null ? messageDTO.getSenderType() : "USER")
                .conversation(conversation)
                .build();

        message = messageRepository.save(message);

        // AI analysis (async)
        final Message savedMessage = message;
        analyzeMessageAsync(savedMessage, conversation);

        MessageResponseDTO response = toMessageDTO(message);

        // Broadcast via WebSocket
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + conversationId,
                WebSocketMessage.builder().type("MESSAGE").payload(response).build()
        );

        return response;
    }

    private void analyzeMessageAsync(Message message, Conversation conversation) {
        try {
            // Sentiment analysis
            var sentimentFuture = aiAnalysisService.analyzeSentimentAsync(message.getContent());
            var intentFuture = aiAnalysisService.classifyIntentAsync(message.getContent());

            sentimentFuture.thenAccept(sentiment -> {
                message.setSentiment(sentiment.getSentiment());
                message.setSentimentScore(sentiment.getScore());
                messageRepository.save(message);

                // Update conversation overall sentiment
                updateConversationSentiment(conversation);

                // Broadcast sentiment update
                messagingTemplate.convertAndSend(
                        "/topic/conversation/" + conversation.getId(),
                        WebSocketMessage.builder()
                                .type("SENTIMENT_UPDATE")
                                .payload(toMessageDTO(message))
                                .build()
                );
            });

            intentFuture.thenAccept(intent -> {
                message.setIntent(intent.getIntent());
                message.setIntentConfidence(intent.getConfidence());
                messageRepository.save(message);

                // Update conversation primary intent
                conversation.setPrimaryIntent(intent.getIntent());
                conversationRepository.save(conversation);
            });

        } catch (Exception e) {
            log.error("Async analysis failed for message {}", message.getId(), e);
        }
    }

    private void updateConversationSentiment(Conversation conversation) {
        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversation.getId());
        double avgScore = messages.stream()
                .filter(m -> m.getSentimentScore() != null)
                .mapToDouble(Message::getSentimentScore)
                .average()
                .orElse(0.0);

        conversation.setSentimentScore(avgScore);
        if (avgScore > 0.2) conversation.setOverallSentiment("POSITIVE");
        else if (avgScore < -0.2) conversation.setOverallSentiment("NEGATIVE");
        else conversation.setOverallSentiment("NEUTRAL");

        conversationRepository.save(conversation);
    }

    @Transactional
    public ConversationDTO closeConversation(Long conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        conversation.setStatus("CLOSED");
        conversation.setClosedAt(LocalDateTime.now());

        // Generate summary
        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        if (!messages.isEmpty()) {
            String conversationText = messages.stream()
                    .map(m -> m.getSender() + ": " + m.getContent())
                    .collect(Collectors.joining("\n"));
            String summary = aiAnalysisService.summarizeConversation(conversationText);
            conversation.setSummary(summary);
        }

        conversation = conversationRepository.save(conversation);
        return toDTO(conversation);
    }

    public List<ConversationDTO> getRecentConversations() {
        return conversationRepository.findRecentConversations()
                .stream()
                .limit(20)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private ConversationDTO toDTO(Conversation c) {
        return ConversationDTO.builder()
                .id(c.getId())
                .title(c.getTitle())
                .status(c.getStatus())
                .channel(c.getChannel())
                .overallSentiment(c.getOverallSentiment())
                .sentimentScore(c.getSentimentScore())
                .primaryIntent(c.getPrimaryIntent())
                .summary(c.getSummary())
                .messageCount(c.getMessages() != null ? c.getMessages().size() : 0)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private MessageResponseDTO toMessageDTO(Message m) {
        return MessageResponseDTO.builder()
                .id(m.getId())
                .content(m.getContent())
                .sender(m.getSender())
                .senderType(m.getSenderType())
                .sentiment(m.getSentiment())
                .sentimentScore(m.getSentimentScore())
                .intent(m.getIntent())
                .intentConfidence(m.getIntentConfidence())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
