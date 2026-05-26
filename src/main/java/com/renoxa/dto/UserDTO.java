package com.renoxa.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    public Long id;
    public String username;
    public String fullName;
    public String email;
    public String avatarUrl;
    public String status;
    public LocalDateTime lastSeen;
}
