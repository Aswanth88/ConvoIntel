package com.convointel.controller;

import com.convointel.dto.DTOs.*;
import com.convointel.service.ConversationService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    private final ConversationService conversationService;
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketController(ConversationService conversationService,
                               SimpMessagingTemplate messagingTemplate) {
        this.conversationService = conversationService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/{conversationId}")
    @SendTo("/topic/conversation/{conversationId}")
    public WebSocketMessage handleMessage(
            @DestinationVariable Long conversationId,
            ChatMessageDTO message) {

        message.setConversationId(conversationId);
        MessageResponseDTO response = conversationService.sendMessage(conversationId, message);

        return WebSocketMessage.builder()
                .type("MESSAGE")
                .payload(response)
                .build();
    }

    @MessageMapping("/typing/{conversationId}")
    @SendTo("/topic/conversation/{conversationId}")
    public WebSocketMessage handleTyping(
            @DestinationVariable Long conversationId,
            ChatMessageDTO message) {
        return WebSocketMessage.builder()
                .type("TYPING")
                .payload(message.getSender())
                .build();
    }
}
