package com.ccc.service.impl;

import com.ccc.dto.ChatConversationDto;
import com.ccc.dto.ChatMessageDto;
import com.ccc.dto.ChatUserDto;
import com.ccc.pojo.ChatConversation;
import com.ccc.pojo.ChatMessage;
import com.ccc.pojo.User;
import com.ccc.repository.ChatConversationRepository;
import com.ccc.repository.ChatMessageRepository;
import com.ccc.repository.UserRepository;
import com.ccc.service.ChatService;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ChatServiceImpl implements ChatService {

    private final ChatConversationRepository conversationRepo;
    private final ChatMessageRepository messageRepo;
    private final UserRepository userRepo;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatServiceImpl(
            ChatConversationRepository conversationRepo,
            ChatMessageRepository messageRepo,
            UserRepository userRepo,
            SimpMessagingTemplate messagingTemplate) {
        this.conversationRepo = conversationRepo;
        this.messageRepo = messageRepo;
        this.userRepo = userRepo;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatConversationDto> getConversations(String username) {
        User currentUser = getCurrentUser(username);
        return conversationRepo.findByParticipant(currentUser.getId())
                .stream()
                .map(c -> toConversationDto(c, currentUser))
                .collect(Collectors.toList());
    }

    @Override
    public ChatConversationDto getOrCreateConversation(String username, int recipientId) {
        User currentUser = getCurrentUser(username);
        User recipient = userRepo.getUserById(recipientId);

        if (recipient == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy người nhận");
        }
        if (currentUser.getId().equals(recipient.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể tự chat với chính mình");
        }

        ChatConversation conversation = conversationRepo
                .findBetweenUsers(currentUser.getId(), recipient.getId())
                .orElseGet(() -> conversationRepo.save(ChatConversation.builder()
                .userOne(currentUser)
                .userTwo(recipient)
                .createdAt(new Date())
                .build()));

        return toConversationDto(conversation, currentUser);
    }

    @Override
    public List<ChatMessageDto> getMessages(String username, int conversationId) {
        User currentUser = getCurrentUser(username);
        ChatConversation conversation = getConversationForUser(conversationId, currentUser);

        messageRepo.markConversationAsRead(conversation.getId(), currentUser.getId(), new Date());
        publishUnreadCount(currentUser.getId());

        return messageRepo.findByConversationIdOrderByCreatedAtAsc(conversation.getId())
                .stream()
                .map(this::toMessageDto)
                .collect(Collectors.toList());
    }

    @Override
    public ChatMessageDto sendMessage(String username, int conversationId, String content) {
        User sender = getCurrentUser(username);
        ChatConversation conversation = getConversationForUser(conversationId, sender);
        User receiver = getOtherUser(conversation, sender);

        String cleanedContent = content == null ? "" : content.trim();
        if (cleanedContent.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tin nhắn không được để trống");
        }

        Date now = new Date();
        ChatMessage message = ChatMessage.builder()
                .conversation(conversation)
                .sender(sender)
                .receiver(receiver)
                .content(cleanedContent)
                .createdAt(now)
                .build();

        messageRepo.save(message);

        conversation.setLastMessage(cleanedContent);
        conversation.setLastMessageTime(now);
        conversationRepo.save(conversation);

        ChatMessageDto dto = toMessageDto(message);
        messagingTemplate.convertAndSend("/topic/chat/" + receiver.getId(), dto);
        messagingTemplate.convertAndSend("/topic/chat/" + sender.getId(), dto);
        publishUnreadCount(receiver.getId());
        publishUnreadCount(sender.getId());

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String username) {
        User currentUser = getCurrentUser(username);
        return messageRepo.countByReceiverIdAndReadAtIsNull(currentUser.getId());
    }

    private User getCurrentUser(String username) {
        User currentUser = userRepo.getUserByUsername(username);
        if (currentUser == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Không tìm thấy tài khoản hiện tại");
        }
        return currentUser;
    }

    private ChatConversation getConversationForUser(int conversationId, User currentUser) {
        ChatConversation conversation = conversationRepo.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy cuộc trò chuyện"));

        if (!isParticipant(conversation, currentUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không thuộc cuộc trò chuyện này");
        }

        return conversation;
    }

    private boolean isParticipant(ChatConversation conversation, User user) {
        return conversation.getUserOne().getId().equals(user.getId())
                || conversation.getUserTwo().getId().equals(user.getId());
    }

    private User getOtherUser(ChatConversation conversation, User currentUser) {
        if (conversation.getUserOne().getId().equals(currentUser.getId())) {
            return conversation.getUserTwo();
        }
        return conversation.getUserOne();
    }

    private ChatConversationDto toConversationDto(ChatConversation conversation, User currentUser) {
        User otherUser = getOtherUser(conversation, currentUser);
        return ChatConversationDto.builder()
                .id(conversation.getId())
                .participants(List.of(
                        String.valueOf(conversation.getUserOne().getId()),
                        String.valueOf(conversation.getUserTwo().getId())))
                .participantNames(Map.of(
                        String.valueOf(conversation.getUserOne().getId()), displayName(conversation.getUserOne()),
                        String.valueOf(conversation.getUserTwo().getId()), displayName(conversation.getUserTwo())))
                .otherUser(toUserDto(otherUser))
                .lastMessage(conversation.getLastMessage())
                .lastMessageTime(toMillis(conversation.getLastMessageTime()))
                .createdAt(toMillis(conversation.getCreatedAt()))
                .unreadCount(messageRepo.countByConversationIdAndReceiverIdAndReadAtIsNull(
                        conversation.getId(), currentUser.getId()))
                .build();
    }

    private ChatMessageDto toMessageDto(ChatMessage message) {
        User sender = message.getSender();
        return ChatMessageDto.builder()
                .id(message.getId())
                .conversationId(message.getConversation().getId())
                .senderId(String.valueOf(sender.getId()))
                .receiverId(String.valueOf(message.getReceiver().getId()))
                .senderName(displayName(sender))
                .senderAvatar(sender.getAvatar())
                .message(message.getContent())
                .timestamp(toMillis(message.getCreatedAt()))
                .read(message.getReadAt() != null)
                .build();
    }

    private ChatUserDto toUserDto(User user) {
        return ChatUserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .username(user.getUsername())
                .avatar(user.getAvatar())
                .userRole(user.getUserRole() != null ? user.getUserRole().name() : null)
                .build();
    }

    private String displayName(User user) {
        String fullName = String.format("%s %s",
                user.getLastName() != null ? user.getLastName() : "",
                user.getFirstName() != null ? user.getFirstName() : "").trim();
        return !fullName.isBlank() ? fullName : user.getUsername();
    }

    private Long toMillis(Date date) {
        return date != null ? date.getTime() : null;
    }

    private void publishUnreadCount(Integer userId) {
        messagingTemplate.convertAndSend(
                "/topic/chat/unread/" + userId,
                messageRepo.countByReceiverIdAndReadAtIsNull(userId));
    }
}
