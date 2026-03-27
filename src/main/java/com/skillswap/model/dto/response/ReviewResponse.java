package com.skillswap.model.dto.response;

import com.skillswap.model.entity.Review;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private UserResponse reviewer;
    private UserResponse reviewee;
    private Long matchId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;

    public static ReviewResponse from(Review r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .reviewer(UserResponse.from(r.getReviewer()))
                .reviewee(UserResponse.from(r.getReviewee()))
                .matchId(r.getMatch() != null ? r.getMatch().getId() : null)
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
