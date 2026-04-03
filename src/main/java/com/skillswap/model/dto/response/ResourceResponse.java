package com.skillswap.model.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ResourceResponse {
    private Long id;
    private Long matchId;
    private Long uploaderId;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private String fileSize;
    private LocalDateTime createdAt;
}