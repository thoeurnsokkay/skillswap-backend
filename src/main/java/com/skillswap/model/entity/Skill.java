package com.skillswap.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "skills")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;

    @Column(name = "skill_name", nullable = false, length = 100)
    private String skillName;

    @Column(length = 50)
    private String category;

    @Column(length = 20)
    private String type;  // OFFERED | WANTED

    @Column(length = 20)
    private String level; // BEGINNER | INTERMEDIATE | EXPERT

    @Builder.Default
    @Column(name = "moderation_status", length = 20)
    private String moderationStatus = "PENDING"; // PENDING | ACTIVE | ARCHIVED

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
