package com.skillswap.model.dto.response;

import com.skillswap.model.entity.Message;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    private Long id;
    private Long matchId;
    private UserResponse sender;
    private String content;
    private Boolean isRead;
    private LocalDateTime sentAt;

    public static MessageResponse from(Message m) {
        return MessageResponse.builder()
                .id(m.getId())
                .matchId(m.getMatch().getId())
                .sender(UserResponse.from(m.getSender()))
                .content(m.getContent())
                .isRead(m.getIsRead())
                .sentAt(m.getSentAt())
                .build();
    }
}
