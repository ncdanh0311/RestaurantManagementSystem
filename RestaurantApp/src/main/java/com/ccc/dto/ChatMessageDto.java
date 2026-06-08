package com.ccc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {

    private Integer id;
    private Integer conversationId;
    private String senderId;
    private String receiverId;
    private String senderName;
    private String senderAvatar;
    private String message;
    private Long timestamp;
    private boolean read;
}
