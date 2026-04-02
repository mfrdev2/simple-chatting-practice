package com.practice.simplechat.controller;

import com.practice.simplechat.dto.ChatMessageDto;
import com.practice.simplechat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * WebSocket endpoint.
     * Client sends to: /app/chat.send
     * Payload: { "senderId": "alice", "receiverId": "bob", "content": "Hello!" }
     */
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessageDto messageDto) {
        chatService.sendMessage(messageDto);
    }
}
