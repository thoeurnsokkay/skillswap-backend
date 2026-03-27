package com.skillswap.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

public class SkillRequest {
    @Data
    public static class Create {
        @NotBlank(message = "Skill name is required")
        @Size(max = 100)
        private String skillName;

        @Size(max = 50)
        private String category;

        @NotBlank(message = "Type is required (OFFERED or WANTED)")
        @Pattern(regexp = "OFFERED|WANTED", message = "Type must be OFFERED or WANTED")
        private String type;

        @Pattern(regexp = "BEGINNER|INTERMEDIATE|EXPERT", message = "Invalid level")
        private String level;
    }

    @Data
    public static class Update {
        @Size(max = 100)
        private String skillName;
        private String category;

        @Pattern(regexp = "OFFERED|WANTED")
        private String type;

        @Pattern(regexp = "BEGINNER|INTERMEDIATE|EXPERT")
        private String level;
    }
}
