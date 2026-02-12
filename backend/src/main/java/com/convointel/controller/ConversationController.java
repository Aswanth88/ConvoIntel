package com.convointel.controller;

import com.convointel.dto.DTOs.*;
import com.convointel.model.User;
import com.convointel.service.AuthService;
import com.convointel.service.ConversationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final AuthService authService;

    public ConversationController(ConversationService conversationService, AuthService authService) {
        this.conversationService = conversationService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<ConversationDTO> createConversation(
            @RequestBody CreateConversationRequest request,
            Authentication auth) {
        User user = authService.getUserByUsername(auth.getName());
        return ResponseEntity.ok(conversationService.createConversation(user, request));
    }

    @GetMapping
    public ResponseEntity<List<ConversationDTO>> getConversations(Authentication auth) {
        User user = authService.getUserByUsername(auth.getName());
        return ResponseEntity.ok(conversationService.getUserConversations(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConversationDetailDTO> getConversation(@PathVariable Long id) {
        return ResponseEntity.ok(conversationService.getConversationDetail(id));
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<MessageResponseDTO> sendMessage(
            @PathVariable Long id,
            @RequestBody ChatMessageDTO messageDTO) {
        messageDTO.setConversationId(id);
        return ResponseEntity.ok(conversationService.sendMessage(id, messageDTO));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<ConversationDTO> closeConversation(@PathVariable Long id) {
        return ResponseEntity.ok(conversationService.closeConversation(id));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ConversationDTO>> getRecentConversations() {
        return ResponseEntity.ok(conversationService.getRecentConversations());
    }
}
