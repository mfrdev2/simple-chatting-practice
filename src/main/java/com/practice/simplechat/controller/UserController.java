package com.practice.simplechat.controller;

import com.practice.simplechat.dto.ChatMessageDto;
import com.practice.simplechat.dto.UserDto;
import com.practice.simplechat.service.ChatService;
import com.practice.simplechat.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ChatService chatService;

    /** Register a user (idempotent — returns existing user if username is taken). */
    @PostMapping("/users/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody UserDto request) {
        return ResponseEntity.ok(userService.register(request.getUsername()));
    }

    /** List all registered users. */
    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /** Get chat history between two users (by their user IDs). */
    @GetMapping("/messages/{userId1}/{userId2}")
    public ResponseEntity<List<ChatMessageDto>> getConversation(
            @PathVariable String userId1,
            @PathVariable String userId2) {
        return ResponseEntity.ok(chatService.getConversation(userId1, userId2));
    }
}
