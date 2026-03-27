package com.skillswap.model.dto.response;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchSuggestionResponse {
    private UserResponse user;
    private List<SkillResponse> theirOfferedSkills;  // skills they offer that I want
    private List<SkillResponse> theirWantedSkills;   // skills they want that I offer
    private int matchScore;
}
