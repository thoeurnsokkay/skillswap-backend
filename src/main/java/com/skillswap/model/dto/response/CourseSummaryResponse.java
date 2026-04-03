package com.skillswap.model.dto.response;

import com.skillswap.model.entity.Course;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseSummaryResponse {
    private Long id;
    private Long creatorId;
    private String creatorName;
    private String title;
    private String description;
    private String visibility;
    private long lessonCount;
    private long resourceCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CourseSummaryResponse from(Course course, long lessonCount, long resourceCount) {
        return CourseSummaryResponse.builder()
                .id(course.getId())
                .creatorId(course.getCreator().getId())
                .creatorName(course.getCreator().getName())
                .title(course.getTitle())
                .description(course.getDescription())
                .visibility(course.getVisibility())
                .lessonCount(lessonCount)
                .resourceCount(resourceCount)
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }
}
