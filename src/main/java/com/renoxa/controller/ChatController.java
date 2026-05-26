package com.renoxa.controller;

import com.renoxa.model.*;
import com.renoxa.repository.UserRepository;
import com.renoxa.security.JwtUtil;
import com.renoxa.service.ChatService;
import lombok.*;
import org.springframework.http.*;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final JwtUtil jwtUtil;

    // ─────────────────────────────────────────
    // WEBSOCKET ENDPOINTS
    // ─────────────────────────────────────────

    // Send message to a room → /app/chat.send
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload Map<String, Object> payload,
            Principal principal) {
        try {
            String content = (String) payload.get("content");
            Long roomId = Long.valueOf(
                payload.get("roomId").toString());
            String type = (String) payload.getOrDefault(
                "type", "CHAT");

            User sender = userRepository
                .findByUsername(principal.getName())
                .orElseThrow();

            Message saved = chatService.sendMessage(
                content, roomId, sender.getId(),
                Message.MessageType.valueOf(type));

            // Broadcast to everyone in the room
            Map<String, Object> response = buildMessageResponse(
                saved, sender);

            messagingTemplate.convertAndSend(
                "/topic/room/" + roomId, response);

        } catch (Exception e) {
            System.err.println("Error sending message: "
                + e.getMessage());
        }
    }

    // User joins a room → /app/chat.join
    @MessageMapping("/chat.join")
    public void userJoined(@Payload Map<String, Object> payload,
            Principal principal) {
        Long roomId = Long.valueOf(
            payload.get("roomId").toString());

        Map<String, Object> notification = Map.of(
            "type", "JOIN",
            "username", principal.getName(),
            "message", principal.getName() + " joined 👋",
            "timestamp", LocalDateTime.now().toString()
        );

        messagingTemplate.convertAndSend(
            "/topic/room/" + roomId, notification);
    }

    // User leaves a room → /app/chat.leave
    @MessageMapping("/chat.leave")
    public void userLeft(@Payload Map<String, Object> payload,
            Principal principal) {
        Long roomId = Long.valueOf(
            payload.get("roomId").toString());

        Map<String, Object> notification = Map.of(
            "type", "LEAVE",
            "username", principal.getName(),
            "message", principal.getName() + " left 👋",
            "timestamp", LocalDateTime.now().toString()
        );

        messagingTemplate.convertAndSend(
            "/topic/room/" + roomId, notification);
    }

    // Typing indicator → /app/chat.typing
    @MessageMapping("/chat.typing")
    public void typingIndicator(
            @Payload Map<String, Object> payload,
            Principal principal) {
        Long roomId = Long.valueOf(
            payload.get("roomId").toString());

        messagingTemplate.convertAndSend(
            "/topic/room/" + roomId + "/typing",
            Map.of("username", principal.getName(),
                   "isTyping", payload.get("isTyping")));
    }

    // ─────────────────────────────────────────
    // REST ENDPOINTS
    // ─────────────────────────────────────────

    // GET /api/chat/rooms — get all user's rooms
    @GetMapping("/rooms")
    public ResponseEntity<?> getUserRooms(
            @RequestHeader("Authorization") String authHeader) {
        String username = extractUsername(authHeader);
        User user = userRepository.findByUsername(username)
            .orElseThrow();

        List<ChatRoom> rooms = chatService
            .getUserRooms(user.getId());

        List<Map<String, Object>> response = rooms.stream()
            .map(this::buildRoomResponse)
            .toList();

        return ResponseEntity.ok(response);
    }

    // POST /api/chat/rooms — create new room
    @PostMapping("/rooms")
    public ResponseEntity<?> createRoom(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> body) {
        try {
            String username = extractUsername(authHeader);
            User creator = userRepository
                .findByUsername(username).orElseThrow();

            @SuppressWarnings("unchecked")
            List<Long> memberIds = ((List<Integer>)
                body.get("memberIds"))
                .stream().map(Long::valueOf).toList();

            ChatRoom room = chatService.createRoom(
                (String) body.get("name"),
                (String) body.get("description"),
                ChatRoom.RoomType.valueOf(
                    (String) body.get("type")),
                memberIds,
                creator.getId()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                .body(buildRoomResponse(room));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    // POST /api/chat/private/{userId} — start private chat
    @PostMapping("/private/{userId}")
    public ResponseEntity<?> startPrivateChat(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long userId) {
        String username = extractUsername(authHeader);
        User currentUser = userRepository
            .findByUsername(username).orElseThrow();

        ChatRoom room = chatService.getOrCreatePrivateRoom(
            currentUser.getId(), userId);

        return ResponseEntity.ok(buildRoomResponse(room));
    }

    // GET /api/chat/rooms/{roomId}/messages
    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<?> getMessages(
            @PathVariable Long roomId,
            @RequestHeader("Authorization") String authHeader) {
        List<Message> messages = chatService
            .getLast50Messages(roomId);

        List<Map<String, Object>> response = messages.stream()
            .map(m -> buildMessageResponse(m, m.getSender()))
            .toList();

        return ResponseEntity.ok(response);
    }

    // GET /api/chat/users/search?q=username
    @GetMapping("/users/search")
    public ResponseEntity<?> searchUsers(
            @RequestParam String q) {
        List<User> users = chatService.searchUsers(q);
        List<Map<String, Object>> response = users.stream()
            .map(u -> Map.<String, Object>of(
                "id", u.getId(),
                "username", u.getUsername(),
                "fullName", u.getFullName() != null
                    ? u.getFullName() : "",
                "status", u.getStatus().toString(),
                "avatarUrl", u.getAvatarUrl() != null
                    ? u.getAvatarUrl() : ""
            ))
            .toList();
        return ResponseEntity.ok(response);
    }

    // GET /api/chat/users/online
    @GetMapping("/users/online")
    public ResponseEntity<?> getOnlineUsers() {
        List<User> users = chatService.getOnlineUsers();
        return ResponseEntity.ok(users.stream()
            .map(u -> Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "fullName", u.getFullName() != null
                    ? u.getFullName() : ""
            ))
            .toList());
    }

    // ─────────────────────────────────────────
    // HELPER METHODS
    // ─────────────────────────────────────────

    private Map<String, Object> buildMessageResponse(
            Message msg, User sender) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", msg.getId());
        map.put("content", msg.getContent());
        map.put("type", msg.getType().toString());
        map.put("senderUsername", sender.getUsername());
        map.put("senderFullName", sender.getFullName() != null
            ? sender.getFullName() : sender.getUsername());
        map.put("chatRoomId", msg.getChatRoom().getId());
        map.put("sentAt", msg.getSentAt() != null
            ? msg.getSentAt().toString() : "");
        map.put("isRead", msg.isRead());
        return map;
    }

    private Map<String, Object> buildRoomResponse(
            ChatRoom room) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", room.getId());
        map.put("name", room.getName());
        map.put("description", room.getDescription() != null
            ? room.getDescription() : "");
        map.put("type", room.getType().toString());
        map.put("createdAt", room.getCreatedAt() != null
            ? room.getCreatedAt().toString() : "");
        map.put("memberCount", room.getMembers() != null
            ? room.getMembers().size() : 0);
        if (room.getCreatedBy() != null) {
            map.put("createdBy",
                room.getCreatedBy().getUsername());
        }
        return map;
    }

    private String extractUsername(String authHeader) {
        return jwtUtil.extractUsername(
            authHeader.substring(7));
    }
}
