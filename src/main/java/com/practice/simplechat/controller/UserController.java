package com.practice.simplechat.controller;

import com.practice.simplechat.dto.ChatMessageDto;
import com.practice.simplechat.dto.UserDto;
import com.practice.simplechat.service.ChatService;
import com.practice.simplechat.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Users and Messages", description = "User management and chat history endpoints")
public class UserController {

    private final UserService userService;
    private final ChatService chatService;

    /** Register a user (idempotent — returns existing user if username is taken). */
    @PostMapping("/users/register")
    @Operation(summary = "Register user", description = "Registers a new user or returns existing user for same username")
    public ResponseEntity<UserDto> register(@Valid @RequestBody UserDto request) {
        return ResponseEntity.ok(userService.register(request.getUsername()));
    }

    /** List all registered users. */
    @GetMapping("/users")
    @Operation(summary = "List users", description = "Returns all registered users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /** Get chat history between two users (by their user IDs). */
    @GetMapping("/messages/{userId1}/{userId2}")
    @Operation(summary = "Get conversation", description = "Returns chat history between two users sorted by timestamp")
    public ResponseEntity<List<ChatMessageDto>> getConversation(
            @PathVariable String userId1,
            @PathVariable String userId2) {
        return ResponseEntity.ok(chatService.getConversation(userId1, userId2));
    }

    /**
     * REST equivalent of the WebSocket /app/chat.send endpoint.
     * Useful for testing via Swagger UI or Postman.
     */
    @PostMapping("/messages/send")
    @Operation(
            summary = "Send message (REST)",
            description = "Sends a chat message via REST. Equivalent to the WebSocket /app/chat.send endpoint. " +
                    "Saves to Elasticsearch and delivers via RabbitMQ → WebSocket."
    )
    public ResponseEntity<ChatMessageDto> sendMessage(@Valid @RequestBody ChatMessageDto messageDto) {
        chatService.sendMessage(messageDto);
        return ResponseEntity.ok(messageDto);
    }
}
