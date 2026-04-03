package com.skillswap.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminUserUpdateRequest {

    @Size(min = 2, max = 100)
    private String name;

    @Email
    private String email;

    private String role;

    private String bio;

    private String location;

    private Boolean isActive;
}
