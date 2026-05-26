package com.renoxa.service;

import com.renoxa.model.*;
import com.renoxa.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;

    // ─── CHATROOM OPERATIONS ───────────────────

    @Transactional
    public ChatRoom createRoom(String name, String description,
            ChatRoom.RoomType type,
            List<Long> memberIds, Long createdById) {

        User creator = userRepository.findById(createdById)
            .orElseThrow(() ->
                new RuntimeException("Creator not found"));

        List<User> members = userRepository
            .findAllById(memberIds);

        // Add creator if not in members
        if (members.stream().noneMatch(
                m -> m.getId().equals(createdById))) {
            members.add(creator);
        }

        ChatRoom room = ChatRoom.builder()
                .name(name)
                .description(description)
                .type(type)
                .members(members)
                .createdBy(creator)
                .build();

        return chatRoomRepository.save(room);
    }

    @Transactional
    public ChatRoom getOrCreatePrivateRoom(
            Long userId1, Long userId2) {

        return chatRoomRepository
            .findPrivateRoom(userId1, userId2)
            .orElseGet(() -> {
                User user1 = userRepository.findById(userId1)
                    .orElseThrow();
                User user2 = userRepository.findById(userId2)
                    .orElseThrow();

                ChatRoom room = ChatRoom.builder()
                    .name(user1.getUsername()
                        + "-" + user2.getUsername())
                    .type(ChatRoom.RoomType.PRIVATE)
                    .members(Arrays.asList(user1, user2))
                    .createdBy(user1)
                    .build();

                return chatRoomRepository.save(room);
            });
    }

    public List<ChatRoom> getUserRooms(Long userId) {
        return chatRoomRepository.findRoomsByUserId(userId);
    }

    public ChatRoom getRoomById(Long roomId) {
        return chatRoomRepository.findById(roomId)
            .orElseThrow(() ->
                new RuntimeException("Room not found: "
                    + roomId));
    }

    // ─── MESSAGE OPERATIONS ────────────────────

    @Transactional
    public Message sendMessage(String content,
            Long chatRoomId, Long senderId,
            Message.MessageType type) {

        User sender = userRepository.findById(senderId)
            .orElseThrow(() ->
                new RuntimeException("Sender not found"));

        ChatRoom room = chatRoomRepository
            .findById(chatRoomId)
            .orElseThrow(() ->
                new RuntimeException("Room not found"));

        Message message = Message.builder()
                .content(content)
                .sender(sender)
                .chatRoom(room)
                .type(type)
                .build();

        return messageRepository.save(message);
    }

    public List<Message> getRoomMessages(Long roomId) {
        return messageRepository.findByChatRoomId(roomId);
    }

    public List<Message> getLast50Messages(Long roomId) {
        return messageRepository.findLast50Messages(roomId);
    }

    @Transactional
    public void markMessagesAsRead(Long roomId, Long userId) {
        List<Message> unread = messageRepository
            .findUnreadMessages(roomId, userId);
        unread.forEach(m -> m.setRead(true));
        messageRepository.saveAll(unread);
    }

    // ─── USER OPERATIONS ──────────────────────

    public List<User> searchUsers(String query) {
        return userRepository
            .findByUsernameContainingIgnoreCase(query);
    }

    public List<User> getOnlineUsers() {
        return userRepository.findAllOnlineUsers();
    }
}
