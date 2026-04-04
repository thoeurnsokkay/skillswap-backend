package com.skillswap.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class MessageRequest {
    @Data
    public static class Send {
        @NotNull(message = "Match ID is required")
        private Long matchId;

        @NotBlank(message = "Message content cannot be empty")
        private String content;
    }

    @Data
    public static class Update {
        @NotBlank(message = "Message content cannot be empty")
        private String content;
    }
}
