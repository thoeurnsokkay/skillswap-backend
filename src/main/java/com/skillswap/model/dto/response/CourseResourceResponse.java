package com.skillswap.model.dto.response;

import com.skillswap.model.entity.CourseResource;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResourceResponse {
    private Long id;
    private String title;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private String fileSize;
    private LocalDateTime createdAt;

    public static CourseResourceResponse from(CourseResource resource) {
        return CourseResourceResponse.builder()
                .id(resource.getId())
                .title(resource.getTitle())
                .fileName(resource.getFileName())
                .fileUrl(resource.getFileUrl())
                .fileType(resource.getFileType())
                .fileSize(resource.getFileSize())
                .createdAt(resource.getCreatedAt())
                .build();
    }
}
