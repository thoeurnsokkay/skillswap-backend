package com.skillswap.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminSkillCreateRequest {

    @NotNull(message = "User is required")
    private Long userId;

    @NotBlank(message = "Skill name is required")
    @Size(max = 100)
    private String skillName;

    @Size(max = 50)
    private String category;

    @NotBlank(message = "Type is required")
    @Pattern(regexp = "OFFERED|WANTED", message = "Type must be OFFERED or WANTED")
    private String type;

    @Pattern(regexp = "BEGINNER|INTERMEDIATE|EXPERT", message = "Invalid level")
    private String level;
}
