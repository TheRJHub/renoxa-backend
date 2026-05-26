package com.renoxa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class CreateRoomRequest {
    @NotBlank
    public String name;
    public String description;
    @NotNull
    public String type; // PRIVATE or GROUP
    public List<Long> memberIds;
}
