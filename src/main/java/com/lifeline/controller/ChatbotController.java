package com.lifeline.controller;

import com.lifeline.dto.ChatRequest;
import com.lifeline.entity.ChatMessage;
import com.lifeline.entity.User;
import com.lifeline.security.CurrentUserService;
import com.lifeline.service.ChatbotService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatbotController {

    private final ChatbotService chatbotService;
    private final CurrentUserService currentUserService;

    public ChatbotController(ChatbotService chatbotService, CurrentUserService currentUserService) {
        this.chatbotService = chatbotService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/history")
    public ResponseEntity<List<ChatMessage>> getHistory() {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(chatbotService.getHistory(user.getId()));
    }

    @PostMapping("/message")
    public ResponseEntity<Map<String, Object>> sendMessage(@Valid @RequestBody ChatRequest request) {
        User user = currentUserService.getCurrentUser();
        return ResponseEntity.ok(chatbotService.processMessage(user, request.getMessage()));
    }

    @DeleteMapping("/history")
    public ResponseEntity<Map<String, String>> clearHistory() {
        User user = currentUserService.getCurrentUser();
        chatbotService.clearHistory(user.getId());
        return ResponseEntity.ok(Map.of("message", "Chat history cleared"));
    }
}
