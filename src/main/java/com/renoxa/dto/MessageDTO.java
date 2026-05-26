package com.renoxa.dto;

import com.renoxa.model.Message;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MessageDTO {
    public Long id;
    public String content;
    public String senderUsername;
    public String senderFullName;
    public Long chatRoomId;
    public Message.MessageType type;
    public LocalDateTime sentAt;
    public boolean isRead;
}
