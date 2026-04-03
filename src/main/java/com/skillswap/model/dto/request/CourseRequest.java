package com.skillswap.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class CourseRequest {

    @Data
    public static class Create {
        @NotBlank(message = "Course title is required")
        @Size(max = 180, message = "Course title must be at most 180 characters")
        private String title;

        @Size(max = 3000, message = "Description must be at most 3000 characters")
        private String description;
    }

    @Data
    public static class Update {
        @Size(max = 180, message = "Course title must be at most 180 characters")
        private String title;

        @Size(max = 3000, message = "Description must be at most 3000 characters")
        private String description;
    }
}
