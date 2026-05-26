package com.renoxa.dto;

import com.renoxa.model.Message;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SendMessageRequest {
    @NotBlank
    public String content;
    @NotNull
    public Long chatRoomId;
    public Message.MessageType type = Message.MessageType.CHAT;
}
