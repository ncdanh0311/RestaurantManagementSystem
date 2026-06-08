package com.ccc.repository;

import com.ccc.pojo.ChatConversation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, Integer> {

    @Query("""
           SELECT c FROM ChatConversation c
           WHERE (c.userOne.id = :firstUserId AND c.userTwo.id = :secondUserId)
              OR (c.userOne.id = :secondUserId AND c.userTwo.id = :firstUserId)
           """)
    Optional<ChatConversation> findBetweenUsers(
            @Param("firstUserId") Integer firstUserId,
            @Param("secondUserId") Integer secondUserId);

    @Query("""
           SELECT c FROM ChatConversation c
           WHERE c.userOne.id = :userId OR c.userTwo.id = :userId
           ORDER BY COALESCE(c.lastMessageTime, c.createdAt) DESC
           """)
    List<ChatConversation> findByParticipant(@Param("userId") Integer userId);
}
