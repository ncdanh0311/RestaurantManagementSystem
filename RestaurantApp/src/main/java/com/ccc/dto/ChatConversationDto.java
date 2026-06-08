package com.ccc.dto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatConversationDto {

    private Integer id;
    private List<String> participants;
    private Map<String, String> participantNames;
    private ChatUserDto otherUser;
    private String lastMessage;
    private Long lastMessageTime;
    private Long createdAt;
    private long unreadCount;
}
