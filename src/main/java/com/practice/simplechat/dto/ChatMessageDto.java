package com.practice.simplechat.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {
    @JsonIgnore
    private String messageId;

    @NotBlank(message = "senderId must not be blank")
    private String senderId;

    @NotBlank(message = "receiverId must not be blank")
    private String receiverId;

    @NotBlank(message = "content must not be blank")
    private String content;

    @JsonIgnore
    private Instant timestamp;
    @JsonIgnore
    private boolean isActive;
}
