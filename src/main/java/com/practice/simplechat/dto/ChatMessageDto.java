package com.practice.simplechat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {

    private String messageId;

    @NotBlank(message = "senderId must not be blank")
    private String senderId;

    @NotBlank(message = "receiverId must not be blank")
    private String receiverId;

    @NotBlank(message = "content must not be blank")
    private String content;

    private LocalDateTime timestamp;
}
