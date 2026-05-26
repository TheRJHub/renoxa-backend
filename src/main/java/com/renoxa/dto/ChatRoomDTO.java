package com.renoxa.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChatRoomDTO {
    public Long id;
    public String name;
    public String description;
    public String type;
    public List<String> memberUsernames;
    public String createdBy;
    public LocalDateTime createdAt;
    public MessageDTO lastMessage;
    public long unreadCount;
}
