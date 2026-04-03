package com.skillswap.model.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetailResponse {
    private Long id;
    private Long creatorId;
    private String creatorName;
    private String title;
    private String description;
    private String visibility;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CourseLessonResponse> lessons;
    private List<CourseResourceResponse> resources;
}
