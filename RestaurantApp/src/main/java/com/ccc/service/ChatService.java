package com.ccc.service;

import com.ccc.dto.ChatConversationDto;
import com.ccc.dto.ChatMessageDto;
import java.util.List;

public interface ChatService {

    List<ChatConversationDto> getConversations(String username);

    ChatConversationDto getOrCreateConversation(String username, int recipientId);

    List<ChatMessageDto> getMessages(String username, int conversationId);

    ChatMessageDto sendMessage(String username, int conversationId, String content);

    long getUnreadCount(String username);
}
