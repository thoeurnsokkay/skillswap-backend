package com.skillswap.model.dto.response;

import com.skillswap.model.entity.Match;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponse {
    private Long id;
    private UserResponse user1;
    private UserResponse user2;
    private SkillResponse skill1;
    private SkillResponse skill2;
    private String status;
    private LocalDateTime createdAt;

    public static MatchResponse from(Match m) {
        return MatchResponse.builder()
                .id(m.getId())
                .user1(UserResponse.from(m.getUser1()))
                .user2(UserResponse.from(m.getUser2()))
                .skill1(m.getSkill1() != null ? SkillResponse.from(m.getSkill1()) : null)
                .skill2(m.getSkill2() != null ? SkillResponse.from(m.getSkill2()) : null)
                .status(m.getStatus())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
