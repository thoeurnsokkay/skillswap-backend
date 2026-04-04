package com.skillswap.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {
    @Size(min = 2, max = 100)
    private String name;

    private String bio;
    private String location;
    private String avatarUrl;

    @Email(message = "Invalid email format")
    private String email;
}
