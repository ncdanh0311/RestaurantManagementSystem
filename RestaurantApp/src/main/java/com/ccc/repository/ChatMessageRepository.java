package com.ccc.repository;

import com.ccc.pojo.ChatMessage;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {

    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(Integer conversationId);

    long countByReceiverIdAndReadAtIsNull(Integer receiverId);

    long countByConversationIdAndReceiverIdAndReadAtIsNull(Integer conversationId, Integer receiverId);

    @Modifying
    @Query("""
           UPDATE ChatMessage m
           SET m.readAt = :readAt
           WHERE m.conversation.id = :conversationId
             AND m.receiver.id = :userId
             AND m.readAt IS NULL
           """)
    int markConversationAsRead(
            @Param("conversationId") Integer conversationId,
            @Param("userId") Integer userId,
            @Param("readAt") Date readAt);
}
