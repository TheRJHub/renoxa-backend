package com.renoxa.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Username required")
    @Size(min = 3, max = 50)
    public String username;

    @Email(message = "Valid email required")
    @NotBlank
    public String email;

    @NotBlank
    @Size(min = 6, message = "Min 6 characters")
    public String password;

    public String fullName;
}
