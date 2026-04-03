package com.skillswap.model.dto.response;

import com.skillswap.model.entity.User;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
    private Boolean isActive;
    private String bio;
    private String avatarUrl;
    private String location;
    private LocalDateTime createdAt;

    public static UserResponse from(User u) {
        return UserResponse.builder()
                .id(u.getId()).name(u.getName()).email(u.getEmail())
            .role(u.getRole()).isActive(u.getIsActive()).bio(u.getBio()).avatarUrl(u.getAvatarUrl())
                .location(u.getLocation()).createdAt(u.getCreatedAt())
                .build();
    }
}
