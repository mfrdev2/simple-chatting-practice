package com.practice.simplechat.service;

import com.practice.simplechat.config.RabbitMQConfig;
import com.practice.simplechat.document.MessageDocument;
import com.practice.simplechat.dto.ChatMessageDto;
import com.practice.simplechat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final MessageRepository messageRepository;
    private final RabbitTemplate rabbitTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Called by the WebSocket controller when a user sends a message.
     * Persists to Elasticsearch, then publishes to RabbitMQ for async delivery.
     */
    public void sendMessage(ChatMessageDto dto) {
        log.info("rabbi-------------01221");
        dto.setTimestamp(Instant.now());
        dto.setActive(true);

        MessageDocument saved = messageRepository.save(
                MessageDocument.builder()
                        .senderId(dto.getSenderId())
                        .receiverId(dto.getReceiverId())
                        .content(dto.getContent())
                        .timestamp(dto.getTimestamp())
                        .isActive(dto.isActive())
                        .build()
        );
        dto.setMessageId(saved.getId());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.CHAT_EXCHANGE,
                RabbitMQConfig.CHAT_ROUTING_KEY,
                dto
        );

        log.info("[SENT] {} -> {}: {}", dto.getSenderId(), dto.getReceiverId(), dto.getContent());
    }

    /**
     * RabbitMQ consumer: picks up each message and pushes it to the receiver's
     * WebSocket topic so they get it in real time.
     */
    @RabbitListener(queues = RabbitMQConfig.CHAT_QUEUE)
    public void deliverMessage(ChatMessageDto dto) {
        log.info("[DELIVER] Routing message to /topic/messages/{}", dto.getReceiverId());
        messagingTemplate.convertAndSend("/topic/messages/" + dto.getReceiverId(), dto);
    }

    /**
     * Returns the full conversation between two users, sorted by time.
     */
    public List<ChatMessageDto> getConversation(String userId1, String userId2) {
        List<MessageDocument> aToB = messageRepository
                .findBySenderIdAndReceiverIdOrderByTimestampAsc(userId1, userId2);
        List<MessageDocument> bToA = messageRepository
                .findBySenderIdAndReceiverIdOrderByTimestampAsc(userId2, userId1);

        List<MessageDocument> all = new ArrayList<>();
        all.addAll(aToB);
        all.addAll(bToA);
        all.sort(Comparator.comparing(MessageDocument::getTimestamp));

        return all.stream().map(this::toDto).toList();
    }

    private ChatMessageDto toDto(MessageDocument doc) {
        return ChatMessageDto.builder()
                .messageId(doc.getId())
                .senderId(doc.getSenderId())
                .receiverId(doc.getReceiverId())
                .content(doc.getContent())
                .timestamp(doc.getTimestamp())
                .isActive(doc.isActive())
                .build();
    }
}
