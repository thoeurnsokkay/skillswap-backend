package com.skillswap.model.dto.response;

import com.skillswap.model.entity.Skill;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String skillName;
    private String category;
    private String type;
    private String level;
    private String moderationStatus;
    private LocalDateTime createdAt;

    public static SkillResponse from(Skill s) {
        return SkillResponse.builder()
                .id(s.getId())
                .userId(s.getUser().getId())
                .userName(s.getUser().getName())
                .skillName(s.getSkillName())
                .category(s.getCategory())
                .type(s.getType())
                .level(s.getLevel())
                .moderationStatus(s.getModerationStatus())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
