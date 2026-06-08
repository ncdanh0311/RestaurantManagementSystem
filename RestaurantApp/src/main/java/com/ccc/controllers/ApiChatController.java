package com.ccc.controllers;

import com.ccc.dto.ChatConversationDto;
import com.ccc.dto.ChatMessageDto;
import com.ccc.dto.ChatMessageRequest;
import com.ccc.service.ChatService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/secure/chat")
public class ApiChatController {

    private final ChatService chatService;

    public ApiChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ChatConversationDto>> getConversations(Principal principal) {
        return ResponseEntity.ok(chatService.getConversations(principal.getName()));
    }

    @PostMapping("/conversations/{recipientId}")
    public ResponseEntity<ChatConversationDto> getOrCreateConversation(
            @PathVariable int recipientId,
            Principal principal) {
        return new ResponseEntity<>(
                chatService.getOrCreateConversation(principal.getName(), recipientId),
                HttpStatus.CREATED);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<ChatMessageDto>> getMessages(
            @PathVariable int conversationId,
            Principal principal) {
        return ResponseEntity.ok(chatService.getMessages(principal.getName(), conversationId));
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<ChatMessageDto> sendMessage(
            @PathVariable int conversationId,
            @RequestBody ChatMessageRequest request,
            Principal principal) {
        return new ResponseEntity<>(
                chatService.sendMessage(principal.getName(), conversationId, request.getMessage()),
                HttpStatus.CREATED);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(Principal principal) {
        return ResponseEntity.ok(Map.of("count", chatService.getUnreadCount(principal.getName())));
    }
}
