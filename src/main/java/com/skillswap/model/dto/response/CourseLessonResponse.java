package com.skillswap.model.dto.response;

import com.skillswap.model.entity.CourseLesson;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseLessonResponse {
    private Long id;
    private String title;
    private String description;
    private String videoName;
    private String videoUrl;
    private Integer positionOrder;
    private LocalDateTime createdAt;

    public static CourseLessonResponse from(CourseLesson lesson) {
        return CourseLessonResponse.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .description(lesson.getDescription())
                .videoName(lesson.getVideoName())
                .videoUrl(lesson.getVideoUrl())
                .positionOrder(lesson.getPositionOrder())
                .createdAt(lesson.getCreatedAt())
                .build();
    }
}
