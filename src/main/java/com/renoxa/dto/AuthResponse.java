package com.renoxa.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    public String token;
    public String username;
    public String fullName;
    public Long userId;
    public String message;

    public AuthResponse(String token, String username, String fullName, Long userId) {
        this.token = token;
        this.username = username;
        this.fullName = fullName;
        this.userId = userId;
        this.message = "Login successful";
    }
}
