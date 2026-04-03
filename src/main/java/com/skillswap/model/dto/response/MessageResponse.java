package com.skillswap.model.dto.response;

import com.skillswap.model.entity.Message;
import java.time.LocalDateTime;

public class MessageResponse {
    private Long id;
    private Long matchId;
    private UserResponse sender;
    private String content;
    private Boolean isRead;
    private LocalDateTime sentAt;

    // ── Getters ──────────────────────────────────────────────────────────────
    public Long getId()              { return id; }
    public Long getMatchId()         { return matchId; }
    public UserResponse getSender()  { return sender; }
    public String getContent()       { return content; }
    public Boolean getIsRead()       { return isRead; }
    public LocalDateTime getSentAt() { return sentAt; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(Long id)                    { this.id = id; }
    public void setMatchId(Long matchId)          { this.matchId = matchId; }
    public void setSender(UserResponse sender)    { this.sender = sender; }
    public void setContent(String content)        { this.content = content; }
    public void setIsRead(Boolean isRead)         { this.isRead = isRead; }
    public void setSentAt(LocalDateTime sentAt)   { this.sentAt = sentAt; }

    // ── Static factory ────────────────────────────────────────────────────────
    public static MessageResponse from(Message m) {
        MessageResponse res = new MessageResponse();
        res.setId(m.getId());
        res.setMatchId(m.getMatch().getId());
        res.setSender(UserResponse.from(m.getSender()));
        res.setContent(m.getContent());
        res.setIsRead(m.getIsRead());
        res.setSentAt(m.getSentAt());
        return res;
    }
}