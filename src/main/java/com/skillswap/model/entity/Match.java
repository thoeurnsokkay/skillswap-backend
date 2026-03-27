package com.skillswap.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user1_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user2_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill1_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Skill skill1;  // skill user1 offers

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill2_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Skill skill2;  // skill user2 offers

    @Column(length = 20)
    private String status = "PENDING"; // PENDING | ACCEPTED | REJECTED

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
