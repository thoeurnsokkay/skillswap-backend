package com.skillswap.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

public class MatchRequest {
    @Data
    public static class Create {
        @NotNull(message = "Target user ID is required")
        private Long targetUserId;

        private Long skill1Id; // skill the requester offers
        private Long skill2Id; // skill the target offers
    }
}
